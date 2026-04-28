import ast.*;
import symboltable.*;
import types.*;

/* Semantic pass: type checks + scoping. Returns SUCCESS or the error line. */
public final class Visitor {

    private final SymbolTable map;

    // Tracks current class/function while visiting bodies.
    private TypeClass currentClass = null;        // set while inside a class or method
    private TypeFunction currentFunction = null;  // set while inside a function/method

    public Visitor(SymbolTable map) {
        this.map = map;
    }

    // dispatch entry points
    public int visit(AstNode node) {
        return visit(node, null);
    }

    public int visit(AstNode node, Type expected) {
        if (node == null) return Result.SUCCESS;

        // lists
        if (node instanceof AstDecList)  return visit((AstDecList) node);
        if (node instanceof AstStmtList) return visit((AstStmtList) node);

        // decl / stmt
        if (node instanceof AstDec)      return visit((AstDec) node);
        if (node instanceof AstStmt)     return visit((AstStmt) node);

        // exp / var
        if (node instanceof AstExp)      return visit((AstExp) node, expected);
        if (node instanceof AstVar)      return visit((AstVar) node, expected);

        // explicit visits
        if (node instanceof AstExpList)  return visit((AstExpList) node);
        if (node instanceof AstTypeList) return visit((AstTypeList) node);

        return node.line; // unknown node => error line
    }

    // list walkers
    public int visit(AstDecList node) {
        for (AstDecList it = node; it != null; it = it.tail) {
            int err = visit(it.head, null);
            if (err != Result.SUCCESS) return err;
        }
        return Result.SUCCESS;
    }

    public int visit(AstStmtList node) {
        for (AstStmtList it = node; it != null; it = it.tail) {
            int err = visit(it.head, null);
            if (err != Result.SUCCESS) return err;
        }
        return Result.SUCCESS;
    }

    public int visit(AstExpList node) {
        for (AstExpList it = node; it != null; it = it.tail) {
            int err = visit(it.head, null);
            if (err != Result.SUCCESS) return err;
        }
        return Result.SUCCESS;
    }

    public int visit(AstTypeList node) {
        // For params: type must exist and can't be void.
        for (AstTypeList it = node; it != null; it = it.tail) {
            Type t = resolveDeclType(it.head);
            if (t == null) return it.head.line;
            if (t == TypeVoid.getInstance()) return it.head.line;
        }
        return Result.SUCCESS;
    }

    // dispatch: declarations
    private int visit(AstDec dec) {
        if (dec == null) return Result.SUCCESS;

        if (dec instanceof AstVarDec)       return visit((AstVarDec) dec);
        if (dec instanceof AstFuncDec)      return visit((AstFuncDec) dec);
        if (dec instanceof AstClassDec)     return visit((AstClassDec) dec);
        if (dec instanceof AstArrayTypedef) return visit((AstArrayTypedef) dec);

        return dec.line;
    }

    // dispatch: statements
    private int visit(AstStmt stmt) {
        if (stmt == null) return Result.SUCCESS;

        if (stmt instanceof AstStmtAssign)   return visit((AstStmtAssign) stmt);
        if (stmt instanceof AstStmtCallExp)  return visit((AstStmtCallExp) stmt);
        if (stmt instanceof AstStmtIf)       return visit((AstStmtIf) stmt);
        if (stmt instanceof AstStmtWhile)    return visit((AstStmtWhile) stmt);
        if (stmt instanceof AstStmtReturn)   return visit((AstStmtReturn) stmt);
        if (stmt instanceof AstStmtVarDec)   return visit((AstStmtVarDec) stmt);

        return stmt.line;
    }

    //helper for name lookup (locals -> members -> global)
    private SymbolTableEntry findEntry(String name) {
        return map.findEntry(name);
    }

    private Type lookupMemberType(TypeClass cls, String name) {
        if (cls == null || name == null) return null;

        if (cls.dataMembers != null) {
            for (Type m : cls.dataMembers) {
                if (m == null || m.name == null) continue;
                if (!name.equals(m.name)) continue;

                if (m instanceof TypeClassVarDec) return ((TypeClassVarDec) m).t;
                if (m instanceof TypeFunction)    return m;
            }
        }

        return (cls.father == null) ? null : lookupMemberType(cls.father, name);
    }

