package com.calculator.model;

public class Student {
    private String id;
    private String name;
    private String email;
    private String mention;
    private String niveau;

    public Student(String id, String name,String email, String mention, String niveau) {
        this.id=id;
        this.name=name;
        this.email=email;
        this.mention=mention;
        this.niveau=niveau;
    }

    public String getId(){return id;}
    public String getName(){return name;}
    public String getEmail(){return email;}
    public String getMention(){return mention;}
    public String getNiveau(){return niveau;}
}
