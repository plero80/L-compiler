package ir;

import temp.*;

public class IrCommandStoreField extends IrCommand{
    
    public Temp lhs;
    public Temp rhs;
    public int offset;

    public IrCommandStoreField(Temp lhs, Temp rhs, int offset){
        this.lhs = lhs;
        this.rhs = rhs;
        this.offset = offset;
    }
}
