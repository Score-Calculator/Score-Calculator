package com.calculator.model;

public class Professor 
{
	private String id;
	private String name;
	private String email;
	private String password;

    public Professor(String id, String name, String email)
    {
        this.id=id;
        this.name=name;
        this.email=email;
    }

	public Professor(String id, String name, String email, String password) 
	{
		this(id,name,email);
        this.password=password;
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
    public String getPassword() 
    {
    	return password;
    }
}
