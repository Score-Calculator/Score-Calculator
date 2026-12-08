package classe;

import java.util.ArrayList;

public class Prof extends Personne
{
	private ArrayList<String> listeMentions;
	
	public Prof()
	{
		this.listeMentions = new ArrayList<>();
	}
	
	public void setListeMentions(ArrayList<String> liste)
	{
		this.listeMentions = liste;
	}
	
	public ArrayList<String> getListeMentions()
	{
		return this.listeMentions;
	}
}