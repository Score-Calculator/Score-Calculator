package com.calculator.model;

import java.util.List;
import java.util.ArrayList;

public class Enseignement {
    private String professorId;
    private String mention;
    private List<String> niveaux;
    private List<String> subjects;

    public Enseignement(String professorId){
        this.professorId = professorId;
    }

    public Enseignement(String professorId, String mention, List<String> niveaux, List<String> subjects){
        this.professorId = professorId;
        this.mention = mention;
        this.niveaux = niveaux;
        this.subjects = subjects;
    }

    public Enseignement(String professorId, String mention, String niveau, String subject){
        this.professorId = professorId;
        this.mention = mention;
        this.niveaux = new ArrayList<>(List.of(niveau));
        this.subjects = new ArrayList<>(List.of(subject));
    }

    public String getProfessorId(){
        return professorId;
    }

    public String getMention(){
        return mention;
    }

    public List<String> getNiveau(){
        return niveaux;
    }

    public List<String> getSubject(){
        return subjects;
    }

    public void setProfessorId(String professorId){
        this.professorId = professorId;
    }

    public void setMention(String mention){
        this.mention = mention;
    }

    public void setNiveau(List<String> niveaux){
        this.niveaux = niveaux;
    }

    public void setSubject(List<String> subjects){
        this.subjects = subjects;
    }

    public void addToNiveaux(String niveau){ this.niveaux.add(niveau); }

    public void addToSubject(String subject){ this.subjects.add(subject); }

    @Override
    public String toString(){
        StringBuilder sb = new StringBuilder("Prof_id: ").append(professorId);
        sb.append("\n").append("Mention: ").append(mention);
        sb.append("\n").append("Niveau: ").append(niveaux.toString());
        sb.append("\n").append("Subject: ").append(subjects.toString());
        return sb.toString().strip();
    }
}
