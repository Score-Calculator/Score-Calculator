package com.calculator.model;

public class Enseignement {
    private String professorId;
    private String mention;
    private String niveau;
    private String subject;

    public Enseignement(String professorId){
        this.professorId = professorId;
    }

    public Enseignement(String professorId, String mention, String niveau, String subject){
        this.professorId = professorId;
        this.mention = mention;
        this.niveau = niveau;
        this.subject = subject;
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

    public String getSubject(){
        return subject;
    }

    public void setProfessorId(String professorId){
        this.professorId = professorId;
    }

    public void setMention(String mention){
        this.mention = mention;
    }

    public void setNiveau(String niveau){
        this.niveau = niveau;
    }

    public void setSubject(String subject){
        this.subject = subject;
    }

    @Override
    public String toString(){
        StringBuilder sb = new StringBuilder("Prof_id: ").append(professorId);
        sb.append("\n").append("Mention: ").append(mention);
        sb.append("\n").append("Niveau: ").append(niveau);
        sb.append("\n").append("Subject: ").append(subject);
        return sb.toString().strip();
    }
}
