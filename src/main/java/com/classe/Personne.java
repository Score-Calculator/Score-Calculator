package com.classe;

public class Personne
{
	private String name, password, mail;
	private int id;
	
	public Personne()
	{
		
	}
	
	public Personne(int id, String name, String password, String mail)
	{
		this.createStudent(id, name, password, mail);
	}
	
	public void createStudent(int id, String name, String password,  String mail)
	{
		this.id = id;
		this.name = name;
		this.password = password;
		this.setMail(mail);
	}
	
	public void setId(int id)
	{
		this.id = id;
	}
	
	public void setName(String name)
	{
		this.name = name;
	}
	
	public void setPassword(String password)
	{
		this.password = password;
	}
	
	public void setMail(String mail)
	{
		this.mail = mail;
	}
	
	public int getId()
	{
		return this.id;
	}
	
	public String getName()
	{
		return this.name;
	}
	
	public String getPassword()
	{
		return this.password;
	}
	
	public String getMail()
	{
		return this.mail;
	}
}
