package classe;

import java.util.ArrayList;

public class Prof extends Personne
{
	private ArrayList<String> listeMentions;
	
	public Prof()
	{
        super ();
		this.listeMentions = new ArrayList<>();
	}

    public Prof (int id, String name, String password, String mail) {
        super (id, name, password, mail);
        this.listeMentions = new Arraylist<>();
    }
	
	public void setListeMentions(ArrayList<String> liste)
	{
		this.listeMentions = liste;
	}
	
	public ArrayList<String> getListeMentions()
	{
		return this.listeMentions;
	}

    public String addMetion (String mention) {
        this.listeMentions.add (mention);
    }
}
