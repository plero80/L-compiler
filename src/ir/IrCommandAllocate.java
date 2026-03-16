/***********/
/* PACKAGE */
/***********/
package ir;

/*******************/
/* GENERAL IMPORTS */
/*******************/

/*******************/
/* PROJECT IMPORTS */
/*******************/

public class IrCommandAllocate extends IrCommand
{
	public String varName;
	public String valName;
	
	public IrCommandAllocate(String varName)
	{
		this.varName = varName;
		this.valName = null;
	}

	public IrCommandAllocate(String varName,String valName)
	{
		this.varName = varName;
		this.valName = valName;
	}
}
