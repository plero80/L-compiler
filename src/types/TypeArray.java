package types;

public class TypeArray extends Type {
    public final Type elementType;

    // name == typedef name (e.g., "IntArray"), OR null for "anonymous new T[e]" arrays
    public TypeArray(Type elementType, String name) {
        this.elementType = elementType;
        this.name = name;
    }

    public static TypeArray anonymous(Type elementType) {
        return new TypeArray(elementType, null);
    }

    @Override
    public boolean isArray() { return true; }
}
