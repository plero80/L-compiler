package ast;

public class AstArrayTypedef extends AstDec {
    public final AstType arrayType;
    public final String id;

    public AstArrayTypedef(String id, AstType arrayType, int line, int column) {
        super(line, column);

        //System.out.format("====================== typedef -> ARRAY ID %s type\n", id);

        this.id = id;
        this.arrayType = arrayType;
    }

    @Override
    public void printMe() {
        //System.out.format("AST NODE ARRAY TYPEDEF\n");

        AstGraphviz.getInstance().logNode(
                serialNumber,
                String.format("ARRAY TYPEDEF\n%s", id));

        if (arrayType != null) {
            arrayType.printMe();
            AstGraphviz.getInstance().logEdge(serialNumber, arrayType.serialNumber);
        }
    }
}
