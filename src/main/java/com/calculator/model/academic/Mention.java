package com.calculator.model.academic;

public class Mention
{
	private  String mention ;
	private Integer id;
	private Integer formation_id;
	private String code;
	private String name;
	
	public Mention(String mention,Integer id,Integer formation_id,String code,String name)
	{
		this.mention=mention;
		this.id=id;
		this.formation_id=formation_id;
		this.code=code;
		this.name=name;
		
	}
	
	public String getMention()
	{
		return mention;
	}
	public Integer getId()
	{
		return id;
	}
	public Integer getFormationId()
	{
		return formation_id;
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
