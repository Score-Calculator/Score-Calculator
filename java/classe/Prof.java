package classe;

//Anjaran Jonathan
import java.util.ArrayList;

public class Prof
{
	private int id;
	private String nom, mail;
	private ArrayList<String> listeMentions;
	
	public Prof()
	{
		this.init();
	}
	
	public Prof(int id, String nom, String mail)
	{
		this.createProf(id, nom, mail);
		this.init();
	}
	
	public void init()
	{
		this.listeMentions = new ArrayList<>();
	}
	
	public void createProf(int id, String nom, String mail)
	{
		this.id = id;
		this.nom = nom;
		this.mail = mail;
	}
	
	public void setListeMentions(ArrayList<String> liste)
	{
		this.listeMentions = liste;
	}
	
	public ArrayList<String> getListeMentions()
	{
		return this.listeMentions;
	}
	
	public void setId(int id)
	{
		this.id = id;
	}
	
	public int getId()
	{
		return this.id;
	}
	
	public void setNom(String nom)
	{
		this.nom = nom;
	}
	
	public String getNom()
	{
		return this.nom;
	}
	
	public void setMail(String mail)
	{
		this.mail = mail;
	}
	
	public String getMail()
	{
		return this.mail;
	}
}