package ast;

public class AstCallExp extends AstExp {
    public final AstVar obj;        // may be null
    public final String funcName;
    public final AstExpList args;   // may be null

    public AstCallExp(AstVar obj, String funcName, AstExpList args,
                      int line, int column) {
        super(line, column);

        if (obj != null && args != null) {
            //System.out.format("====================== callExp -> var DOT ID LPAREN args RPAREN\n");
        } else if (obj == null && args != null) {
            //System.out.format("====================== callExp -> ID LPAREN args RPAREN\n");
        } else if (obj != null) {
            //System.out.format("====================== callExp -> var DOT ID LPAREN RPAREN\n");
        } else {
            //System.out.format("====================== callExp -> ID LPAREN RPAREN\n");
        }

        this.obj = obj;
        this.funcName = funcName;
        this.args = args;
    }

    @Override
    public void printMe() {
        //System.out.format("AST NODE CALL EXP\n");

        if (obj != null)  obj.printMe();
        if (args != null) args.printMe();

        AstGraphviz.getInstance().logNode(
                serialNumber,
                String.format("CALL EXP\n%s()", funcName));

        if (obj != null) {
            AstGraphviz.getInstance().logEdge(serialNumber, obj.serialNumber);
        }
        if (args != null) {
            AstGraphviz.getInstance().logEdge(serialNumber, args.serialNumber);
        }
    }
}
