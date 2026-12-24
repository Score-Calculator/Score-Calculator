package model;
import exception.NoteInvalideException;

public class Note 
{
    private int studentId;
    private String matiere;
    private int semester;
    private double valeur;

    public Note(int studentId, String matiere, int semester, double valeur) throws NoteInvalideException 
    {
        if (matiere == null || matiere.trim().isEmpty()) 
        {
            throw new NoteInvalideException("La matière ne peut pas être vide.");
        }
        if (semester < 1 || semester > 10) 
        {
            throw new NoteInvalideException("Le semestre doit être compris entre 1 et 10 (reçu : " + semester + ").");
        }
        if (Double.isNaN(valeur) || valeur < 0 || valeur > 20) 
        {
            throw new NoteInvalideException("La note doit être comprise entre 0 et 20 (reçu : " + valeur + ").");
        }

        this.studentId = studentId;
        this.matiere = matiere;
        this.semester = semester;
        this.valeur = valeur;
    }

    public int getStudentId() { return studentId; }
    public String getMatiere() { return matiere; }
    public int getSemester() { return semester; }
    public double getValue() { return valeur; }
}