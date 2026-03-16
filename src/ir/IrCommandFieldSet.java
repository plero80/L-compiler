package ir;


import temp.*;

// No use.
public class IrCommandFieldSet extends IrCommand
{

    public Temp obj;
	public String fieldName;
    public Temp val;
	
	public IrCommandFieldSet(Temp obj,String fieldName,Temp val)
	{
        this.obj = obj;
		this.fieldName = fieldName;
        this.val = val;
	}
}
