package ast;

public class AstExpList extends AstNode {
    public final AstExp head;
    public final AstExpList tail;

    public AstExpList(AstExp head, AstExpList tail, int line, int column) {
        super(line, column);

        if (tail != null) {
            //System.out.format("====================== expList -> exp COMMA expList\n");
        } else {
            //System.out.format("====================== expList -> exp\n");
        }

        this.head = head;
        this.tail = tail;
    }

    @Override
    public void printMe() {
        //System.out.format("AST NODE EXP LIST\n");

        AstGraphviz.getInstance().logNode(
                serialNumber,
                "EXP LIST");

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
