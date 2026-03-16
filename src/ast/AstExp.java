package ast;
import types.*;

public abstract class AstExp extends AstNode {
    public Type type = null;

    protected AstExp(int line, int column) {
        super(line, column);
    }
}
