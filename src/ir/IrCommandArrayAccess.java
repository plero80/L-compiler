package ir;

import temp.*;

public class IrCommandArrayAccess extends IrCommand {
    
    public Temp dst;
    public Temp ptr;
    public Temp acc;

    public IrCommandArrayAccess(Temp dst, Temp ptr, Temp acc){
        this.dst = dst;
        this.ptr = ptr;
        this.acc = acc;
    }
}
