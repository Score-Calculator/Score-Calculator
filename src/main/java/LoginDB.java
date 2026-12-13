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
import classe.Student;

@WebServlet("/login_db")
public class LoginDB extends HttpServlet 
{
	private static final long serialVersionUID = 1L;

    public LoginDB() 
    {
        super();
    }

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException 
	{
		response.getWriter().append("Served at: ").append(request.getContextPath());
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException 
	{
		String url="jdbc:mysql://localhost:3306/Main?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
		String name="jonathan";
		String password="foufoune doree";
		
		try 
		{
	        Class.forName("com.mysql.cj.jdbc.Driver");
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
	    		int id = rs.getInt("id");
	    		String nom = rs.getString("name");
	    		String pass = rs.getString("password");
	    		String mail = rs.getString("mail");
			    
			    if(nom.equals(name_user) && pass.equals(password_user))
			    {
			    	Student s = new Student();
			    	s.createPersonne(id, nom, pass, mail);
			    	
			    	request.setAttribute("student", s);
			    	response.sendRedirect("etudiant");
			    }
			    
			    etudiant.add(new String[] {String.valueOf(id),nom, password,mail});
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
