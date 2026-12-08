package service;

// Calcul des moyennes et des validations.
public class CalculNotes
{
    public static final double SEUIL = 10.0;

    public static double moyenne(double[] notes, int[] credits)
    {
        if (notes.length != credits.length)
        {
            throw new IllegalArgumentException("Il faut un crédit pour chaque note");
        }

        double somme = 0;
        int totalCredits = 0;

        for (int i = 0; i < notes.length; i++)
        {
            somme += notes[i] * credits[i];
            totalCredits += credits[i];
        }

        if (totalCredits == 0)
        {
            return 0;
        }
        return somme / totalCredits;
    }

    public static boolean estValide(double moyenne)
    {
        return moyenne >= SEUIL;
    }

    public static boolean anneeValidee(double semestre1, double semestre2)
    {
        return estValide(semestre1) && estValide(semestre2);
    }

}
