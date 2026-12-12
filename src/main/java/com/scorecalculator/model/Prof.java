package com.scorecalculator.model;

/** Professeur authentifié, stocké dans la session sans son hash de mot de passe. */
/** Profil minimal dont le Choix a besoin pour vérifier les affectations. */
public final class Prof extends Personne {
    private static final long serialVersionUID = 1L;

    public Prof(int id, String name, String mail) {
        super(id, name, mail);
    }
}
