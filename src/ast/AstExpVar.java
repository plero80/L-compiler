package ast;

public class AstExpVar extends AstExp {
    public final AstVar var;

    public AstExpVar(AstVar var, int line, int column) {
        super(line, column);

        if(line != -1 && column != -1)
        System.out.print("====================== exp -> var\n");

        this.var = var;
    }

    @Override
    public void printMe() {
        System.out.print("AST NODE EXP VAR\n");

        if (var != null) var.printMe();

        AstGraphviz.getInstance().logNode(
                serialNumber,
                "EXP\nVAR");

        if (var != null) {
            AstGraphviz.getInstance().logEdge(serialNumber, var.serialNumber);
        }
    }
}
