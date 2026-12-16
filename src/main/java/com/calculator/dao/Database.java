package com.calculator.dao;

import java.sql.*;

public class Database {
    private static final String url = "jdbc:mysql://localhost:3306/Main";
    private static final String username = "scoreapp";
    private static final String password = "changeMe";

    static {
        try {
            Class.forName("com.mysql.jdbc.Driver");
        } catch (ClassNotFoundException e){
            throw new ExceptionInInitializerError(e);
        }
    }

    public Database(){}

    public static Connection getConnection()
        throws SQLException {
        return DriverManager.getConnection(url,username,password);
    }
}
