package ir;

import ast.*;
import temp.*;
import java.util.*;
import symboltable.*;
import types.*;
import mips.*;

public final class IrGenVisitor
{
    private final Ir ir = Ir.getInstance();

    // Creates temporary registers.
    private final TempFactory tf = TempFactory.getInstance();

    // Saves the labels we will use later in runtime (Usage in MipsGenerator).
    private final MipsGloballabels mgl = MipsGloballabels.getInstance();
    // Saves the offsets of the fields for each class.
    private final MipsClassOffsets mco = MipsClassOffsets.getInstance();

    // Saves the the name of the variables in Mips language (For local and global variables).
    private final Deque<Map<String, String>> scopes = new ArrayDeque<>();
    // Saves the the starting labels of the global functions.
    private final Map<String, String> map_functions_label = new HashMap<>();

    // Map for getting ast class objects.
    private final Map<String, AstClassDec> map_class = new HashMap<>();
    // Map for getting the size that we need for an object.
    private final Map<String, Integer> map_class_size = new HashMap<>();


    // Mapping for the constant strings to the right label in the memory.
    private final Map<String, String> scopes_strings = new HashMap<>();
    private int stringIdCounter = 0;

    private final SymbolTable map;
    private AstClassDec currentclass = null;
    private AstClassDec prevclass = null;

    private AstFuncDec currentFunc = null;
    private AstFuncDec prevFunc = null;

    AstClassDec currentclass_newcall = null;

    private int varIdCounter = 0;

    public IrGenVisitor(SymbolTable map) {
        this.map = map;
    }

