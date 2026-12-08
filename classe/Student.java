package classe;

public class Student extends Personne
{
	private String mention;
	private int niveau;
	
	public Student()
	{
		super();
	}
	
	public void setNiveau(int niveau)
	{
		this.niveau = niveau;
	}
	
	public void setMention(String mention)
	{
		this.mention = mention;
	}
	
	public int getNiveau()
	{
		return this.niveau;
	}
	
	public String getMention()
	{
		return this.mention;
	}
}