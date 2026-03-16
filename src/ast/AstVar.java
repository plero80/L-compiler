package ast;

import symboltable.SymbolTableEntry;
import types.Type;

public abstract class AstVar extends AstNode {

    public Type type;
    public SymbolTableEntry symbol;

    protected AstVar(int line, int column) {
        super(line, column);
    }
}
