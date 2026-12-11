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
import classe.Prof;
import jakarta.servlet.http.HttpSession;


@WebServlet("/login_db")
public class Session extends HttpServlet  // crée la session après login 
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
			boolean trouve= false;  	
	    	
	    	List<String[]> etudiant= new ArrayList<>();
	    	
	    	while(rs.next())
	    	{
	    		String nom = rs.getString("name");
	    		String pass = rs.getString("password"); 
			    int id = rs.getInt("id");
			    
			    if (nom.equals(name_user) && pass.equals(password_user))
			    {
			    	Student s= new Student();
			    	s.name=nom;
			    	s.password=pass;
			    	s.mail=rs.getString("mail");
			    	s.id=rs.getInt("id");
			    	
					HttpSession session = request.getSession();
					session.setAttribute("student", s);
					response.sendRedirect(request.getContextPath() + "/etudiant");
					trouve=true;
					return;
			    }
			    
			    etudiant.add( new String[] {String.valueOf(id),nom, password,rs.getString("mail")});
	    	}

			if(trouve==false)
			{
                String sql="SELECT * FROM prof";
				PreparedStatement ps=con.prepareStatement(sql);
				ResultSet rs= ps.executeQuery();

				while(rs.next())
				{
					String nom=rs.getString("name");
					String pass=rs.getString("password");
					int id=rs.getInt("id");

					if(nom.equals(name_user) && pass.equals(password_user))
					{
						Prof p= new Prof(id,nom,pass,rs.getString("mail"));
						HttpSession session = request.getSession();
                    	session.setAttribute("prof", p); //crée la session du prof 
						response.sendRedirect(request.getContextPath() + "/Choix");
						return;
					}
				}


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


@