package com.scorecalculator.model.academic;

// Une inscription relie un étudiant à un parcours et à un niveau pour l'année entiere
public class Enrollment
{
    private final Long id; 
    private final Long studentId; 
    private final Integer parcoursId; 
    private final Long niveauId; 
    private final Long anneeeAcademiqueId; 
    private final String statut; 

    // Création d'une instance read-only de la table enrollment
    public Enrollment(Long id, Long studentId, Integer parcoursId, Long niveauId, Long anneeeAcademiqueId, String statut) 
    {
        this.id = id;
        this.studentId = studentId;
        this.parcoursId = parcoursId;
        this.niveauId = niveauId;
        this.anneeeAcademiqueId = anneeeAcademiqueId;
        this.statut = statut;
    }

    public Long getId()
    {
        return id;
    }

    // Identification de l’étudiant
    public Long getStudentId()
    {
        return studentId;
    }

    public Integer getParcoursId()
    {
        return parcoursId;
    }

    // Pour la liste du professeur, ce niveau doit correspondre au niveau du semestre
    public Long getniveauId()
    {
        return niveauId;
    }

    // L’année et le parcours doivent aussi correspondre aux infos de l’UE.
    public Long getanneeeAcademiqueId()
    {
        return anneeeAcademiqueId;
    }

    // Statut de l’inscription pédagogique
    public String getstatut()
    {
        return statut;
    }
}
