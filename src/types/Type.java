package types;

public abstract class Type
{
	public String name;
	// The number scope 
	public int init;

	//type helpers
	public boolean isClass(){ return false;}

	public boolean isArray(){ return false;}

	public boolean isFunction(){ return false;}

}
