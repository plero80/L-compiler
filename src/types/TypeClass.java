package types;
import symboltable.*;

public class TypeClass extends Type
{
	public String name;
	// class extends \implies father == null
	public TypeClass father;

	//linked list of all fields & methods
	public TypeList dataMembers;

	//offset generator
	public SymbolClass offset_generator;
	
	public TypeClass(TypeClass father, String name, TypeList dataMembers)
	{
		this.name = name;
		this.father = father;
		this.dataMembers = dataMembers;
		this.offset_generator = new SymbolClass();
	}

	@Override
		public boolean isClass(){ return true;}

}
