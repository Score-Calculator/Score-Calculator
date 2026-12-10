package com.classe;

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

    public void addMetion (String mention) {
        this.listeMentions.add (mention);
    }
}
