package ir;

import temp.*;

public class IrCommandVirtualCall extends IrCommand{
    

    public Temp obj;
    public String funcName;
    public String clsName;
    
    public IrCommandVirtualCall(Temp obj, String funcName,String clsName){
        this.obj = obj;
        this.funcName = funcName;
        this.clsName = clsName;
    }
}