    public void generate(AstDecList root)
    {
        scopes.clear();
        scopes.push(new HashMap<>());
        varIdCounter = 0;

        if (root == null) return;

        List<AstVarDec> globalVarsInOrder = new ArrayList<>();
        List<AstFuncDec> functionsInOrder = new ArrayList<>();
        List<AstClassDec> classesInOrder = new ArrayList<>();

        AstFuncDec mainFunc = null;

        // We split the object so we can initial globals and check if we have main function.
        // Then we create global functions and lastly classes.
        for (AstDecList it = root; it != null; it = it.tail)
        {
            AstDec d = it.head;

            if (d instanceof AstVarDec)
            {
                AstVarDec vd = (AstVarDec) d;
                globalVarsInOrder.add(vd);
                scopes.peek().put(vd.name, "g_" + vd.name);
            }
            else if (d instanceof AstFuncDec)
            {
                AstFuncDec f = (AstFuncDec) d;
                if ("main".equals(f.name))
                {
                    mainFunc = f;
                }
                else
                {
                    map_functions_label.put(f.name, IrCommand.getFreshLabel(f.name));
                    functionsInOrder.add(f);
                }
            }
            else if (d instanceof AstClassDec)
            {
                AstClassDec cd = (AstClassDec) d;
                map_class.put(cd.name, cd);
                classesInOrder.add(cd);
            }
        }

        if (mainFunc == null) {
            throw new RuntimeException("No main() found");
        }

        // globals
        for (AstVarDec vd : globalVarsInOrder)
        {
            ir.AddIrCommand(new IrCommandAllocate("g_" + vd.name));
        }

        // build class layouts + vtables
        for (AstClassDec cd : classesInOrder)
        {
            int size = 0;

            ir.AddIrCommand(new IrCommandLabel("vt_" + cd.name));

            Map<String, String> related_methods = new HashMap<>();
            Stack<AstClassDec> ancestors = new Stack<>();
            Queue<String> cls_func_names = new ArrayDeque<>();
            Set<String> cls_var_names = new HashSet<>();

            TypeClass cls = (TypeClass) cd.symbol.type;

            while (cls != null) {
                AstClassDec current = map_class.get(cls.name);
                ancestors.add(current);
                cls = cls.father;
            }

            int offset = 4; // field offsets start after vtable ptr
            while (!ancestors.empty()) {
                AstClassDec current = ancestors.pop();

                for (AstCFieldList fl = current.fields; fl != null; fl = fl.tail) {
                    if (fl.head instanceof AstVarDec) {
                        AstVarDec vd = (AstVarDec) fl.head;
                        if (!cls_var_names.contains(vd.name)) {
                            mco.put(cd.name, vd.name, offset);
                            cls_var_names.add(vd.name);
                            size++;
                            offset += 4;
                        }
                    }

                    if (fl.head instanceof AstFuncDec) {
                        AstFuncDec fd = (AstFuncDec) fl.head;
                        related_methods.put(fd.name, current.name + "_" + fd.name);
                        if (!cls_func_names.contains(fd.name)) {
                            cls_func_names.add(fd.name);
                        }
                    }
                }
            }

            map_class_size.put(cd.name, size);

            offset = 0;
            while (!cls_func_names.isEmpty()) {
                String funcName = cls_func_names.poll();
                String methodlabel = related_methods.get(funcName);

                ir.AddIrCommand(new IrCommandAllocate(null, methodlabel));
                mco.put(cd.name, funcName, offset);
                offset += 4;
            }
        }

        // text
        ir.AddIrCommand(new IrCommandLabel("text"));

        // Runtime label functions (later usage in MipsGenerator)
        mgl.add("bound", IrCommand.getFreshLabel("bound"));
        mgl.add("div_zero", IrCommand.getFreshLabel("div_zero"));

        mgl.add("str_eq", IrCommand.getFreshLabel("str_eq"));
        mgl.add("str_eq_loop", IrCommand.getFreshLabel("str_eq_loop"));
        mgl.add("str_neq_label", IrCommand.getFreshLabel("str_neq_label"));
        mgl.add("str_eq_end", IrCommand.getFreshLabel("str_eq_end"));

        mgl.add("str_length", IrCommand.getFreshLabel("str_length"));
        mgl.add("str_length_loop", IrCommand.getFreshLabel("str_length_loop"));
        mgl.add("str_length_end", IrCommand.getFreshLabel("str_length_end"));

        mgl.add("str_add", IrCommand.getFreshLabel("str_add"));
        mgl.add("str_add_loop", IrCommand.getFreshLabel("str_add_loop"));
        mgl.add("str_add_end", IrCommand.getFreshLabel("str_add_end"));

        mgl.add("nil_eq", IrCommand.getFreshLabel("nil_eq"));
        mgl.add("array_access_check", IrCommand.getFreshLabel("array_access_check"));
        mgl.add("array_allocate_check", IrCommand.getFreshLabel("array_allocate_check"));

        ir.AddIrCommand(new IrCommandRuntime());

        // user main function
        prevFunc = currentFunc;
        currentFunc = mainFunc;
        genMain(mainFunc);
        currentFunc = prevFunc;

        // global funcs
        for (AstFuncDec f : functionsInOrder)
        {
            prevFunc = currentFunc;
            currentFunc = f;
            genFuncDec(f);
            currentFunc = prevFunc;
        }

        // class methods
        for (AstClassDec cls : classesInOrder)
        {
            prevclass = currentclass;
            currentclass = cls;

            ArrayList<AstFuncDec> fd_list = new ArrayList<>();

            if (cls.fields != null) {
                for (AstCFieldList cf = cls.fields; cf != null; cf = cf.tail) {
                    AstDec d = cf.head;
                    if (d instanceof AstFuncDec) {
                        fd_list.add((AstFuncDec) d);
                    }
                }
            }

            for (AstFuncDec fd : fd_list) {
                genFuncDec(fd);
            }

            currentclass = prevclass;
        }

        // SPIM entry (runtime code starts here)
        ir.AddIrCommand(new IrCommandLabel("main"));

        // init globals
        if (!globalVarsInOrder.isEmpty()) {
            for (AstVarDec vd : globalVarsInOrder) {
                genVarDec(vd, null);
            }
        }

        ir.AddIrCommand(new IrCommandJal("user_main"));
    }


    private void beginScope()
    {
        scopes.push(new HashMap<>());
    }

    private void endScope()
    {
        scopes.pop();
    }

    private String declareVar(String baseName)
    {
        String key = baseName + "_" + (varIdCounter++);
        scopes.peek().put(baseName, key);
        return key;
    }

    // Find the location of the variable in memory.
    private String lookupVarKey(String baseName, int line)
    {
        for (Map<String, String> scope : scopes) {
            String key = scope.get(baseName);
            if (key != null) return key;
        }
        throw new RuntimeException("IRGen: undefined variable '" + baseName + "' at line " + line);
    }

