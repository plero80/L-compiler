package ast;

public abstract class AstNode
{
    public int serialNumber;
    public final int line;
    public final int column;

    protected AstNode(int line, int column){
        this.line = line;
        this.column = column;
        this.serialNumber = AstNodeSerialNumber.getFresh();
    }

    public void printMe()
    {
        //System.out.print("AST NODE UNKNOWN\n");
    }
}
