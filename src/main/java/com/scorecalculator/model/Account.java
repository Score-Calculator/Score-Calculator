import java.sql.Connection;
import dao.DB;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import classe.Student;

public class Account 
{
	public String name;
	public String password;
	public int type;	//0 si prof 1 si etudiant
	
	public Account(String name, String password)
	{
		this.name=name;
		this.password=password;
	}
	
	public boolean verification(HttpSession session)
	{
		boolean yes;
		
		DB data= new DB();
	    List<Account> etudiants= data.table_login(name, password,"students");
	    
	    for(etudiant : etudiants)
	    {
	    	if()
	    }	
	   
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
		return(yes);
	}
}
