
package com.calculator.model.academic;

public class Parcours
{
	private Integer id;
	private Integer  mention_id;
	private String code;
	private String name;
	
	public Parcours(Integer id, Integer mention_id,String code, String name)
	{
		this.id=id;
		this.mention_id=mention_id;
		this.code=code;
		this.name=name;
	}
	
	public Integer getId()
	{
		return id;
	}
	public Integer getMentionId()
	{
		return mention_id;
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