package ast;

public class AstStmtIf extends AstStmt {

    public AstExp cond;
    public AstStmtList body;
    public AstStmtList body_optinal; // may be null

    public AstStmtIf(AstExp cond,
                     AstStmtList body,
                     AstStmtList body_optinal,
                     int line, int column) {
        super(line, column);

        if (body_optinal != null) {
            //System.out.format("====================== stmtIf -> IF LPAREN exp RPAREN LBRACE stmtList RBRACE ELSE LBRACE stmtList RBRACE\n");
        } else {
            //System.out.format("====================== stmtIf -> IF LPAREN exp RPAREN LBRACE stmtList RBRACE\n");
        }

        this.cond = cond;
        this.body = body;
        this.body_optinal = body_optinal;
    }

    @Override
    public void printMe() {
        //System.out.format("AST NODE STMT IF\n");

        AstGraphviz.getInstance().logNode(
            serialNumber,
            "STMT\nIF"
        );

        if (cond != null) {
            cond.printMe();
            AstGraphviz.getInstance().logEdge(serialNumber, cond.serialNumber);
        }
        if (body != null) {
            body.printMe();
            AstGraphviz.getInstance().logEdge(serialNumber, body.serialNumber);
        }
        if (body_optinal != null) {
            body_optinal.printMe();
            AstGraphviz.getInstance().logEdge(serialNumber, body_optinal.serialNumber);
        }
    }
}
