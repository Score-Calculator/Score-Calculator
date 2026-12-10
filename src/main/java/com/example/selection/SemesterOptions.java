package com.example.selection;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Règles de sélection des semestres selon le niveau d'études.
 *
 * Pipeline:
 * servlet reçoit le niveau choisi
 * -> demande à cette instance les semestres autorisés
 * -> transmet la liste à la JSP.
 *
 * La base stocke le semestre comme un nombre : S1 correspond à 1, S2 à 2, etc.
 */
public final class SemesterOptions {

    /*
     * Chaque objet SemesterOptions possède sa table de correspondance privée : la JSP et le servlet ne la modifient pas directement.
     */
    private final Map<String, List<String>> semestersByLevel;

    public SemesterOptions() {
        Map<String, List<String>> options = new LinkedHashMap<>();

        // L1: les deux premiers semestres.
        options.put("L1", List.of("S1", "S2"));

        // L2: les troisième et quatrième semestres.
        options.put("L2", List.of("S3", "S4"));

        // L3: les cinquième et sixième semestres.
        options.put("L3", List.of("S5", "S6"));

        // M1: les septième et huitième semestres.
        options.put("M1", List.of("S7", "S8"));

        // M2: les neuvième et dixième semestres.
        options.put("M2", List.of("S9", "S10"));

        this.semestersByLevel = options;
    }

    /**
     * Envoie les semestres du niveau donné.
     * Niveau absent ou inconnu = liste vide.
     */
    public List<String> forLevel(String level) {
        if (level == null || level.isBlank()) {
            return new ArrayList<>();
        }

        String normalizedLevel = level.trim().toUpperCase(Locale.ROOT);
        List<String> options = this.semestersByLevel.get(normalizedLevel);

        if (options == null) {
            return new ArrayList<>();
        }

        // Renvoie de copie pour que l'appelant ne change pas la règle interne.
        return new ArrayList<>(options);
    }

    /**
     * Exemple : S3 azo jeren'ny L2, fa tsy azo jeren'ny L1.
     */
    public Boolean isAllowedForLevel(String level, String semester) {
        return forLevel(level).contains(semester);
    }

    /**
     * Convertit le code affiché à l'écran en valeur dans SQL.
     * Exemple : S3 devient 3.
     */
    public Integer toDatabaseNumber(String semester) {
        if (semester == null || !semester.matches("S(10|[1-9])")) {
            throw new IllegalArgumentException(
                    "Le semestre doit être compris entre S1 et S10."
            );
        }

        return Integer.valueOf(semester.substring(1));
    }
}
