package service;

// Calcul des moyennes et des validations.
// Règle provisoire, à confirmer avec le groupe : validé si la moyenne est >= 10.
public class CalculNotes
{
    public static final double SEUIL = 10.0;

    // Moyenne pondérée : (note1 x crédit1 + note2 x crédit2 + ...) / total des crédits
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

    // Sert pour une UE ou pour un semestre
    public static boolean estValide(double moyenne)
    {
        return moyenne >= SEUIL;
    }

    // L'année est validée si les deux semestres le sont
    public static boolean anneeValidee(double semestre1, double semestre2)
    {
        return estValide(semestre1) && estValide(semestre2);
    }

    // Petit test avec des notes d'exemple
    public static void main(String[] args)
    {
        double[] notes = { 12, 8, 15 };
        int[] credits = { 4, 3, 2 };

        double resultat = moyenne(notes, credits);

        System.out.printf("Moyenne : %.2f%n", resultat);
        System.out.println(estValide(resultat) ? "Validé" : "Non validé");
    }
}
