package classe;

// Anjaran Jonathan
public class StudentNote {
	private final Student etudiant;
	private final Double note;
	
	public StudentNote (Student etudiant, Double note)
	{
		this.etudiant = etudiant;
		this.note = note;
	}

	public Student getEtudiant()
	{
		return etudiant;
	}
	
	public Double getNote()
	{
		return note;
	}
}