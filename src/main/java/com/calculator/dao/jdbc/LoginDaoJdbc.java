package com.calculator.dao.jdbc;
import com.calculator.dao.DaoException;
import com.calculator.dao.Database;
import com.calculator.dao.LoginDao;
import com.calculator.model.Login;
import java.sql.*;
import java.util.Optional;

public class LoginDaoJdbc implements LoginDao
{
	    private final String FIND_BY_ID_PROF="SELECT id, name, password FROM professor WHERE id=?";
	    private final String FIND_BY_ID_STUDENT="SELECT id, name, password FROM student WHERE id=?";
	    private final String FIND_BY_NAME_PROF="SELECT id, name, password FROM professor WHERE name=?";
	    private final String FIND_BY_NAME_STUDENT="SELECT id, name, password FROM student WHERE name=?";
	
	    @Override
	    public Optional<Login> findById(String id) 
	    {
	        try (Connection c = Database.getConnection();PreparedStatement ps = c.prepareStatement(FIND_BY_ID_PROF);)
	        {
	            ps.setString(1,id);
	            try (ResultSet rs=ps.executeQuery())
	            {
	            	if(rs.next())
	            	{
	            		return(Optional.of(map(rs,0)));
	            	}
	            }
	        } 
	        catch (SQLException e)
	        {
	            throw new DaoException("findById failed: ", e);
	        }
	        try (Connection c = Database.getConnection();PreparedStatement ps = c.prepareStatement(FIND_BY_ID_STUDENT);)
	        {
	            ps.setString(1,id);
	            try (ResultSet rs=ps.executeQuery())
	            {
	            	if(rs.next())
	            	{
	            		return(Optional.of(map(rs,1)));
	            	}
	            }
	        } 
	        catch (SQLException e)
	        {
	            throw new DaoException("findById failed: ", e);
	        }
	        return(Optional.empty());
	    }
	    
	    @Override
	    public Optional<Login> findByName(String name) 
	    {
	        try (Connection c = Database.getConnection();PreparedStatement ps = c.prepareStatement(FIND_BY_NAME_PROF);)
	        {
	            ps.setString(1,name);
	            try (ResultSet rs=ps.executeQuery())
	            {
	            	if(rs.next())
	            	{
	            	return(Optional.of(map(rs,0)));
	            	}
	            }
	        } 
	        catch (SQLException e)
	        {
	            throw new DaoException("findById failed: ", e);
	        }
	        try (Connection c = Database.getConnection();PreparedStatement ps = c.prepareStatement(FIND_BY_NAME_STUDENT);)
	        {
	            ps.setString(1,name);
	            try (ResultSet rs=ps.executeQuery())
	            {
	            	if(rs.next())
	            	{
	            		return(Optional.of(map(rs,1)));
	            	}
	            }
	        } 
	        catch (SQLException e)
	        {
	            throw new DaoException("findById failed: ", e);
	        }
	        return (Optional.empty());
	    }
	    private Login map(ResultSet rs, Integer type_donnee) throws SQLException 
	    {
	        String id = rs.getString("id");
	        String name = rs.getString("name");
	        String password = rs.getString("password");
	        Integer type=type_donnee;
	
	        return new Login(id, name, password,type);
	    }
}
