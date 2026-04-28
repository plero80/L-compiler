package ast;

public class AstExpInt extends AstExp {
    public final int value;

    public AstExpInt(int value, int line, int column) {
        super(line, column);

        //System.out.format("====================== exp -> INT( %d )\n", value);

        this.value = value;
    }

    @Override
    public void printMe() {
        //System.out.format("AST NODE INT( %d )\n", value);

        AstGraphviz.getInstance().logNode(
                serialNumber,
                String.format("INT(%d)", value));
    }
}