    private TypeClassVarDec lookupFieldMember(TypeClass cls, String name) {
        if (cls == null || name == null) return null;

        if (cls.dataMembers != null) {
            for (Type m : cls.dataMembers) {
                if (m == null || m.name == null) continue;
                if (!name.equals(m.name)) continue;

                return (m instanceof TypeClassVarDec) ? (TypeClassVarDec) m : null;
            }
        }

        return (cls.father == null) ? null : lookupFieldMember(cls.father, name);
    }

    private TypeFunction lookupMethodMember(TypeClass cls, String name) {
        if (cls == null || name == null) return null;

        if (cls.dataMembers != null) {
            for (Type m : cls.dataMembers) {
                if (m == null || m.name == null) continue;
                if (!name.equals(m.name)) continue;

                return (m instanceof TypeFunction) ? (TypeFunction) m : null;
            }
        }

        return (cls.father == null) ? null : lookupMethodMember(cls.father, name);
    }

    // Class-aware lookup for an unqualified id (var or function/method).
    private Type lookupIdClassAware(String name) {
        if (name == null) return null;

        if (currentClass != null) {
            SymbolTableEntry e = findEntry(name);

            // locals first
            if (e != null && e.indx != 0) {
                return e.type;
            }

            // then class chain
            Type member = lookupMemberType(currentClass, name);
            if (member != null) return member;

            // then global
            if (e != null) return e.type;

            return map.find_in_global(name);
        }

        return map.find(name);
    }

    //helper for constant int folding (bounds/size checks)
    private Integer evalConstInt(AstExp e) {
        if (e == null) return null;

        if (e instanceof AstExpInt) {
            return ((AstExpInt) e).value;
        }

        if (e instanceof AstExpBrack) {
            return evalConstInt(((AstExpBrack) e).exp);
        }

        if (e instanceof AstExpBinop) {
            AstExpBinop b = (AstExpBinop) e;

            Integer l = evalConstInt(b.left);
            Integer r = evalConstInt(b.right);
            if (l == null || r == null) return null;

            switch (b.op) {
                case PLUS:   return l + r;
                case MINUS:  return l - r;
                case TIMES:  return l * r;
                case DIVIDE:
                    if (r == 0) return null;
                    return l / r;
                default:
                    return null;
            }
        }

        return null;
    }

    //helper for declared types + compatibility rules
    private Type resolveDeclType(AstType t) {
        if (t == null) return null;

        switch (t.kind) {
            case INT:
                return TypeInt.getInstance();

            case STRING:
                return TypeString.getInstance();

            case VOID:
                return TypeVoid.getInstance();

            case ID: {
                String typeName = t.name;

                Type found = map.find_in_global(typeName);
                if (found == null) return null;

                if (found instanceof TypeClass) {
                    return typeName.equals(((TypeClass) found).name) ? found : null;
                }
                if (found instanceof TypeArray) {
                    return typeName.equals(found.name) ? found : null;
                }

                return null;
            }
        }

        return null;
    }

    private boolean sameExactType(Type a, Type b) {
        if (a == b) return true;
        if (a == null || b == null) return false;

        // arrays: exact = same typedef name, or both anonymous with same element type
        if (a instanceof TypeArray && b instanceof TypeArray) {
            TypeArray aa = (TypeArray) a;
            TypeArray bb = (TypeArray) b;

            if (aa.name != null && bb.name != null) {
                return aa.name.equals(bb.name);
            }
            if (aa.name == null && bb.name == null) {
                return sameExactType(aa.elementType, bb.elementType);
            }
            return false;
        }

        // class: exact by declared class name
        if (a instanceof TypeClass && b instanceof TypeClass) {
            String an = ((TypeClass) a).name;
            String bn = ((TypeClass) b).name;
            return an != null && an.equals(bn);
        }

        return a.getClass() == b.getClass();
    }

