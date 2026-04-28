package ast;
import symboltable.*;

public class AstClassDec extends AstDec {
    public final String name;
    public final String ParentName;
    public final AstCFieldList fields;
    public SymbolTableEntry symbol;

    public AstClassDec(String name, String ParentName, AstCFieldList fields,
                       int line, int column) {
        super(line, column);

        if (ParentName != null) {
            //System.out.format("====================== classDec -> CLASS ID EXTENDS ID LBRACE cField cFieldList RBRACE\n");
        } else {
            //System.out.format("====================== classDec -> CLASS ID LBRACE cField cFieldList RBRACE\n");
        }

        this.name = name;
        this.ParentName = ParentName;
        this.fields = fields;
        this.symbol = null;
    }

    @Override
    public void printMe() {
        //System.out.format("AST NODE CLASS DEC(%s)\n", name);

        String label =
                (ParentName == null)
                        ? String.format("CLASS DEC\n%s", name)
                        : String.format("CLASS DEC\n%s\nEXTENDS\n%s", name, ParentName);

        AstGraphviz.getInstance().logNode(serialNumber, label);

        if (fields != null) {
            fields.printMe();
            AstGraphviz.getInstance().logEdge(serialNumber, fields.serialNumber);
        }
    }
}
