package com.example.modele;
import java.math.BigDecimal;

public class Student 
{
    private int id;
    private String name;
    private String mail;
    private String value;

    public Student(int id,String name,String mail,String value)
    {
        this.id= id;
        this.name= name;
        this.mail=mail;
        this.value=value == null ? "" : value;
    }

    public int getId()
    {
        return id;
    }
    public String getName()
    {
        return name;
    }
    public String getMail()
    {
        return mail;
    }
    public String getvalue()
    {
        return value;
    }
    public void setValue(String value)
    {
        this.value = value == null ? "" : value;
    }
    public boolean hasValue()
    { 
        return value.trim().isEmpty();
    }
    public boolean isValide()
    {
        try{
            return hasValue() && new BigDecimal(value.trim().replace(',','.')).compareTo(BigDecimal.TEN) >= 0;
        } catch (NumberFormatException e)
        {
            return false;
        }
    }
}