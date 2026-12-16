package com.calculator.model;

public class Person {
	private String id;
	private String name;
	private String email;
	private String mention;
	private String niveau;

	public Person(String id, String name, String email, String mention, String niveau)
	{
		this.id = id;
		this.name = name;
		this.email = email;
		this.mention = mention;
		this.niveau = niveau;
	}

	public String getId()
	{
		return id;
	}

	public String getName()
	{
		return name;
	}

	public String getEmail()
	{
		return email;
	}

	public String getMention()
	{
		return mention;
	}

	public String getNiveau()
	{
		return niveau;
	}

	// Jonathan
	public void setId(String id)
	{
		this.id = id;
	}

	public void setName(String name)
	{
		this.name = name;
	}

	public void setEmail(String email)
	{
		this.email = email;
	}

	public void setMention(String mention)
	{
		this.mention = mention;
	}

	public void setNiveau(String niveau)
	{
		this.niveau = niveau;
	}
}
