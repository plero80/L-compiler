package ast;

public class AstVarField extends AstVar {

    public final AstVar var;
    public final String fieldName;

    public AstVarField(AstVar var, String fieldName,
                       int line, int column) {
        super(line, column);

        //System.out.format("====================== var -> var DOT ID( %s )\n", fieldName);

        this.var = var;
        this.fieldName = fieldName;
    }

    @Override
    public void printMe() {
        //System.out.print("AST NODE FIELD VAR\n");

        if (var != null) var.printMe();
        //System.out.format("FIELD NAME( %s )\n", fieldName);

        AstGraphviz.getInstance().logNode(
                serialNumber,
                String.format("FIELD\nVAR\n...->%s", fieldName));

        if (var != null) {
            AstGraphviz.getInstance().logEdge(serialNumber, var.serialNumber);
        }
    }
}
