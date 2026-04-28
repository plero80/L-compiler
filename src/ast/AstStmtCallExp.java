package ast;

public class AstStmtCallExp extends AstStmt {

    public AstCallExp callExp;

    public AstStmtCallExp(AstCallExp callExp,
                          int line, 
                          int column
                        ) {
        super(line, column);

        //System.out.format("====================== stmt -> callExp SEMICOLON\n");

        this.callExp = callExp;
    }

    @Override
    public void printMe() {
        //System.out.format("AST NODE STMT CALL EXP SEMICOLON\n");

        if (callExp != null) callExp.printMe();

        AstGraphviz.getInstance().logNode(
            serialNumber,
            "STMT\nCALL EXP SEMICOLON"
        );

        if (callExp != null) {
            AstGraphviz.getInstance().logEdge(serialNumber, callExp.serialNumber);
        }
    }
}
