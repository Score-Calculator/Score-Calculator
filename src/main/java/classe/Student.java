package classe;

//Anjaran Jonathan
public class Student
{
	private int id;
	private String nom, mail, mention, niveau;
	
	public Student() {}
	
	public Student(int id, String name, String mail, String niveau, String mention)
	{
		this.createStudent(id, name, mail, niveau, mention);
	}
	
	public void createStudent(int id, String name, String mail, String niveau, String mention)
	{
		this.id = id;
		this.nom = name;
		this.setNiveau(niveau);
		this.setMention(mention);
		this.mail = mail;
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
	
	public String getNom()
	{
		return this.nom;
	}

	public int getId()
	{
		return this.id;
	}
	
	public String getMail()
	{
		return this.mail;
	}
}