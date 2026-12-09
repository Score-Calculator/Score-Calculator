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

        for (double note : notes)
        {
            if (note < 0 || note > 20)
            {
                throw new IllegalArgumentException("Note invalide : " + note + " (entre 0 et 20)");
            }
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

        public static String mention(double moyenne)
    {
        if (moyenne >= 16)
        {
            return "Très bien";
        }
        if (moyenne >= 14)
        {
            return "Bien";
        }
        if (moyenne >= 12)
        {
            return "Assez bien";
        }
        if (moyenne >= 10)
        {
            return "Passable";
        }
        return "Ajourné";
    }
}