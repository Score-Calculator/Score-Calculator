package com.classe;

public class Student extends Personne
{
	private String mention;
	private String niveau;
	
	public Student()
	{
		super();
	}

    public Student (int id, String name, String password, String mail, String mention, String niveau) {
        super (id, name, password, mail);
        this.mention = mention;
        this.niveau = niveau;
    }
	
	public void setNiveau(String niveau)
	{
		this.niveau = niveau;
	}
	
	public void setMention(String mention)
	{
		this.mention = mention;
	}
	
	public String getNiveau()
	{
		return this.niveau;
	}
	
	public String getMention()
	{
		return this.mention;
	}
}
