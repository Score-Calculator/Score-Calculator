package com.calculator.model;

import java.util.List;
import java.util.ArrayList;

public class Enseignement {
    private String professorId;
    private String mention;
    private String niveau;
    private List<String> subjects;

    public Enseignement(String professorId){
        this.professorId = professorId;
    }

    public Enseignement(String professorId, String mention, String niveau, List<String> subjects){
        this.professorId = professorId;
        this.mention = mention;
        this.niveau = niveau;
        this.subjects = subjects;
    }

    public Enseignement(String professorId, String mention, String niveau, String subject){
        this.professorId = professorId;
        this.mention = mention;
        this.niveau = niveau;
        this.subjects = new ArrayList<>(List.of(subject));
    }

    public String getProfessorId(){
        return professorId;
    }

    public String getMention(){
        return mention;
    }

    public String getNiveau(){
        return niveau;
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

    public void setNiveau(String niveaux){
        this.niveau = niveaux;
    }

    public void setSubject(List<String> subjects){
        this.subjects = subjects;
    }

    public void addToSubjects(String subject){ this.subjects.add(subject); }

    @Override
    public String toString(){
        StringBuilder sb = new StringBuilder("Prof_id: ").append(professorId);
        sb.append("\n").append("Mention: ").append(mention);
        sb.append("\n").append("Niveau: ").append(niveau);
        sb.append("\n").append("Subject: ").append(subjects.toString());
        sb.append("\n\n");
        return sb.toString();
    }
}
