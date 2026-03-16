package symboltable;

import types.Type;


public class SymbolTableEntry
{
    int index;
    public String name;
    public Type type;

    /*********************************************/
    /* prevtop and next symbol table entries ... */
    /*********************************************/
    public SymbolTableEntry prevtop;
    public SymbolTableEntry next;

    /****************************************************/
    /* The prevtopIndex is just for debug purposes ... */
    /****************************************************/
    public int prevtopIndex;

    // size for array (optional, default = -1)
    public int size;

    // scope depth when this entry was inserted (0 = global)
    public int indx;

    // the kind and offset of a variable
    public int offset = 0;
    public VarKind kind = VarKind.GLOBAL;

    public SymbolTableEntry(
            String name,
            Type type,
            int index,
            SymbolTableEntry next,
            SymbolTableEntry prevtop,
            int prevtopIndex
    )
    {
        this.index = index;
        this.name = name;
        this.type = type;
        this.next = next;
        this.prevtop = prevtop;
        this.prevtopIndex = prevtopIndex;

        this.size = -1;
        this.indx = -1;
    }

    // scope-aware constructor (this is what SymbolTable.enter() is using)
    public SymbolTableEntry(
            String name,
            Type type,
            int index,
            SymbolTableEntry next,
            SymbolTableEntry prevtop,
            int prevtopIndex,
            int scopeIndx
    )
    {
        this(name, type, index, next, prevtop, prevtopIndex);
        this.indx = scopeIndx;
    }

    // if you ever need array-size too, use this one (8 params)
    public SymbolTableEntry(
            String name,
            Type type,
            int index,
            SymbolTableEntry next,
            SymbolTableEntry prevtop,
            int prevtopIndex,
            int scopeIndx,
            int size
    )
    {
        this(name, type, index, next, prevtop, prevtopIndex, scopeIndx);
        this.size = size;
    }

    // entry for VarDec 
    public SymbolTableEntry(
            String name,
            Type type,
            int index,
            SymbolTableEntry next,
            SymbolTableEntry prevtop,
            int prevtopIndex,
            int scopeIndx,
            VarKind kind,
            int offset
    )
    {
        this(name, type, index, next, prevtop, prevtopIndex, scopeIndx);
        this.kind = kind;
        this.offset = offset;
    }
}
