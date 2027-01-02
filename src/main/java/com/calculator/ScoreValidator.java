package com.calculator.validation;

import java.util.regex.Pattern;

/**
 * Règles de forme d'une note saisie : entre 0 et 20, au plus 2 décimales,
 * la virgule ou le point est accepté comme séparateur.
 * Un texte vide n'est pas une note : l'appelant l'ignore avant de valider.
 */
public class ScoreValidator {
    private final Pattern format = Pattern.compile("[0-9]{1,2}([.,][0-9]{1,2})?");
    private final Double max = 20.0;

    /** Vrai si le texte est une note valide (entre 0 et 20, 2 décimales au plus). */
    public Boolean isValid(String text) {
        if (text == null) {
            return false;
        }
        String trimmed = text.trim();
        if (!format.matcher(trimmed).matches()) {
            return false;
        }
        return parse(trimmed).compareTo(max) <= 0;
    }

    /** Convertit un texte déjà reconnu comme valide en Double (la virgule devient un point). */
    public Double parse(String text) {
        return Double.valueOf(text.trim().replace(',', '.'));
    }
}