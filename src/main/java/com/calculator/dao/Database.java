package com.calculator.dao;

import java.sql.*;

public class Database {
    private String url = "jdbc:mysql://localhost:3306/Main";
    private String username = "scoreapp";
    private String password = "changeMe";

    static {
        try {
            Class.forName("com.mysql.jdbc.Driver");
        } catch (ClassNotFoundException e){
            throw new ExceptionInInitializerError(e);
        }
    }

    public Connection getConnection()
        throws SQLException {
        return DriverManager.getConnection(url,username,password);
    }
}
