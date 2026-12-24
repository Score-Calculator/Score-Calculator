package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection 
{

    private static final String URL = "jdbc:mysql://localhost:3306/Main";
    private static final String USER = "tsiky";
    private static final String PASSWORD = "0608";

    public static Connection getConnection() throws SQLException 
    {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}