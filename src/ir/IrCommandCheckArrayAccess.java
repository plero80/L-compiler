package ir;
import temp.*;


// No use can delete
public class IrCommandCheckArrayAccess extends IrCommand{
    public Temp t;
    public int index;

    public IrCommandCheckArrayAccess(Temp t,int index){
        this.t = t;
        this.index = index;
    }
}
