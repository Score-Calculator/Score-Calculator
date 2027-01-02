package com.calculator.model;

public class Login 
{
	private String id;
	private String name;
	private String password;
	private Integer type; // 0 si prof 1 si etudiant 

    public Login(String id, String name, String password, Integer type)
    {
        this.id=id;
        this.name=name;
        this.password=password;
        this.type=type;
    }
    public Login()
    {
    	
    }
    
    public String getId()
    {
    	return id;
    }
    public String getName()
    {
    	return name;
    }
    public String getPassword() 
    {
    	return password;
    }
    public Integer getType() 
    {
    	return type;
    }
    
    public void setId(String id)
    {
    	this.id=id;
    }
    public void setName(String name)
    {
    	this.name=name;
    }
    public void setPassword(String password) 
    {
    	this.password=password;
    }
    public void setType(int type) 
    {
    	this.type=type;
    }
}
