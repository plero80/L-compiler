/***********/
/* PACKAGE */
/***********/
package temp;

import java.util.ArrayList;

/*******************/
/* GENERAL IMPORTS */
/*******************/

/*******************/
/* PROJECT IMPORTS */
/*******************/

public class TempFactory
{
	private int counter=0;
	private ArrayList<Temp> temps = new ArrayList<>();
	
	public Temp getFreshTemp()
	{
		Temp t = new Temp(counter++);
		temps.add(t);
		return t;
	}

	public Temp getTemp(int i){
		return temps.get(i);
	}


	public int getAmount()
	{
		return counter;
	}
	
	/**************************************/
	/* USUAL SINGLETON IMPLEMENTATION ... */
	/**************************************/
	private static TempFactory instance = null;

	/*****************************/
	/* PREVENT INSTANTIATION ... */
	/*****************************/
	protected TempFactory() {}

	/******************************/
	/* GET SINGLETON INSTANCE ... */
	/******************************/
	public static TempFactory getInstance()
	{
		if (instance == null)
		{
			/*******************************/
			/* [0] The instance itself ... */
			/*******************************/
			instance = new TempFactory();
		}
		return instance;
	}
}
