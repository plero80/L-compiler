package ast;

public class AstType extends AstNode {

    public enum Kind {
        INT,
        STRING,
        VOID,
        ID 
    }

    public final Kind kind;
    public final String name;     // only used when kind == ID
    public final String typename;

    public AstType(Kind kind, String name, int line, int column) {
        super(line, column);

        this.kind = kind;
        this.name = name;
        String tn = "unknown";

        if (kind != null) {
            switch (kind) {
                case INT:
                    //System.out.format("====================== type -> TYPE_INT\n");
                    tn = "int";
                    break;

                case STRING:
                    //System.out.format("====================== type -> TYPE_STRING\n");
                    tn = "string";
                    break;

                case VOID:
                    //System.out.format("====================== type -> TYPE_VOID\n");
                    tn = "void";
                    break;

                case ID:
                    //System.out.format("====================== type -> ID( %s )\n", name);
                    tn = name; // more useful than "name"
                    break;

                default:
                    // keep tn="unknown"
                    break;
            }
        }

        this.typename = tn;
    }

    @Override
    public void printMe() {
        if (kind == null) {
            //System.out.format("AST NODE TYPE UNKNOWN\n");
            AstGraphviz.getInstance().logNode(serialNumber, "TYPE\nUNKNOWN\n");
            return;
        }

        switch (kind) {
            case INT:
                //System.out.format("AST NODE TYPE_INT\n");
                AstGraphviz.getInstance().logNode(serialNumber, "TYPE\nINT\n");
                break;

            case STRING:
                //System.out.format("AST NODE TYPE_STRING\n");
                AstGraphviz.getInstance().logNode(serialNumber, "TYPE\nSTRING\n");
                break;

            case VOID:
                //System.out.format("AST NODE TYPE_VOID\n");
                AstGraphviz.getInstance().logNode(serialNumber, "TYPE\nVOID\n");
                break;

            case ID:
                //System.out.format("AST NODE TYPE ID( %s )\n", name);
                AstGraphviz.getInstance().logNode(
                        serialNumber,
                        String.format("TYPE\nID\n(%s)", name));
                break;

            default:
                //System.out.format("AST NODE TYPE UNKNOWN\n");
                AstGraphviz.getInstance().logNode(serialNumber, "TYPE\nUNKNOWN\n");
                break;
        }
    }
}
