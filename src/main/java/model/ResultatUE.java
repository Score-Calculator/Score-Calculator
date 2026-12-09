package model;

import service.CalculNotes;

// Résultat d'une UE : son nom, ses crédits et la moyenne obtenue
public class ResultatUE
{
    private String nom;
    private int credits;
    private double moyenne;

    public ResultatUE(String nom, int credits, double moyenne)
    {
        this.nom = nom;
        this.credits = credits;
        this.moyenne = moyenne;
    }

    public String getNom()
    {
        return nom;
    }

    public int getCredits()
    {
        return credits;
    }

    public double getMoyenne()
    {
        return moyenne;
    }

    // L'UE est validée si sa moyenne atteint le seuil (10)
    public boolean estValidee()
    {
        return CalculNotes.estValide(moyenne);
    }

    // Les crédits ne sont acquis que si l'UE est validée
    public int getCreditsAcquis()
    {
        if (estValidee())
        {
            return credits;
        }
        return 0;
    }
}