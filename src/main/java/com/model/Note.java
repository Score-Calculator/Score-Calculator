package com.model;

public class Note 
{
    private int studentId;
    private String matiere;
    private int semester;
    private double valeur;

    public Note(int studentId, String matiere, int semester, double valeur) 
    {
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