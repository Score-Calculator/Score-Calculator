package com.servlet;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import com.classe.Student;


@WebServlet("/login_db")
public class login_db extends HttpServlet 
{
	private static final long serialVersionUID = 1L;

    public login_db() 
    {
        super();
    }

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException 
	{
		response.getWriter().append("Served at: ").append(request.getContextPath());
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException 
	{
		String url="jdbc:postgresql://localhost:5432/Main";
		String name="mialy";
		String password="popolila";
		
		try 
		{
	        Class.forName("org.postgresql.Driver");
	    } 
		catch (ClassNotFoundException e) 
		{
	        e.printStackTrace();
	    }
		try {
			Connection con=DriverManager.getConnection(url, name, password);
			String password_user=request.getParameter("password");
			String name_user=request.getParameter("name");
			
			
	    	String sql="SELECT * FROM student";
	    	PreparedStatement ps=con.prepareStatement(sql);
	    	ResultSet rs= ps.executeQuery();	    	
	    	
	    	List<String[]> etudiant= new ArrayList<>();
	    	
	    	while(rs.next())
	    	{
	    		String nom = rs.getString("name");
	    		String pass = rs.getString("password"); 
			    int id = rs.getInt("id");
			    
			    if(nom.equals(name_user) && pass.equals(password_user))
			    {
			    	Student s= new Student();
			    	s.setName(nom);
			    	s.setPassword(pass);
			    	s.setMail(rs.getString("mail"));
			    	s.setId(id);
			    	
			    	request.setAttribute("student", s);
			    	response.sendRedirect("etudiant");
			    }
			    
			    etudiant.add( new String[] {String.valueOf(id),nom, pass,rs.getString("mail")});
	    	}
	    	ps.close();
	    	rs.close();
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
	}

}
