package com.scorecalculator.dao;

import java.sql.*;
import com.scorecalculator.db.Database;

public class ProfDao {
  public String login(String id, String password) throws SQLException {
    String sql = "SELECT name FROM prof WHERE id = ? AND password = ?";

    try (Connection c = Database.getConnection();
        PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, id);
      ps.setString(2, password);
      try (ResultSet rs = ps.executeQuery()) {
        return rs.next() ? rs.getString("name") : null;
      }
    }
  }
}