    private boolean isSubClassOf(TypeClass sub, TypeClass sup) {
        for (TypeClass c = sub; c != null; c = c.father) {
            if (sameExactType(c, sup)) return true;
        }
        return false;
    }

    // src can be assigned/passed/returned into dst?
    private boolean isCompatible(Type src, Type dst) {
        if (src == null || dst == null) return false;

        // nil -> class/array only
        if (src instanceof TypeNil) {
            return (dst instanceof TypeClass) || (dst instanceof TypeArray);
        }

        // primitives/void must match exactly
        if (dst == TypeInt.getInstance()
                || dst == TypeString.getInstance()
                || dst == TypeVoid.getInstance()) {
            return sameExactType(src, dst);
        }

        // class: allow subclasses
        if (dst instanceof TypeClass) {
            return (src instanceof TypeClass) && isSubClassOf((TypeClass) src, (TypeClass) dst);
        }

        // array: anonymous "new" matches by element type; otherwise must be same typedef
        if (dst instanceof TypeArray) {
            if (!(src instanceof TypeArray)) return false;

            TypeArray s = (TypeArray) src;
            TypeArray d = (TypeArray) dst;

            if (s.name == null) {
                return sameExactType(s.elementType, d.elementType);
            }

            return sameExactType(s, d);
        }

        return false;
    }

    // Can we compare a and b with == ?
    private boolean isComparableForEq(Type a, Type b) {
        if (a == null || b == null) return false;

        // nil comparisons
        if (a instanceof TypeNil && b instanceof TypeNil) return true;
        if (a instanceof TypeNil) return (b instanceof TypeClass) || (b instanceof TypeArray);
        if (b instanceof TypeNil) return (a instanceof TypeClass) || (a instanceof TypeArray);

        // primitive
        if (a == TypeInt.getInstance())    return b == TypeInt.getInstance();
        if (a == TypeString.getInstance()) return b == TypeString.getInstance();

        // arrays: must be exactly the same array type
        if (a instanceof TypeArray && b instanceof TypeArray) {
            return sameExactType(a, b);
        }

        // classes: comparable if one is in the other's chain
        if (a instanceof TypeClass && b instanceof TypeClass) {
            return isSubClassOf((TypeClass) a, (TypeClass) b) || isSubClassOf((TypeClass) b, (TypeClass) a);
        }

        return false;
    }

    //helper for resolving vars (id / field / subscript)
    private static final class VarRes {
        final Type type;     // null on error
        final int errLine;   // SUCCESS on ok, otherwise error line

        private VarRes(Type type, int errLine) {
            this.type = type;
            this.errLine = errLine;
        }

        static VarRes ok(Type t)      { return new VarRes(t, Result.SUCCESS); }
        static VarRes fail(int line)  { return new VarRes(null, line); }

        boolean isOk() { return errLine == Result.SUCCESS; }
    }

    private VarRes resolveVar(AstVar v) {
        if (v == null) return VarRes.fail(-1);

        if (v instanceof AstVarSimple) {
            AstVarSimple s = (AstVarSimple) v;

            Type t = lookupIdClassAware(s.name);
            if (t == null) return VarRes.fail(s.line);

            // disallow using a function/method as a variable
            if (t instanceof TypeFunction) return VarRes.fail(s.line);

            v.type = t;
            return VarRes.ok(t);
        }

        if (v instanceof AstVarField) {
            AstVarField f = (AstVarField) v;

            VarRes base = resolveVar(f.var);
            if (!base.isOk()) return base;

            if (!(base.type instanceof TypeClass)) return VarRes.fail(f.line);

            TypeClassVarDec field = lookupFieldMember((TypeClass) base.type, f.fieldName);
            if (field == null) return VarRes.fail(f.line);

            v.type = field.t;
            return VarRes.ok(field.t);
        }

        if (v instanceof AstVarSubscript) {
            AstVarSubscript a = (AstVarSubscript) v;

            VarRes base = resolveVar(a.var);
            if (!base.isOk()) return base;

            if (!(base.type instanceof TypeArray)) return VarRes.fail(a.line);

            // index must be int
            int idxErr = visit(a.subscript, TypeInt.getInstance());
            if (idxErr != Result.SUCCESS) return VarRes.fail(idxErr);

            // if const => index can't be negative
            Integer idxVal = evalConstInt(a.subscript);
            if (idxVal != null && idxVal < 0) return VarRes.fail(a.subscript.line);

            Type elemType = ((TypeArray) base.type).elementType;
            v.type = elemType;
            return VarRes.ok(elemType);
        }

        return VarRes.fail(v.line);
    }

