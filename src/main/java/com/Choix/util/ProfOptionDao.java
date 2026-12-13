package com.Choix.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

import classe.Student;


public class ProfOptionDao
{

    private Connection connection; //Connexion au BDD (adapter selon la classe qui s'occupe de la connexion au BDD )
    public ProfOptionDao(Connection connection)
    { 
        this.connection=connection;

    }

    public List<Student> list_etudiant(String mention,String niveau,String semestre,String matiere) //récupère la liste des étudiants après le choix du professeur 
    {
        List<Student> etudiants =new ArrayList<>();
        String sql="SELECT DISTINCT s.* FROM student s INNER JOIN note n ON s.id = n.studentid WHERE s.mention = ? AND s.niveau = ? AND n.semestre = ? AND n.matiere = ?;";
	    PreparedStatement ps=connection.prepareStatement(sql);
        ps.setString(1, mention);
        ps.setString(2, niveau);
        ps.setString(3, semestre);
        ps.setString(4, matiere);

          
        try (ResultSet rs = ps.executeQuery()) 
        {
            while(rs.next())
            {
                Student student= new Student();
                student.setId(rs.getInt("id"));
                student.setName(rs.getString("name"));
                student.setMail(rs.getString("mail"));
                student.setMention(rs.getString("mention"));
                student.setNiveau(rs.getString("niveau"));
                etudiants.add(student);
            }
        }
         catch (SQLException e) 
        {
            e.printStackTrace();
        }

    return etudiants;      	  
    }

    public List<String> list_mentions()
    {
        List<String> mentions= new ArrayList<>();
        String sql="SELECT nom FROM mention";


    try (PreparedStatement ps = connection.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) 
    {

        while (rs.next()) 
        {
            mentions.add(rs.getString("nom"));
        }
    }
    return mentions;

    }

    public List<String> list_niveaux()
    {
        List<String> niveaux= new ArrayList<>();
        String sql="SELECT nom FROM niveau ";


    try (PreparedStatement ps = connection.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) 
    {

        while (rs.next()) 
        {
            niveaux.add(rs.getString("nom"));
        }
    }
    return niveaux ;

    }

    public List<String> list_matieres()
    {
        List<String> matieres= new ArrayList<>();
        String sql="SELECT nom FROM matiere ";


    try (PreparedStatement ps = connection.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) 
    {

        while (rs.next()) 
        {
            matieres.add(rs.getString("nom"));
        }
    }
    return matieres;

    }

    public List<String> list_semestres()
    {
        List<String> semestres= new ArrayList<>();
        String sql="SELECT DISTINCT semestre FROM note";


    try (PreparedStatement ps = connection.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) 
    {

        while (rs.next()) 
        {
            semestres.add(rs.getString("nom"));
        }
    }
    return semestres ;

    }
}