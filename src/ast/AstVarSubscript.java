package ast;

public class AstVarSubscript extends AstVar {

    public final AstVar var;
    public final AstExp subscript;

    public AstVarSubscript(AstVar var,
                           AstExp subscript,
                           int line, 
                           int column
                        ) {
        super(line, column);

        //System.out.print("====================== var -> var [ exp ]\n");

        this.var = var;
        this.subscript = subscript;
    }

    @Override
    public void printMe() {
        //System.out.print("AST NODE SUBSCRIPT VAR\n");

        if (var != null) var.printMe();
        if (subscript != null) subscript.printMe();

        AstGraphviz.getInstance().logNode(
                serialNumber,
                "SUBSCRIPT\nVAR\n...[...]");

        if (var != null) {
            AstGraphviz.getInstance().logEdge(serialNumber, var.serialNumber);
        }
        if (subscript != null) {
            AstGraphviz.getInstance().logEdge(serialNumber, subscript.serialNumber);
        }
    }
}
