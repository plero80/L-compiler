package ast;

public class AstExpString extends AstExp {

    public final String string;

    public AstExpString(String string, int line, int column) {
        super(line, column);

        //System.out.format("====================== exp -> STRING( %s )\n", string);

        this.string = string;
    }

    @Override
    public void printMe() {
        //System.out.format("AST NODE STRING( %s )\n", string);

        AstGraphviz.getInstance().logNode(
                serialNumber,
                String.format("STRING(%s)", string));
    }
}