    private int checkVar(AstVar v, Type expected) {
        VarRes r = resolveVar(v);
        if (!r.isOk()) return r.errLine;

        if (expected != null && !isCompatible(r.type, expected)) return v.line;
        return Result.SUCCESS;
    }

    public int visit(AstVar node, Type expected) {
        return checkVar(node, expected);
    }

    public int visit(AstVarSimple node, Type expected)    { return checkVar(node, expected); }
    public int visit(AstVarField node, Type expected)     { return checkVar(node, expected); }
    public int visit(AstVarSubscript node, Type expected) { return checkVar(node, expected); }

    //helper for resolving expressions + types
    private static final class ExpRes {
        final Type type;
        final int errLine;

        private ExpRes(Type type, int errLine) {
            this.type = type;
            this.errLine = errLine;
        }

        static ExpRes ok(Type t)     { return new ExpRes(t, Result.SUCCESS); }
        static ExpRes fail(int line) { return new ExpRes(null, line); }

        boolean isOk() { return errLine == Result.SUCCESS; }
    }

    private ExpRes okExp(AstExp e, Type t) {
        e.type = t;
        return ExpRes.ok(t);
    }

    private ExpRes resolveExp(AstExp e) {
        if (e == null) return ExpRes.fail(-1);

        if (e instanceof AstExpInt) {
            return okExp(e, TypeInt.getInstance());
        }

        if (e instanceof AstExpString) {
            return okExp(e, TypeString.getInstance());
        }

        if (e instanceof AstExpNull) {
            return okExp(e, TypeNil.getInstance());
        }

        if (e instanceof AstExpBrack) {
            ExpRes inner = resolveExp(((AstExpBrack) e).exp);
            if (!inner.isOk()) return inner;
            return okExp(e, inner.type);
        }

        if (e instanceof AstExpVar) {
            AstVar v = ((AstExpVar) e).var;
            VarRes vr = resolveVar(v);
            if (!vr.isOk()) return ExpRes.fail(vr.errLine);
            return okExp(e, vr.type);
        }

        if (e instanceof AstNewExp) {
            ExpRes r = resolveNewExp((AstNewExp) e);
            if (!r.isOk()) return r;
            return okExp(e, r.type);
        }

        if (e instanceof AstCallExp) {
            ExpRes r = resolveCallExp((AstCallExp) e);
            if (!r.isOk()) return r;
            return okExp(e, r.type);
        }

        if (e instanceof AstExpBinop) {
            ExpRes r = resolveBinop((AstExpBinop) e);
            if (!r.isOk()) return r;
            return okExp(e, r.type);
        }

        return ExpRes.fail(e.line);
    }

    private ExpRes resolveNewExp(AstNewExp node) {
        Type t = resolveDeclType(node.type);
        if (t == null) return ExpRes.fail(node.type.line);

        // new T => only for class types
        if (node.exp == null) {
            if (!(t instanceof TypeClass)) return ExpRes.fail(node.type.line);
            return ExpRes.ok(t);
        }

        // new T[e] => array size must be int, and T can't be void
        if (t == TypeVoid.getInstance()) return ExpRes.fail(node.type.line);

        int err = visit(node.exp, TypeInt.getInstance());
        if (err != Result.SUCCESS) return ExpRes.fail(err);

        // if const => size must be > 0
        Integer sz = evalConstInt(node.exp);
        if (sz != null && sz <= 0) return ExpRes.fail(node.exp.line);

        return ExpRes.ok(TypeArray.anonymous(t));
    }

