package ast;

public class AstCFieldList extends AstNode {
    public final AstDec head;
    public final AstCFieldList tail;

    public AstCFieldList(AstDec head, AstCFieldList tail, int line, int column) {
        super(line, column);

        if (tail == null) {
            //System.out.format("====================== cFieldList -> cField\n");
        } else {
            //System.out.format("====================== cFieldList -> cField cFieldList\n");
        }

        this.head = head;
        this.tail = tail;
    }

    @Override
    public void printMe() {
        //System.out.format("AST NODE C FIELD LIST\n");

        AstGraphviz.getInstance().logNode(
                serialNumber,
                "C FIELD LIST");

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
