package ast;

public class AstVarSimple extends AstVar {

    public final String name;

    public AstVarSimple(String name, int line, int column) {
        super(line, column);

        //System.out.format("====================== var -> ID( %s )\n", name);

        this.name = name;
    }

    @Override
    public void printMe() {
        //System.out.format("AST NODE SIMPLE VAR( %s )\n", name);

        AstGraphviz.getInstance().logNode(
                serialNumber,
                String.format("SIMPLE\nVAR\n(%s)", name));
    }
}
