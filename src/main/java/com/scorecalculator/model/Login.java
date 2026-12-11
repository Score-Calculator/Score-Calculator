
package classe;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class Login implements EtudiantInterface
{
	@Override
	public Connection getConnection() throws SQLException 
	{
		String url="jdbc:postgresql://localhost:5432/test";
		String name="mialy";
		String password="popolila";
		
		try 
		{
	        Class.forName("org.postgresql.Driver");
	    } 
		catch (ClassNotFoundException e) 
		{
	        throw new SQLException("Driver PostgreSQL introuvable", e);
	    }
		
		return(DriverManager.getConnection(url, name, password));
	}
	
	@Override
    public void ajouter(Personne p) throws SQLException 
    {
    	Connection con= getConnection();
        String sql = "INSERT INTO utilisateurs(nom, age) VALUES (?, ?)";

        PreparedStatement ps = con.prepareStatement(sql);

        ps.setString(1, p.nom);
        ps.setInt(2, p.age);
        
        ps.executeUpdate();
        ps.close();
    }
	
	@Override
    public void modifier(Personne p) throws SQLException 
    {
        String sql = "UPDATE utilisateurs SET nom = ? , age=? WHERE id = ?";
        
        Connection con= getConnection();

        PreparedStatement ps = con.prepareStatement(sql);

        ps.setString(1, p.nom);
        ps.setInt(2, p.age);
        ps.setInt(3, p.id);
        
        ps.executeUpdate();
        ps.close();
    }
	
	@Override
    public void supprimer(Personne p) throws SQLException 
    {
        String sql = "DELETE FROM utilisateurs WHERE id=?";
        
        Connection con= getConnection();

        PreparedStatement ps = con.prepareStatement(sql);
        
        ps.setInt(1,p.id);        
        ps.executeUpdate();
        
        sql = "DELETE FROM s1 WHERE id=?";
        ps = con.prepareStatement(sql);
        
        ps.setInt(1,p.id);        
        ps.executeUpdate();
        
        sql = "DELETE FROM s2 WHERE id=?";
        ps = con.prepareStatement(sql);
        
        ps.setInt(1,p.id);        
        ps.executeUpdate();        
        
        ps.close();
    }   
	
	@Override
    public List<String[]> liste()throws SQLException
    {
    	Connection con= getConnection();
    	String sql="SELECT * FROM utilisateurs";
    	PreparedStatement ps=con.prepareStatement(sql);
    	ResultSet rs= ps.executeQuery();
    	List<String[]> liste= new ArrayList<>();
    	
    	while(rs.next())
    	{
    		String nom = rs.getString("nom");
		    int age = rs.getInt("age");
		    int id = rs.getInt("id");
		    
		    liste.add( new String[] {String.valueOf(id),nom, String.valueOf(age)});
    	}
    	ps.close();
    	rs.close();
    	return liste;
    }
    @Override
    public List<String[]> notes(Personne p) throws SQLException 
    {
        Connection con = getConnection();

        String sql =
            "SELECT u.nom, m.nom AS matiere, m.coef AS coeff, " +
            "s1.note AS semestre1, s2.note AS semestre2 " +
            "FROM utilisateurs u " +
            "LEFT JOIN S1 s1 ON u.id = s1.id_el " +
            "LEFT JOIN S2 s2 ON u.id = s2.id_el " +
            "AND s2.id_mat = s1.id_mat " +
            "LEFT JOIN Matiere m ON m.id_mat = s1.id_mat " +
            "WHERE u.id = ?";

        PreparedStatement ps = con.prepareStatement(sql);

        ps.setInt(1, p.id);

        ResultSet rs = ps.executeQuery();

        List<String[]> notes = new ArrayList<>();

        while (rs.next()) 
        {
            String matiere = rs.getString("matiere");
            int coeff = rs.getInt("coeff");
            int s1 = rs.getInt("semestre1");
            int s2 = rs.getInt("semestre2");

            String[] nouveau={matiere,String.valueOf(coeff),String.valueOf(s1),String.valueOf(s2)};
            System.out.println(nouveau);
            notes.add(nouveau);            
        }

        rs.close();
        ps.close();
        con.close();

        return notes;
    }
}
