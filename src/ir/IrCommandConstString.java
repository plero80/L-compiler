package ir;
import temp.*;

public class IrCommandConstString extends IrCommand{
    
    public Temp t;
    public String str;
    public String str_const;

    public IrCommandConstString(Temp t, String str,String str_const){
        this.t = t;
        this.str = str;
        this.str_const = str_const;
    }

}
