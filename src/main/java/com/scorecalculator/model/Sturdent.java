package com.scorecalculator.model;

/** Étudiant selon le schéma SQL; le niveau est un code texte L1, L2, etc. */
/** Modèle étudiant commun; niveau reste un texte comme L1 ou M2, comme dans SQL. */
public final class Student extends Personne {
    private static final long serialVersionUID = 1L;

    private final String mention;
    private final String niveau;

    public Student(int id, String name, String mail, String mention, String niveau) {
        super(id, name, mail);
        this.mention = mention;
        this.niveau = niveau;
    }

    public String getMention() { return mention; }
    public String getNiveau() { return niveau; }
}
