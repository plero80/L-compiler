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
import temp.*;

public class IrCommandLoadSR extends IrCommand
{
	public String sreg;
	public String varName;
	
	public IrCommandLoadSR(String sreg, String varName)
	{
		this.sreg      = sreg;
		this.varName = varName;
	}
}
