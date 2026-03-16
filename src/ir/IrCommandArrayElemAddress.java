package ir;

import temp.*;

public class IrCommandArrayElemAddress extends IrCommand{
    
    public Temp t1;
    public Temp t2;
    public Temp t3;

    public IrCommandArrayElemAddress(Temp t1,Temp t2, Temp t3){
        this.t1 = t1;
        this.t2 = t2;
        this.t3 = t3;
    }
}