    private String lookupVarKeyNullable(String baseName)
    {
        for (Map<String, String> scope : scopes) {
            String key = scope.get(baseName);
            if (key != null) return key;
        }
        return null;
    }

    private boolean isFieldInClassHierarchy(AstClassDec cls, String name)
    {
        AstClassDec curr = cls;
        while (curr != null) {
            for (AstCFieldList fl = curr.fields; fl != null; fl = fl.tail) {
                if (fl.head instanceof AstVarDec) {
                    AstVarDec vd = (AstVarDec) fl.head;
                    if (vd.name.equals(name)) {
                        return true;
                    }
                }
            }
            curr = map_class.get(curr.ParentName);
        }
        return false;
    }

    // help function for methods
    private Temp loadThisPtr()
    {
        Temp thisPtr = tf.getFreshTemp();
        ir.AddIrCommand(new IrCommandLoad(thisPtr, "8($fp)"));
        ir.AddIrCommand(new IrCommandCheckNil(thisPtr));
        return thisPtr;
    }

    // help function simpleVar
    private String varKeyFromAstVar(AstVar v)
    {
        if (v instanceof AstVarSimple)
        {
            AstVarSimple s = (AstVarSimple) v;
            return lookupVarKey(s.name, s.line);
        }

        throw new RuntimeException("IRGen: unsupported var kind at line " + v.line);
    }


    // user main function generator
    private void genMain(AstFuncDec mainFunc)
    {
        beginScope();

        ir.AddIrCommand(new IrCommandLabel("user_main"));
        TypeFunction typefunc = (TypeFunction) mainFunc.symbol.type;
        ir.AddIrCommand(new IrCommandPrologue(typefunc.offset_generator.getFrameOffset()));

        genStmtList(mainFunc.body, "user_main_epilogue");
        ir.AddIrCommand(new IrCommandJumpLabel("user_main_epilogue"));
        ir.AddIrCommand(new IrCommandLabel("user_main_epilogue"));
        ir.AddIrCommand(new IrCommandEpilogue());

        endScope();
    }


    private void genStmtList(AstStmtList list, String functionEndLabel)
    {
        for (AstStmtList it = list; it != null; it = it.tail) {
            genStmt(it.head, functionEndLabel);
        }
    }

    private void genStmt(AstStmt s, String functionEndLabel)
    {
        if (s == null) return;

        if (s instanceof AstStmtVarDec)
        {
            AstVarDec vd = ((AstStmtVarDec) s).varDec;
            genVarDec(vd, null);
            return;
        }

        if (s instanceof AstStmtAssign) {
            AstStmtAssign a = (AstStmtAssign) s;

            if (a.var instanceof AstVarSimple) {
                AstVarSimple vs = (AstVarSimple) a.var;

                String key = lookupVarKeyNullable(vs.name);
                if (key != null) {
                    Temp rhs = genExp(a.exp);
                    ir.AddIrCommand(new IrCommandStore(key, rhs));
                    return;
                }

                if (currentclass != null && isFieldInClassHierarchy(currentclass, vs.name)) {
                    Temp thisPtr = loadThisPtr();

                    Temp off = tf.getFreshTemp();
                    ir.AddIrCommand(new IrCommandConstInt(off, mco.getOffset(currentclass.name, vs.name)));

                    Temp addr = tf.getFreshTemp();
                    ir.AddIrCommand(new IrCommandBinopAddIntegers(addr, thisPtr, off));

                    Temp rhs = genExp(a.exp);
                    ir.AddIrCommand(new IrCommandStoreField(addr, rhs, 0));
                    return;
                }

                throw new RuntimeException("IRGen: undefined variable '" + vs.name + "' at line " + vs.line);
            }

            if (a.var instanceof AstVarField) {
                AstVarField vf = (AstVarField) a.var;

                Temp obj = genExp(new AstExpVar(vf.var, -1, -1));
                ir.AddIrCommand(new IrCommandCheckNil(obj));

                Temp off = tf.getFreshTemp();
                ir.AddIrCommand(new IrCommandConstInt(off, mco.getOffset(vf.var.type.name, vf.fieldName)));

                Temp addr = tf.getFreshTemp();
                ir.AddIrCommand(new IrCommandBinopAddIntegers(addr, obj, off));

                Temp rhs = genExp(a.exp);
                ir.AddIrCommand(new IrCommandStoreField(addr, rhs, 0));
                return;
            }

            if (a.var instanceof AstVarSubscript) {
                AstVarSubscript vs = (AstVarSubscript) a.var;

                Temp arr = genExp(new AstExpVar(vs.var, -1, -1));
                Temp idx = genExp(vs.subscript);
                Temp addr = tf.getFreshTemp();

                ir.AddIrCommand(new IrCommandArrayElemAddress(addr, arr, idx));

                Temp rhs = genExp(a.exp);
                ir.AddIrCommand(new IrCommandStoreField(addr, rhs, 0));
                return;
            }

            throw new RuntimeException("unsupported assignment lvalue at line " + s.line);
        }

        if (s instanceof AstStmtCallExp)
        {
            genCall(((AstStmtCallExp) s).callExp);
            return;
        }

        if (s instanceof AstStmtIf)
        {
            genIf((AstStmtIf) s, functionEndLabel);
            return;
        }

        if (s instanceof AstStmtWhile)
        {
            genWhile((AstStmtWhile) s, functionEndLabel);
            return;
        }

        if (s instanceof AstStmtReturn)
        {
            if (currentFunc != null) {
                if (currentFunc.returnType.kind != AstType.Kind.VOID) {
                    AstStmtReturn sr = (AstStmtReturn) s;
                    Temp t = genExp(sr.exp);
                    ir.AddIrCommand(new IrCommandReturn(t));
                }
            }
            ir.AddIrCommand(new IrCommandJumpLabel(functionEndLabel));
            return;
        }

        throw new RuntimeException("IRGen: unsupported statement at line " + s.line);
    }

