package ir;
import temp.*;

// Only assign to the register $v0 (no jr include)
public class IrCommandReturn extends IrCommand
{
	public final Temp t; // Can be null

	public IrCommandReturn(Temp t)
	{
		this.t = t;
	}
}
