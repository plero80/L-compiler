
package ir;
import temp.*;
import types.*;

public class IrCommandNewArray extends IrCommand
{
	public Temp dst;
    public Temp t;
	
	public IrCommandNewArray(Temp dst, Temp t)
	{
		this.dst      = dst;
        this.t = t;
	}
}
