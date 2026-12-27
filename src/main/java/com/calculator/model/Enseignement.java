package com.calculator.model;

import java.util.ArrayList;
import java.util.List;

public class Enseignement {
    private String professorId;
    private List<String> mentions;
    private List<String> niveaux;
    private List<String> subjects;

    public Enseignement() {
        mentions = new ArrayList<>();
        niveaux = new ArrayList<>();
        subjects = new ArrayList<>();
    }

    public Enseignement(String professorId){
        this.professorId = professorId;
        mentions = new ArrayList<>();
        niveaux = new ArrayList<>();
        subjects = new ArrayList<>();
    }

    public Enseignement(String professorId, List<String> mentions, List<String> niveaux, List<String> subjects){
        this.professorId = professorId;
        this.mentions = mentions;
        this.niveaux = niveaux;
        this.subjects = subjects;
    }

    public String getProfessorId(){
        return professorId;
    }

    public List<String> getMentions(){
        return mentions;
    }

    public List<String> getNiveaux(){
        return niveaux;
    }

    public List<String> getSubjects(){
        return subjects;
    }

    public void setProfessorId(String professorId){
        this.professorId = professorId;
    }

    public void setMentions(List<String> mentions){
        this.mentions = mentions;
    }

    public void setNiveaux(List<String> niveaux){
        this.niveaux = niveaux;
    }

    public void setSubjects(List<String> subjects){
        this.subjects = subjects;
    }

    public void addToMentions(String mention){
        mentions.add(mention);
    }

    public void addToNiveaux(String niveau){
        niveaux.add(niveau);
    }

    public void addToSubjects(String subject){
        subjects.add(subject);
    }

    @Override
    public String toString(){
        StringBuilder sb = new StringBuilder("Prof_id: ").append(professorId);
        sb.append("\n").append("Mentions: ");
        for(String s: mentions){
            sb.append(s).append(", ");
        }
        sb.append("\n").append("Niveaux: ");
        for(String s: niveaux){
            sb.append(s).append(", ");
        }
        sb.append("\n").append("Subjects: ");
        for(String s: subjects){
            sb.append(s).append(", ");
        }
        return sb.toString().strip();
    }
}
