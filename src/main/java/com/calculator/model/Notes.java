package com.calculator.model;

public class Notes {
	private Double probabilites, programmation, reseau, adminSys;

	public Notes() {

	}

	public Notes(Double probabilites, Double programmation, Double reseau, Double adminSys)
	{
		this.probabilites = probabilites;
		this.programmation = programmation;
		this.reseau = reseau;
		this.adminSys = adminSys;
	}

	public Double getProbabilite()
	{
		return this.probabilites;
	}
	public void setProbabilite(Double probabilites)
	{
		this.probabilites = probabilites;
	}
	public Double setProgrammation()
	{
		return this.programmation;
	}
	public void setProgrammation(Double programmation)
	{
		this.programmation = programmation;
	}
	public Double getReseau()
	{
		return this.reseau;
	}
	public void setReseau(Double reseau)
	{
		this.reseau = reseau;
	}
	public Double getAdminSys()
	{
		return this.adminSys;
	}
	public void setAdminSys(Double adminSys)
	{
		this.adminSys = adminSys;
	}
}
