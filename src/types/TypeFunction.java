package types;
import symboltable.*;

public class TypeFunction extends Type
{

	public Type returnType;
	
	public TypeList params;

	public SymbolFunc offset_generator;
	
	public TypeFunction(Type returnType, String name, TypeList params)
	{
		this.name = name;
		this.returnType = returnType;
		this.params = params;
		this.offset_generator = new SymbolFunc();
	}
	@Override
	public boolean isFunction(){ return true;}
}
