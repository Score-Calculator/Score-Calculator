package com.scorecalculator.model;

import java.io.Serializable;

/** Données communes à un utilisateur. Le mot de passe n'est jamais stocké en session. */
public abstract class Personne implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int id;
    private final String name;
    private final String mail;

    /** Construit le profil sûr à mettre en session après l'authentification. */
    protected Personne(int id, String name, String mail) {
        this.id = id;
        this.name = name;
        this.mail = mail;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getMail() { return mail; }
}
