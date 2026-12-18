package com.calculator.model.academic;

public class Formation
{
	private Integer id;
	private String code;
	private String name;
	
	public Formation(Integer id, String code, String name)
	{
		this.id=id;
		this.code=code;
		this.name=name;
	}
	
	public Integer getId()
	{
		return id;
	}
	public String getCode()
	{
		return code;
	}
	public String getName()
	{
		return name;
	}
	
}