    private void genIf(AstStmtIf node, String functionEndLabel)
    {
        Temp cond = genExp(node.cond);
        String labelEnd = IrCommand.getFreshLabel("if_end");

        if (node.body_optinal == null)
        {
            ir.AddIrCommand(new IrCommandJumpIfEqToZero(cond, labelEnd));

            beginScope();
            genStmtList(node.body, functionEndLabel);
            endScope();

            ir.AddIrCommand(new IrCommandLabel(labelEnd));
        }
        else
        {
            String labelElse = IrCommand.getFreshLabel("if_else");

            ir.AddIrCommand(new IrCommandJumpIfEqToZero(cond, labelElse));

            beginScope();
            genStmtList(node.body, functionEndLabel);
            endScope();

            ir.AddIrCommand(new IrCommandJumpLabel(labelEnd));
            ir.AddIrCommand(new IrCommandLabel(labelElse));

            beginScope();
            genStmtList(node.body_optinal, functionEndLabel);
            endScope();

            ir.AddIrCommand(new IrCommandLabel(labelEnd));
        }
    }

    private void genWhile(AstStmtWhile node, String functionEndLabel)
    {
        String labelStart = IrCommand.getFreshLabel("while_start");
        String labelEnd = IrCommand.getFreshLabel("while_end");

        ir.AddIrCommand(new IrCommandLabel(labelStart));

        Temp cond = genExp(node.cond);
        ir.AddIrCommand(new IrCommandJumpIfEqToZero(cond, labelEnd));

        beginScope();
        genStmtList(node.body, functionEndLabel);
        endScope();

        ir.AddIrCommand(new IrCommandJumpLabel(labelStart));
        ir.AddIrCommand(new IrCommandLabel(labelEnd));
    }

    private void genCall(AstCallExp ce)
    {
        genCallCommon(ce, false);
    }

