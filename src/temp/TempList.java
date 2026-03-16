package temp;

public class TempList
{
	private Temp head;
    private TempList tail;
	
	public TempList(Temp t, TempList next)
	{
		this.head = t;
        this.tail = next;
	}
	
}