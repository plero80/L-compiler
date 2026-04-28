package ast;

public class AstStmtList extends AstNode {

    public AstStmt head;
    public AstStmtList tail;

    public AstStmtList(AstStmt head,
                        AstStmtList tail,
                        int line, 
                        int column
                    ) {
        super(line, column);

        if (tail != null) {
            //System.out.print("====================== stmts -> stmt stmts\n");
        } else {
            //System.out.print("====================== stmts -> stmt      \n");
        }

        this.head = head;
        this.tail = tail;
    }

    @Override
    public void printMe() {
        //System.out.print("AST NODE STMT LIST\n");

        if (head != null) head.printMe();
        if (tail != null) tail.printMe();

        AstGraphviz.getInstance().logNode(
            serialNumber,
            "STMT\nLIST\n"
        );

        if (head != null) AstGraphviz.getInstance().logEdge(serialNumber, head.serialNumber);
        if (tail != null) AstGraphviz.getInstance().logEdge(serialNumber, tail.serialNumber);
    }
}
