import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import db.Database;

public interface ReferenceDaoInterface
{
	public List<String> findMentions() throws SQLException;

	public List<String> findNiveaux() throws SQLException;

	  public List<String> findMatieres() throws SQLException;

	  private List<String> findValues(String sql) throws SQLException
	  {
		  
	  }
}