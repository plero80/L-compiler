package ast;

public class AstStmtAssign extends AstStmt {

    public AstVar var;
    public AstExp exp;

    public AstStmtAssign(AstVar var, AstExp exp,
                         int line, int column) {
        super(line, column);

        //System.out.print("====================== stmt -> var ASSIGN exp SEMICOLON\n");

        this.var = var;
        this.exp = exp;
    }

    @Override
    public void printMe() {
        //System.out.print("AST NODE ASSIGN STMT\n");

        if (var != null) var.printMe();
        if (exp != null) exp.printMe();

        AstGraphviz.getInstance().logNode(
            serialNumber,
            "ASSIGN\nleft := right\n"
        );

        if (var != null)  AstGraphviz.getInstance().logEdge(serialNumber, var.serialNumber);
        if (exp != null)  AstGraphviz.getInstance().logEdge(serialNumber, exp.serialNumber);
    }
}