    private ExpRes resolveCallExp(AstCallExp node) {
        TypeFunction func = null;

        // obj.f(...)
        if (node.obj != null) {
            VarRes objRes = resolveVar(node.obj);
            if (!objRes.isOk()) return ExpRes.fail(objRes.errLine);

            if (!(objRes.type instanceof TypeClass)) return ExpRes.fail(node.line);

            func = lookupMethodMember((TypeClass) objRes.type, node.funcName);
            if (func == null) return ExpRes.fail(node.line);
        }
        // f(...)
        else {
            Type resolved = lookupIdClassAware(node.funcName);
            if (resolved == null) return ExpRes.fail(node.line);
            if (!(resolved instanceof TypeFunction)) return ExpRes.fail(node.line);

            func = (TypeFunction) resolved;
        }

        int argErr = checkArgs(node.args, func.params);
        if (argErr != Result.SUCCESS) return ExpRes.fail(argErr);

        return ExpRes.ok(func.returnType);
    }

    private int checkArgs(AstExpList args, TypeList params) {
        AstExpList a = args;
        TypeList   p = params;

        while (a != null && p != null) {
            int err = visit(a.head, p.head);
            if (err != Result.SUCCESS) return err;
            a = a.tail;
            p = p.tail;
        }

        // arg count mismatch
        if (a != null || p != null) return (args != null ? args.line : -1);

        return Result.SUCCESS;
    }

    private ExpRes resolveBinop(AstExpBinop node) {
        ExpRes l = resolveExp(node.left);
        if (!l.isOk()) return l;

        ExpRes r = resolveExp(node.right);
        if (!r.isOk()) return r;

        switch (node.op) {
            case PLUS:
                // int+int => int, string+string => string
                if (l.type == TypeInt.getInstance() && r.type == TypeInt.getInstance())
                    return ExpRes.ok(TypeInt.getInstance());
                if (l.type == TypeString.getInstance() && r.type == TypeString.getInstance())
                    return ExpRes.ok(TypeString.getInstance());
                return ExpRes.fail(node.line);

            case MINUS:
            case TIMES:
            case LT:
            case GT:
                // int op int => int
                if (l.type == TypeInt.getInstance() && r.type == TypeInt.getInstance())
                    return ExpRes.ok(TypeInt.getInstance());
                return ExpRes.fail(node.line);

            case DIVIDE:
                // int / int => int
                if (!(l.type == TypeInt.getInstance() && r.type == TypeInt.getInstance()))
                    return ExpRes.fail(node.line);

                // if divisor is const => can't be 0
                Integer div = evalConstInt(node.right);
                if (div != null && div == 0) return ExpRes.fail(node.right.line);

                return ExpRes.ok(TypeInt.getInstance());

            case EQ:
                // comparable => int
                if (!isComparableForEq(l.type, r.type)) return ExpRes.fail(node.line);
                return ExpRes.ok(TypeInt.getInstance());
        }

        return ExpRes.fail(node.line);
    }

    private int checkExp(AstExp e, Type expected) {
        ExpRes r = resolveExp(e);
        if (!r.isOk()) return r.errLine;

        if (expected != null && !isCompatible(r.type, expected)) return e.line;
        return Result.SUCCESS;
    }

    public int visit(AstExp node, Type expected) {
        return checkExp(node, expected);
    }

    // statements
    public int visit(AstStmtAssign node) {
        VarRes lhs = resolveVar(node.var);
        if (!lhs.isOk()) return lhs.errLine;

        int err = visit(node.exp, lhs.type);
        if (err != Result.SUCCESS) return err;

        return Result.SUCCESS;
    }

    public int visit(AstStmtCallExp node) {
        return visit(node.callExp, null);
    }

    public int visit(AstStmtVarDec node) {
        return visit(node.varDec, null);
    }

    public int visit(AstStmtIf node) {
        // condition must be int
        int err = visit(node.cond, TypeInt.getInstance());
        if (err != Result.SUCCESS) return err;

        map.beginScope();
        int bodyErr = visit(node.body, null);
        map.endScope();
        if (bodyErr != Result.SUCCESS) return bodyErr;

        if (node.body_optinal != null) {
            map.beginScope();
            int elseErr = visit(node.body_optinal, null);
            map.endScope();
            if (elseErr != Result.SUCCESS) return elseErr;
        }

        return Result.SUCCESS;
    }

