package ast;

public class AstDecList extends AstNode {

    public final AstDec head;
    public final AstDecList tail;

    public AstDecList(AstDec head, AstDecList tail, int line, int column) {
        super(line, column);

        if (tail != null) {
            //System.out.format("====================== decList -> dec decList\n");
        } else {
            //System.out.format("====================== decList -> dec\n");
        }

        this.head = head;
        this.tail = tail;
    }

    @Override
    public void printMe() {
        //System.out.format("AST NODE DEC LIST\n");

        AstGraphviz.getInstance().logNode(
                serialNumber,
                "DEC LIST");

        if (head != null) {
            head.printMe();
            AstGraphviz.getInstance().logEdge(serialNumber, head.serialNumber);
        }
        if (tail != null) {
            tail.printMe();
            AstGraphviz.getInstance().logEdge(serialNumber, tail.serialNumber);
        }
    }
}
