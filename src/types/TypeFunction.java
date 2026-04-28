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

	public TypeFunction(Type returnType, String name, TypeList params, boolean isMethod)
	{
		this.name = name;
		this.returnType = returnType;
		this.params = params;
		this.offset_generator = new SymbolFunc(isMethod);
	}
	@Override
	public boolean isFunction(){ return true;}
}
