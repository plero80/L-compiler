package ast;
import symboltable.*;


public class AstFuncDec extends AstDec {
    public final AstType returnType;
    public final String name;
    public final AstTypeList params;   // may be null
    public final AstStmtList body;     // may be null
    public SymbolTableEntry symbol;

    public AstFuncDec(AstType returnType,
                      String name,
                      AstTypeList params,
                      AstStmtList body,
                      int line,
                      int column) {
        super(line, column);

        //System.out.format("====================== funcdec -> type ID LPAREN typelist RPAREN stmtlist\n");

        this.returnType = returnType;
        this.name = name;
        this.params = params;
        this.body = body;
        symbol = null;
    }

    @Override
    public void printMe() {
        //System.out.format("AST NODE FUNC DEC\n");

        if (returnType != null) returnType.printMe();
        if (params != null)     params.printMe();
        if (body != null)       body.printMe();

        AstGraphviz.getInstance().logNode(
                serialNumber,
                String.format("FUNC DEC\n%s", name));

        if (returnType != null) {
            AstGraphviz.getInstance().logEdge(serialNumber, returnType.serialNumber);
        }
        if (params != null) {
            AstGraphviz.getInstance().logEdge(serialNumber, params.serialNumber);
        }
        if (body != null) {
            AstGraphviz.getInstance().logEdge(serialNumber, body.serialNumber);
        }
    }
}
