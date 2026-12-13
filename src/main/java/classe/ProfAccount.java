package classe;

// Anjaran Jonathan
public class ProfAccount extends Prof
{
	private String password;
	
	public ProfAccount(int id, String nom, String mail, String password)
	{
		super.createProf(id, nom, mail);
		this.setPassword(password);
	}
	
	public void setPassword(String password)
	{
		this.password = password;
	}
	
	public String getPassword()
	{
		return this.password;
	}
}