    public int visit(AstStmtWhile node) {
        // condition must be int
        int err = visit(node.cond, TypeInt.getInstance());
        if (err != Result.SUCCESS) return err;

        map.beginScope();
        int bodyErr = visit(node.body, null);
        map.endScope();
        if (bodyErr != Result.SUCCESS) return bodyErr;

        return Result.SUCCESS;
    }

    public int visit(AstStmtReturn node) {
        // return only allowed inside a function/method
        if (currentFunction == null) return node.line;

        Type retType = currentFunction.returnType;

        if (retType == TypeVoid.getInstance()) {
            if (node.exp != null) return node.line;
            return Result.SUCCESS;
        }

        if (node.exp == null) return node.line;

        int err = visit(node.exp, retType);
        if (err != Result.SUCCESS) return err;

        return Result.SUCCESS;
    }

    public int visit(AstVarDec node) {
        // variables can't be void
        Type declType = resolveDeclType(node.type);
        if (declType == null) return node.type.line;
        if (declType == TypeVoid.getInstance()) return node.type.line;

        if (!map.isValidDeclName(node.name)) return node.line;

        // check init before enter (avoids self-reference)
        if (node.init != null) {
            int err = visit(node.init, declType);
            if (err != Result.SUCCESS) return err;
        }

        node.symbol = map.enter(node.name, declType);
        
        if(currentFunction != null){
            node.symbol.offset = currentFunction.offset_generator.getOffsetLocal();
            node.symbol.kind = VarKind.LOCAL;
        }
        
        return Result.SUCCESS;
    }

    public int visit(AstArrayTypedef node) {
        // array typedefs are global only
        if (SymbolTable.getindx() != 0) return node.line;

        // element type must exist and can't be void
        Type elem = resolveDeclType(node.arrayType);
        if (elem == null) return node.arrayType.line;
        if (elem == TypeVoid.getInstance()) return node.arrayType.line;

        if (!map.isValidDeclName(node.id)) return node.line;

        TypeArray arr = new TypeArray(elem, node.id);
        map.enter(node.id, arr);

        return Result.SUCCESS;
    }

    public int visit(AstFuncDec node) {
        // functions are global only
        if (SymbolTable.getindx() != 0) return node.line;

        Type retType = resolveDeclType(node.returnType);
        if (retType == null) return node.returnType.line;

        if (!map.isValidDeclName(node.name)) return node.line;

        TypeList paramsTypes = null;
        for (AstTypeList p = node.params; p != null; p = p.tail) {
            Type pt = resolveDeclType(p.head);
            if (pt == null) return p.head.line;
            if (pt == TypeVoid.getInstance()) return p.head.line;
            paramsTypes = appendTypeList(paramsTypes, pt);
        }

        TypeFunction fType = new TypeFunction(retType, node.name, paramsTypes);

        // enter signature first (allows recursion)
        node.symbol = map.enter(node.name, fType);

        return visitFunctionBody(fType, /*ownerClass*/ null, node.params, node.body);
    }

    //helper for checking function/method bodies (scope + params)
    private int visitFunctionBody(TypeFunction funcType,
                                  TypeClass ownerClass,
                                  AstTypeList paramsAst,
                                  AstStmtList body) {
        map.beginScope();

        TypeFunction prevFunc = currentFunction;
        TypeClass prevClass = currentClass;

        currentFunction = funcType;
        currentClass = ownerClass; // null for globals; non-null for methods

        TypeList pTypes = funcType.params;
        for (AstTypeList p = paramsAst; p != null; p = p.tail) {
            if (pTypes == null) {
                int line = p.line;
                currentFunction = prevFunc;
                currentClass = prevClass;
                map.endScope();
                return line;
            }

            if (!map.isValidDeclName(p.name)) {
                int line = p.line;
                currentFunction = prevFunc;
                currentClass = prevClass;
                map.endScope();
                return line;
            }

            p.symbol = map.enter(p.name, pTypes.head);
            p.symbol.offset = currentFunction.offset_generator.getOffsetParam();
            
            pTypes = pTypes.tail;
        }

        int err = Result.SUCCESS;
        if (body != null) {
            err = visit(body, null);
        }

        currentFunction = prevFunc;
        currentClass = prevClass;
        map.endScope();

        return err;
    }