    private void genVarDec(AstVarDec vd, Temp clsptr)
    {
        if (vd == null) return;

        Temp initTemp = null;
        if (vd.init != null) {
            initTemp = genExp(vd.init);
        }

        if (vd.symbol.kind == VarKind.GLOBAL) {
            scopes.peek().put(vd.name, "g_" + vd.name);
        }
        else if (vd.symbol.kind == VarKind.LOCAL) {
            scopes.peek().put(vd.name, vd.symbol.offset + "($fp)");
        }
        else if (vd.symbol.kind == VarKind.FIELD) {
            // We will be here when we run genObject.
            if (clsptr == null) {
                throw new RuntimeException("FIELD init requires object pointer for " + vd.name);
            }

            int fieldOffset = mco.getOffset(currentclass.name, vd.name);

            Temp value;
            if (initTemp != null) {
                value = initTemp;
            } else {
                value = tf.getFreshTemp();
                ir.AddIrCommand(new IrCommandConstInt(value, 0));
            }

            ir.AddIrCommand(new IrCommandStoreField(clsptr, value, fieldOffset));
            return;
        }

        if (initTemp != null)
        {
            ir.AddIrCommand(new IrCommandStore(scopes.peek().get(vd.name), initTemp));
        }
    }

    private void genFuncDec(AstFuncDec f)
    {
        if (f == null) return;

        prevFunc = currentFunc;
        currentFunc = f;

        String funcLabel;
        if(currentclass != null) funcLabel = currentclass.name + "_" + f.name;
        else funcLabel = map_functions_label.get(f.name);
        String endLabel = funcLabel + "_end";
        String epilogue = funcLabel + "_epilogue";

        ir.AddIrCommand(new IrCommandLabel(funcLabel));

        TypeFunction typefunc = (TypeFunction) f.symbol.type;
        ir.AddIrCommand(new IrCommandPrologue(typefunc.offset_generator.getFrameOffset()));

        beginScope();

        if (f.params != null) {
            for (AstTypeList p = f.params; p != null; p = p.tail) {
                scopes.peek().put(p.name, p.symbol.offset + "($fp)");
            }
        }

        if (f.body != null) {
            genStmtList(f.body, endLabel);
        }

        ir.AddIrCommand(new IrCommandLabel(endLabel));
        ir.AddIrCommand(new IrCommandJumpLabel(epilogue));
        ir.AddIrCommand(new IrCommandLabel(epilogue));
        ir.AddIrCommand(new IrCommandEpilogue());

        endScope();
        currentFunc = prevFunc;
    }

    private Temp genCallCommon(AstCallExp ce, boolean needResult)
    {
        if (ce.obj == null)
        {
            if (ce.funcName.equals("PrintInt")) {
                Temp t = genExp(ce.args.head);
                ir.AddIrCommand(new IrCommandPrintInt(t));
            }
            else if (ce.funcName.equals("PrintString")) {
                Temp t = genExp(ce.args.head);
                ir.AddIrCommand(new IrCommandPrintString(t));
            }
            else {
                ArrayList<Temp> args = new ArrayList<>();
                for (AstExpList it = ce.args; it != null; it = it.tail) {
                    args.add(genExp(it.head));
                }

                for (int i = args.size() - 1; i >= 0; i--) {
                    ir.AddIrCommand(new IrCommandStoreStack(args.get(i)));
                }

                ir.AddIrCommand(new IrCommandJal(map_functions_label.get(ce.funcName)));

                if (!args.isEmpty()) {
                    ir.AddIrCommand(new IrCommandAdduSp(4 * args.size()));
                }

                if (needResult) {
                    Temp ret = tf.getFreshTemp();
                    ir.AddIrCommand(new IrCommandRestoreReturnVal(ret));
                    return ret;
                }
            }
        }
        else
        {
            ArrayList<Temp> args = new ArrayList<>();
            Temp obj = genExp(new AstExpVar(ce.obj, -1, -1));

            ir.AddIrCommand(new IrCommandCheckNil(obj));

            args.add(obj);
            for (AstExpList it = ce.args; it != null; it = it.tail) {
                args.add(genExp(it.head));
            }

            for (int i = args.size() - 1; i >= 0; i--) {
                ir.AddIrCommand(new IrCommandStoreStack(args.get(i)));
            }

            ir.AddIrCommand(new IrCommandVirtualCall(obj, ce.funcName, ce.obj.type.name));

            if (!args.isEmpty()) {
                ir.AddIrCommand(new IrCommandAdduSp(4 * args.size()));
            }

            if (needResult) {
                Temp ret = tf.getFreshTemp();
                ir.AddIrCommand(new IrCommandRestoreReturnVal(ret));
                return ret;
            }
        }

        return null;
    }

