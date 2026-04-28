package ast;

public class AstExpBinop extends AstExp {

    public enum Op {
        PLUS("+"),
        MINUS("-"),
        TIMES("*"),
        DIVIDE("/"),
        LT("<"),
        GT(">"),
        EQ("=");

        public final String symbol;
        Op(String symbol) { this.symbol = symbol; }
    }

    public final Op op;
    public final AstExp left;
    public final AstExp right;

    public AstExpBinop(AstExp left,
                       AstExp right,
                       Op op,
                       int line,
                       int column) {
        super(line, column);

        //System.out.print("====================== exp -> exp BINOP exp\n");

        this.left  = left;
        this.right = right;
        this.op    = op;
    }

    @Override
    public void printMe() {
        //System.out.print("AST NODE BINOP EXP\n");

        if (left  != null) left.printMe();
        if (right != null) right.printMe();

        AstGraphviz.getInstance().logNode(
                serialNumber,
                String.format("BINOP(%s)", op.symbol));

        if (left  != null) AstGraphviz.getInstance().logEdge(serialNumber, left.serialNumber);
        if (right != null) AstGraphviz.getInstance().logEdge(serialNumber, right.serialNumber);
    }
}
