package ast;

public class AstNewExp extends AstExp {

    /*  NEW type              -> exp == null
     *  NEW type LBRACK exp   -> exp != null
     */
    public final AstType type;
    public final AstExp exp; // array size expression (may be null)

    public AstNewExp(AstType type, AstExp exp, int line, int column) {
        super(line, column);

        if (exp == null) {
            //System.out.format("====================== newExp -> NEW type\n");
        } else {
            //System.out.format("====================== newExp -> NEW type LBRACK exp RBRACK\n");
        }

        this.type = type;
        this.exp  = exp;
    }

    @Override
    public void printMe() {
        if (exp == null) {
            //System.out.format("AST NODE NEW TYPE\n");
        } else {
            //System.out.format("AST NODE NEW TYPE LBRACK exp RBRACK\n");
        }

        if (type != null) type.printMe();
        if (exp  != null) exp.printMe();

        AstGraphviz.getInstance().logNode(
                serialNumber,
                (exp == null)
                        ? "NEW TYPE"
                        : "NEW TYPE LBRACK exp RBRACK");

        if (type != null) {
            AstGraphviz.getInstance().logEdge(serialNumber, type.serialNumber);
        }
        if (exp != null) {
            AstGraphviz.getInstance().logEdge(serialNumber, exp.serialNumber);
        }
    }
}
