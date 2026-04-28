package ast;

public class AstStmtReturn extends AstStmt {

    public AstExp exp; // may be null

    public AstStmtReturn(AstExp exp,
                         int line, int column) {
        super(line, column);

        if (exp != null) {
            //System.out.format("====================== stmt -> RETURN exp SEMICOLON\n");
        } else {
            //System.out.format("====================== stmt -> RETURN SEMICOLON\n");
        }

        this.exp = exp;
    }

    @Override
    public void printMe() {
        //System.out.format("AST NODE STMT RETURN\n");

        if (exp != null) exp.printMe();

        AstGraphviz.getInstance().logNode(
            serialNumber,
            "STMT\nRETURN"
        );

        if (exp != null) {
            AstGraphviz.getInstance().logEdge(serialNumber, exp.serialNumber);
        }
    }
}
