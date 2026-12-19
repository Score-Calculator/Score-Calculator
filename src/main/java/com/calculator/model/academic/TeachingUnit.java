package com.scorecalculator.model.academic;

// Subject.getTeachingUnitId() relie chaque matière à son UE
public class TeachingUnit
{
    private final Long id; 
    private final Integer parcoursId; 
    private final Long semestreId; 
    private final Long anneeAcademiqueId; 
    private final String code; 
    private final String nomMatiere; 
    private final Integer credits; 

    // Création d'une instance read-only de la table teaching_unit.
    public TeachingUnit(Long id, Integer parcoursId, Long semestreId, Long anneeAcademiqueId, String code, String nomMatiere, Integer credits) 
    {
        this.id = id;
        this.parcoursId = parcoursId;
        this.semestreId = semestreId;
        this.anneeAcademiqueId = anneeAcademiqueId;
        this.code = code;
        this.nomMatiere = nomMatiere;
        this.credits = credits;
    }

    public Long getId()
    {
        return id;
    }

    // Comparaison au parcours de l’inscription (pour créer la liste du professeur)
    public Integer getParcoursId()
    {
        return parcoursId;
    }

    // Le semestre indique le niveau de l’UE grace à Semester.getLevelId().
    public Long getsemestreId()
    {
        return semestreId;
    }

    public Long getanneeAcademiqueId()
    {
        return anneeAcademiqueId;
    }

    public String getCode()
    {
        return code;
    }

    public String getnomMatiere()
    {
        return nomMatiere;
    }

    public Integer getCredits()
    {
        return credits;
    }
}
