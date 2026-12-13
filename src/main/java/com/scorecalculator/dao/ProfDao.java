package com.scorecalculator.dao;

import java.sql.*;
import java.util.ArrayList;

import classe.Student;
import db.Database;

public class ProfDao implements ProfDaoInterface
{
	// Anjaran Fiaro
	 public String login(String id, String password) throws SQLException {
		    String sql = "SELECT name FROM prof WHERE id = ? AND password = ?";

		    try (Connection c = Database.getConnection();
		        PreparedStatement ps = c.prepareStatement(sql)) {
		      ps.setString(1, id);
		      ps.setString(2, password);
		      try (ResultSet rs = ps.executeQuery()) {
		        return rs.next() ? rs.getString("name") : null;
		      }
		    }
		  }

	// Anjaran Jonathan
	private ArrayList<Student> students;
	protected String url="jdbc:mysql://localhost:3306/Main?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
	protected String name="jonathan";
	protected String password="foufoune doree";
	
	public ProfDao() throws SQLException
	{
		this.students = new ArrayList<>();
		
		String sql = "SELECT s.name, s.mail, s.niveau, s.mention, n.value FROM note n JOIN student s ON s.id = n.student_id";
		int id;
		String niveau, semestre, mail, matiere, mention;
		
		try
		{
			Class.forName("com.mysql.cj.jdbc.Driver");
		}
		catch (ClassNotFoundException e)
		{
			throw new ExceptionInInitializerError("Driver JDBC MySQL introuvable (com.mysql.cj.jdbc.Driver). " + "Verifie que mysql-connector-j est bien dans WEB-INF/lib.");
		}
		
		try (Connection con =  DriverManager.getConnection(url, name, password);
				PreparedStatement ps = con.prepareStatement(sql))
		{	
			try (ResultSet rs = ps.executeQuery())
			{
				while (rs.next())
				{
					Student stud = new Student();
					id = rs.getInt("id");
					name = rs.getString("name");
					niveau = rs.getString("niveau");
					mail = rs.getString("mail");
					mention = rs.getString("mention");
					
					stud.createStudent(id, name, mail, niveau, mention);
					
					students.add(stud);
				}
			}
		}
	}
	
	public ArrayList<Student> loadStudents()
	{
		return this.students;
	}
}
