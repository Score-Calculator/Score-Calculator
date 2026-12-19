package com.scorecalculator.model.academic;
import java.time.LocalDate;

public class AcademicYear
{
    private final Long id; 
    private final String libelleAnnee;
    private final LocalDate commencement;
    private final LocalDate finAnnee;

    // Cration d'instance read-only
    public AcademicYear(Long id, String libelleAnnee, LocalDate commencement, LocalDate finAnnee)
    {
        this.id = id;
        this.libelleAnnee = libelleAnnee;
        this.commencement = commencement;
        this.finAnnee = finAnnee;
    }

    public Long getId()
    {
        return id;
    }

    // Libellé à afficher sur le relevé.
    public String getlibelleAnnee()
    {
        return libelleAnnee;
    }

    public LocalDate getcommencement()
    {
        return commencement;
    }

    public LocalDate getfinAnnee()
    {
        return finAnnee;
    }
}
