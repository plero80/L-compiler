package ast;

public class AstExpNull extends AstExp {

    public AstExpNull(int line, int column) {
        super(line, column);

        //System.out.format("====================== exp -> NIL\n");
    }

    @Override
    public void printMe() {
        //System.out.format("AST NODE NIL\n");

        AstGraphviz.getInstance().logNode(
                serialNumber,
                "NIL");
    }
}
