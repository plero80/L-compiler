package ast;

public class AstStmtVarDec extends AstStmt {

    public AstVarDec varDec;

    public AstStmtVarDec(AstVarDec varDec,
                         int line, int column) {
        super(line, column);

        //System.out.format("====================== stmt -> varDec\n");

        this.varDec = varDec;
    }

    @Override
    public void printMe() {
        //System.out.format("AST NODE STMT VAR DEC\n");

        if (varDec != null) varDec.printMe();

        AstGraphviz.getInstance().logNode(
            serialNumber,
            "STMT\nVAR DEC"
        );

        if (varDec != null) {
            AstGraphviz.getInstance().logEdge(serialNumber, varDec.serialNumber);
        }
    }
}
