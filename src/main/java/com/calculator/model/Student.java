package com.calculator.model;

public class Student {
    private String id;
    private String name;
    private String email;
    private String mention;
    private String niveau;
    private String password;

    public Student(String id, String name, String email, String mention, String niveau) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.mention = mention;
        this.niveau = niveau;
    }

    public Student(String id, String name, String email, String mention, String niveau, String password) {
        this(id,name,email,mention,niveau);
        this.password = password;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getMention() {
        return mention;
    }

    public String getNiveau() {
        return niveau;
    }

    public String getPassword() {
        return password;
    }
}