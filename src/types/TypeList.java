package types;

import java.util.Iterator;
import java.util.NoSuchElementException;

public class TypeList implements Iterable<Type>
{
	public Type head;
	public TypeList tail;
	public TypeList(Type head, TypeList tail)
	{
		this.head = head;
		this.tail = tail;
	}





	//implementing iterator for convinience 
	@Override
	public Iterator<Type> iterator()
	{
		return new TypeListIterator(this);
	}

	private static final class TypeListIterator implements Iterator<Type>
	{
		private TypeList current;

		private TypeListIterator(TypeList start)
		{
			this.current = start;
		}

		@Override
		public boolean hasNext()
		{
			return current != null;
		}

		@Override
		public Type next()
		{
			if (current == null)
			{
				throw new NoSuchElementException("TypeList iterator has no more elements");
			}

			Type value = current.head;
			current = current.tail;
			return value;
		}

		@Override
		public void remove()
		{
			throw new UnsupportedOperationException("remove() is not supported for TypeList");
		}
	}
}
