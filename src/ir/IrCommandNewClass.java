
package ir;
import temp.*;
import types.*;

public class IrCommandNewClass extends IrCommand
{
	public Temp dst;
	public TypeClass className;
	public int size;

	public IrCommandNewClass(Temp dst, TypeClass className,int size)
	{
		this.dst      = dst;
		this.className = className;
		this.size = size;
	}
}