    private Temp genExp(AstExp e)
    {
        if (e == null) {
            throw new RuntimeException("IRGen: null expression");
        }

        if (e instanceof AstExpInt)
        {
            Temp t = tf.getFreshTemp();
            ir.AddIrCommand(new IrCommandConstInt(t, ((AstExpInt) e).value));
            return t;
        }

        if (e instanceof AstExpNull)
        {
            Temp t = tf.getFreshTemp();
            ir.AddIrCommand(new IrCommandConstInt(t, 0));
            return t;
        }

        if (e instanceof AstExpBrack)
        {
            return genExp(((AstExpBrack) e).exp);
        }

        if (e instanceof AstExpVar)
        {
            AstVar v = ((AstExpVar) e).var;

            if (v instanceof AstVarSimple) {
                AstVarSimple vs = (AstVarSimple) v;

                String key = lookupVarKeyNullable(vs.name);
                if (key != null) {
                    Temp val = tf.getFreshTemp();
                    ir.AddIrCommand(new IrCommandLoad(val, key));
                    return val;
                }

                if (currentclass != null && isFieldInClassHierarchy(currentclass, vs.name)) {
                    Temp thisPtr = loadThisPtr();

                    Temp off = tf.getFreshTemp();
                    ir.AddIrCommand(new IrCommandConstInt(off, mco.getOffset(currentclass.name, vs.name)));

                    Temp addr = tf.getFreshTemp();
                    ir.AddIrCommand(new IrCommandBinopAddIntegers(addr, thisPtr, off));

                    Temp val = tf.getFreshTemp();
                    ir.AddIrCommand(new IrCommandLoadRegister(val, addr, 0));
                    return val;
                }

                throw new RuntimeException("IRGen: undefined variable '" + vs.name + "' at line " + vs.line);
            }

            if (v instanceof AstVarField) {
                AstVarField vf = (AstVarField) v;

                Temp obj = genExp(new AstExpVar(vf.var, -1, -1));
                ir.AddIrCommand(new IrCommandCheckNil(obj));

                Temp off = tf.getFreshTemp();
                ir.AddIrCommand(new IrCommandConstInt(off, mco.getOffset(vf.var.type.name, vf.fieldName)));

                Temp addr = tf.getFreshTemp();
                ir.AddIrCommand(new IrCommandBinopAddIntegers(addr, obj, off));

                Temp dst = tf.getFreshTemp();
                ir.AddIrCommand(new IrCommandLoadRegister(dst, addr, 0));
                return dst;
            }

            if (v instanceof AstVarSubscript) {
                AstVarSubscript vs = (AstVarSubscript) v;

                Temp arr = genExp(new AstExpVar(vs.var, -1, -1));
                ir.AddIrCommand(new IrCommandCheckNil(arr));

                Temp index = genExp(vs.subscript);

                Temp dst = tf.getFreshTemp();
                ir.AddIrCommand(new IrCommandArrayAccess(dst, arr, index));
                return dst;
            }

            throw new RuntimeException("IRGen: unsupported var kind at line " + v.line);
        }

        if (e instanceof AstExpBinop)
        {
            AstExpBinop b = (AstExpBinop) e;

            Temp t1 = genExp(b.left);
            Temp t2 = genExp(b.right);
            Temp dst = tf.getFreshTemp();

            Type leftType = b.left.type;
            Type rightType = b.right.type;

            boolean isStringOp = (leftType == TypeString.getInstance() &&
                    (rightType == TypeString.getInstance() || rightType instanceof TypeNil));
            boolean isIntOp = (leftType == TypeInt.getInstance() && rightType == TypeInt.getInstance());
            boolean isclassOp = (leftType instanceof TypeClass &&
                    (rightType instanceof TypeClass || rightType instanceof TypeNil));
            boolean isarrayOp = (leftType instanceof TypeArray &&
                    (rightType instanceof TypeArray || rightType instanceof TypeNil));

            if (isStringOp)
            {
                switch (b.op)
                {
                    case PLUS:
                        ir.AddIrCommand(new IrCommandCheckNil(t1));
                        ir.AddIrCommand(new IrCommandCheckNil(t2));
                        ir.AddIrCommand(new IrCommandBinopAddStrings(dst, t1, t2));
                        return dst;

                    case EQ:
                        ir.AddIrCommand(new IrCommandBinopEqStrings(dst, t1, t2));
                        return dst;

                    default:
                        throw new RuntimeException("IRGen: unsupported string binop at line " + e.line);
                }
            }

            if (isIntOp)
            {
                switch (b.op)
                {
                    case PLUS:
                        ir.AddIrCommand(new IrCommandBinopAddIntegers(dst, t1, t2));
                        ir.AddIrCommand(new IrCommandBoundCheck(dst));
                        return dst;

                    case TIMES:
                        ir.AddIrCommand(new IrCommandBinopMulIntegers(dst, t1, t2));
                        ir.AddIrCommand(new IrCommandBoundCheck(dst));
                        return dst;

                    case MINUS:
                        ir.AddIrCommand(new IrCommandBinopSubIntegers(dst, t1, t2));
                        ir.AddIrCommand(new IrCommandBoundCheck(dst));
                        return dst;

                    case DIVIDE:
                        ir.AddIrCommand(new IrCommandBinopDivIntegers(dst, t1, t2));
                        ir.AddIrCommand(new IrCommandBoundCheck(dst));
                        return dst;

                    case EQ:
                        ir.AddIrCommand(new IrCommandBinopEqIntegers(dst, t1, t2));
                        return dst;

                    case LT:
                        ir.AddIrCommand(new IrCommandBinopLtIntegers(dst, t1, t2));
                        return dst;

                    case GT:
                        ir.AddIrCommand(new IrCommandBinopGtIntegers(dst, t1, t2));
                        return dst;

                    default:
                        throw new RuntimeException("IRGen: unsupported int binop at line " + e.line);
                }
            }

            if (isclassOp || isarrayOp)
            {
                switch (b.op)
                {
                    case EQ:
                        ir.AddIrCommand(new IrCommandBinopEqIntegers(dst, t1, t2));
                        return dst;

                    default:
                        throw new RuntimeException("IRGen: unsupported ref binop at line " + e.line);
                }
            }

            throw new RuntimeException("IRGen: unsupported binop types at line " + e.line);
        }

        if (e instanceof AstExpString)
        {
            AstExpString es = (AstExpString) e;
            Temp t = tf.getFreshTemp();

            if (es.type != TypeNil.getInstance()) {
                String str_const = "str_const" + "_" + stringIdCounter++;
                scopes_strings.put(es.string, str_const);
                IrCommandConstString c = new IrCommandConstString(t, es.string, str_const);
                mgl.add_queue(c);
                ir.AddIrCommand(c);
            } else {
                ir.AddIrCommand(new IrCommandConstInt(t, 0));
            }

            return t;
        }

        if (e instanceof AstCallExp) {
            return genCallCommon((AstCallExp) e, true);
        }

        if (e instanceof AstNewExp)
        {
            AstNewExp ne = (AstNewExp) e;
            Temp ret = tf.getFreshTemp();
            AstClassDec cls = map_class.get(ne.type.name);
            Type ty = map.find_in_global(ne.type.name);

            if (ne.exp == null) {
                ir.AddIrCommand(new IrCommandNewClass(ret, (TypeClass) ty, map_class_size.get(cls.name)));
                genObject(cls, ret);
                return ret;
            } else {
                Temp len = genExp(ne.exp);
                ir.AddIrCommand(new IrCommandNewArray(ret, len));
                return ret;
            }
        }

        throw new RuntimeException("IRGen: unsupported expression at line " + e.line);
    }


    // Each time we create a new object. We run the var declaration of the class to init the values.
    public void genObject(AstClassDec cls, Temp t)
    {
        beginScope();

        prevclass = currentclass;
        currentclass = cls;

        Stack<AstClassDec> ancestors = new Stack<>();
        AstClassDec temp = cls;

        while (temp != null) {
            ancestors.add(temp);
            temp = map_class.get(temp.ParentName);
        }

        while (!ancestors.empty()) {
            temp = ancestors.pop();
            for (AstCFieldList fl = temp.fields; fl != null; fl = fl.tail) {
                if (fl.head instanceof AstVarDec) {
                    genVarDec((AstVarDec) fl.head, t);
                }
            }
        }

        currentclass = prevclass;
        endScope();
    }
}