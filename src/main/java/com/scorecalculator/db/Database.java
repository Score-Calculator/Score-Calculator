package com.scorecalculator.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database {

  private static volatile String url;
  private static volatile String user;
  private static volatile String password;

  private Database() {
  }

  // Called once at startup by DatabaseInitListener
  public static void init(String url, String user, String password) {
    if (url == null || user == null || password == null) {
      throw new IllegalStateException(
          "Missing dbURL / dbUser / dbPassword context-param in web.xml");
    }
    try {
      Class.forName("com.mysql.cj.jdbc.Driver");
    } catch (ClassNotFoundException e) {
      throw new IllegalStateException("MySQL driver not found", e);
    }
    Database.url = url;
    Database.user = user;
    Database.password = password;
  }

  public static Connection getConnection() throws SQLException {
    if (url == null) {
      throw new IllegalStateException("Database.init() has not been called");
    }
    return DriverManager.getConnection(url, user, password);
  }
}
