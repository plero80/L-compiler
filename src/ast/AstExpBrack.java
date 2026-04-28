package ast;

public class AstExpBrack extends AstExp {

    public final AstExp exp;

    public AstExpBrack(AstExp exp, int line, int column) {
        super(line, column);

        //System.out.format("====================== exp -> LPAREN exp RPAREN\n");

        this.exp = exp;
    }

    @Override
    public void printMe() {
        //System.out.format("AST NODE BRACK EXP\n");

        if (exp != null) exp.printMe();

        AstGraphviz.getInstance().logNode(
                serialNumber,
                "BRACK EXP");

        if (exp != null) {
            AstGraphviz.getInstance().logEdge(serialNumber, exp.serialNumber);
        }
    }
}
