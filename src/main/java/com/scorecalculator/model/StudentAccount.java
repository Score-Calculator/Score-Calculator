package classe;

// Anjaran Jonathan
public class StudentAccount extends Student
{
	private String password;
	
	public StudentAccount(int id, String name, String mail, String niveau, String mention, String password)
	{
		super.createStudent(id, name, mail, niveau, mention);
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
	
	public Student getStudent()
	{
		Student stud = new Student(super.getId(), super.getNom(), super.getMail(), super.getNiveau(), super.getMention());
		return stud;
	}
}