package com.calculator.model;

public class Student extends Person {
    private Notes notes;
    
    public Student(String id, String name,String email, String mention, String niveau)
    {
        super(id, name,email, mention, niveau);
    }

    public Notes getNotes()
    {
        return this.notes;
    }

    public void setNotes(Notes notes)
    {
        this.notes = notes;
    }
}
