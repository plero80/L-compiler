package ast;
import symboltable.*;

public class AstTypeList extends AstNode {

    public final AstType     head;
    public final String      name; // parameter name
    public final AstTypeList tail;
    public SymbolTableEntry symbol;

    public AstTypeList(AstType head,
                       String name,
                       AstTypeList tail,
                       int line,
                       int column) {
        super(line, column);

        if (tail != null) {
            //System.out.format("====================== typelist -> type ID COMMA typelist\n");
        } else {
            //System.out.format("====================== typelist -> type ID\n");
        }

        this.head = head;
        this.name = name;
        this.tail = tail;
        this.symbol = null;
    }

    @Override
    public void printMe() {
        //System.out.format("AST NODE TYPE LIST\n");

        AstGraphviz.getInstance().logNode(
                serialNumber,
                String.format("TYPE LIST\n%s", name));

        if (head != null) {
            head.printMe();
            AstGraphviz.getInstance().logEdge(serialNumber, head.serialNumber);
        }
        if (tail != null) {
            tail.printMe();
            AstGraphviz.getInstance().logEdge(serialNumber, tail.serialNumber);
        }
    }
}