    //helper for class lookup in global scope
    private TypeClass getGlobalClass(String name) {
        Type t = map.find_in_global(name);
        if (t == null) return null;
        if (!t.isClass()) return null;
        return (TypeClass) t;
    }

    //helper for rejecting duplicate/invalid class headers (including extends cycles)
    private boolean isValidClassDeclNoCycle(String className, String fatherName) {
        if (SymbolTable.getindx() != 0) return false;

        if (!map.isValidDeclName(className)) return false;

        if (fatherName == null) return true;

        if (className.equals(fatherName)) return false;

        TypeClass father = getGlobalClass(fatherName);
        if (father == null) return false;

        for (TypeClass it = father; it != null; it = it.father) {
            if (className.equals(it.name)) return false;
        }

        return true;
    }

    //helper for class member rules (overload/override/overshadow)
    private boolean notOverloading(TypeClass cls, TypeFunction newFunc) {
        if (cls == null || newFunc == null) return true;
        if (cls.dataMembers == null) return true;

        for (Type m : cls.dataMembers) {
            if (m instanceof TypeFunction) {
                if (newFunc.name != null && newFunc.name.equals(m.name)) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean sameSignature(TypeFunction a, TypeFunction b) {
        if (a == null || b == null) return false;

        if (!sameTypeForSig(a.returnType, b.returnType)) return false;

        TypeList p1 = a.params;
        TypeList p2 = b.params;

        while (p1 != null && p2 != null) {
            if (!sameTypeForSig(p1.head, p2.head)) return false;
            p1 = p1.tail;
            p2 = p2.tail;
        }

        return (p1 == null && p2 == null);
    }

    // signature type compare (no subclassing, no array interchange)
    private boolean sameTypeForSig(Type x, Type y) {
        if (x == y) return true;
        if (x == null || y == null) return false;

        if (x == TypeInt.getInstance()    && y == TypeInt.getInstance())    return true;
        if (x == TypeString.getInstance() && y == TypeString.getInstance()) return true;
        if (x == TypeVoid.getInstance()   && y == TypeVoid.getInstance())   return true;

        if (x instanceof TypeClass && y instanceof TypeClass) {
            return ((TypeClass) x).name != null && ((TypeClass) x).name.equals(((TypeClass) y).name);
        }

        if (x instanceof TypeArray && y instanceof TypeArray) {
            return x == y;
        }

        return false;
    }

    private boolean isCorrectOverriding(TypeClass cls, TypeFunction newFunc) {
        if (cls == null || newFunc == null) return true;

        for (TypeClass sup = cls.father; sup != null; sup = sup.father) {
            if (sup.dataMembers == null) continue;

            for (Type m : sup.dataMembers) {
                if (m == null || m.name == null) continue;
                if (!m.name.equals(newFunc.name)) continue;

                if (!(m instanceof TypeFunction)) return false;
                return sameSignature((TypeFunction) m, newFunc);
            }
        }

        return true;
    }

    private boolean notOvershadowing(TypeClass cls, Type newMember) {
        if (cls == null || newMember == null) return true;
        if (newMember.name == null) return true;

        boolean newIsMethod = (newMember instanceof TypeFunction);

        for (TypeClass c = cls; c != null; c = c.father) {
            if (c.dataMembers == null) continue;

            for (Type m : c.dataMembers) {
                if (m == null || m.name == null) continue;
                if (!newMember.name.equals(m.name)) continue;

                boolean mIsMethod = (m instanceof TypeFunction);

                if (!newIsMethod) {
                    return false;
                } else {
                    if (!mIsMethod) return false;
                }
            }
        }

        return true;
    }

    //helper for building TypeList
    private TypeList appendTypeList(TypeList list, Type x) {
        if (list == null) return new TypeList(x, null);

        TypeList it = list;
        while (it.tail != null) it = it.tail;
        it.tail = new TypeList(x, null);
        return list;
    }

    public int visit(AstClassDec node) {
        // global only + no duplicates + valid extends + no cycles
        if (!isValidClassDeclNoCycle(node.name, node.ParentName)) return node.line;

        TypeClass father = null;
        if (node.ParentName != null) {
            father = getGlobalClass(node.ParentName);
            if (father == null) return node.line;
        }

        // enter class early so members can reference it
        TypeClass cls = new TypeClass(father, node.name, null);
        ((Type) cls).name = node.name;

        node.symbol = map.enter(node.name, cls);

        map.beginScope();

        TypeClass prevClass = currentClass;
        currentClass = cls;

        TypeList members = null;

        for (AstCFieldList it = node.fields; it != null; it = it.tail) {
            AstDec d = it.head;

            if (d instanceof AstVarDec) {
                AstVarDec vd = (AstVarDec) d;

                Type fieldType = resolveDeclType(vd.type);
                if (fieldType == null) { cleanupClassScope(prevClass); return vd.type.line; }
                if (fieldType == TypeVoid.getInstance()) { cleanupClassScope(prevClass); return vd.type.line; }

                if (!map.isValidDeclName(vd.name)) { cleanupClassScope(prevClass); return vd.line; }

                TypeClassVarDec fieldMember = new TypeClassVarDec(fieldType, vd.name);
                if (!notOvershadowing(cls, fieldMember)) { cleanupClassScope(prevClass); return vd.line; }

                // check init before enter (avoids self-reference)
                if (vd.init != null) {
                    int err = visit(vd.init, fieldType);
                    if (err != Result.SUCCESS) { cleanupClassScope(prevClass); return err; }
                }

                // Creating entry in symbol table and adding offset and pointer. 
                vd.symbol = map.enter(vd.name, fieldType);
                vd.symbol.kind = VarKind.FIELD;
                vd.symbol.offset = currentClass.offset_generator.getOffsetField();

                members = appendTypeList(members, fieldMember);
                cls.dataMembers = members;
            }

            else if (d instanceof AstFuncDec) {
                AstFuncDec fd = (AstFuncDec) d;

                Type retType = resolveDeclType(fd.returnType);
                if (retType == null) { cleanupClassScope(prevClass); return fd.returnType.line; }

                if (!map.isValidDeclName(fd.name)) { cleanupClassScope(prevClass); return fd.line; }

                TypeList params = null;
                for (AstTypeList p = fd.params; p != null; p = p.tail) {
                    Type pt = resolveDeclType(p.head);
                    if (pt == null) { cleanupClassScope(prevClass); return p.head.line; }
                    if (pt == TypeVoid.getInstance()) { cleanupClassScope(prevClass); return p.head.line; }
                    params = appendTypeList(params, pt);
                }

                TypeFunction methodType = new TypeFunction(retType, fd.name, params, true);

                if (!notOvershadowing(cls, methodType)) { cleanupClassScope(prevClass); return fd.line; }
                if (!notOverloading(cls, methodType))   { cleanupClassScope(prevClass); return fd.line; }
                if (!isCorrectOverriding(cls, methodType)) { cleanupClassScope(prevClass); return fd.line; }
                
                // Creating entry in symbol table.
                fd.symbol = map.enter(fd.name, methodType);
                fd.symbol.offset = currentClass.offset_generator.getOffsetMethod();
                fd.symbol.kind = VarKind.FIELD;

                members = appendTypeList(members, methodType);
                cls.dataMembers = members;

                // check body now so methods only see earlier members
                int bodyErr = visitFunctionBody(methodType, cls, fd.params, fd.body);
                if (bodyErr != Result.SUCCESS) { cleanupClassScope(prevClass); return bodyErr; }
            }

            else {
                cleanupClassScope(prevClass);
                return d.line;
            }
        }

        cls.dataMembers = members;

        currentClass = prevClass;
        map.endScope();

        return Result.SUCCESS;
    }

    //helper for unwinding class scope on error
    private void cleanupClassScope(TypeClass prevClass) {
        currentClass = prevClass;
        map.endScope();
    }
}
