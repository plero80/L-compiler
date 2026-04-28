package ast;
import symboltable.*;

public class AstVarDec extends AstDec {
    public final AstType type;
    public final String name;
    public final AstExp init;  // may be null; can also be AstNewExp
    public SymbolTableEntry symbol;

    public AstVarDec(AstType type, String name, AstExp init,
                     int line, int column) {
        super(line, column);

        if (init == null) {
            //System.out.format("====================== varDec -> type ID SEMICOLON\n");
        } else {
            //System.out.format("====================== varDec -> type ID ASSIGN exp SEMICOLON\n");
        }

        this.type = type;
        this.name = name;
        this.init = init;
        this.symbol = null;
    }

    @Override
    public void printMe() {
        //System.out.format("AST NODE VAR DEC\n");

        if (type != null) type.printMe();
        if (init != null) init.printMe();

        AstGraphviz.getInstance().logNode(
                serialNumber,
                String.format("VAR DEC\n%s", name));

        if (type != null) {
            AstGraphviz.getInstance().logEdge(serialNumber, type.serialNumber);
        }
        if (init != null) {
            AstGraphviz.getInstance().logEdge(serialNumber, init.serialNumber);
        }
    }
}
