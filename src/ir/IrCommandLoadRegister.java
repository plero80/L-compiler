package ir;

import temp.*;


public class IrCommandLoadRegister extends IrCommand{
    public Temp dst;
    public Temp obj;
    public int offset;

    public IrCommandLoadRegister(Temp dst, Temp obj, int offset){
        this.dst = dst;
        this.obj = obj;
        this.offset = offset;
    }
}
