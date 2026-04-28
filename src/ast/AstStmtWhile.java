package ast;

public class AstStmtWhile extends AstStmt {

    public AstExp cond;
    public AstStmtList body;

    public AstStmtWhile(AstExp cond,
                        AstStmtList body,
                        int line, int column) {
        super(line, column);

        //System.out.format("====================== stmtWhile -> WHILE LPAREN exp RPAREN LBRACE stmtList RBRACE\n");

        this.cond = cond;
        this.body = body;
    }

    @Override
    public void printMe() {
        //System.out.format("AST NODE STMT WHILE\n");

        AstGraphviz.getInstance().logNode(
            serialNumber,
            "STMT\nWHILE"
        );

        if (cond != null) {
            cond.printMe();
            AstGraphviz.getInstance().logEdge(serialNumber, cond.serialNumber);
        }
        if (body != null) {
            body.printMe();
            AstGraphviz.getInstance().logEdge(serialNumber, body.serialNumber);
        }
    }
}
