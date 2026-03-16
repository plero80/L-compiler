package ast;

public abstract class AstStmt extends AstNode {

    protected AstStmt(int line, int column) {
        super(line, column);
    }
}
