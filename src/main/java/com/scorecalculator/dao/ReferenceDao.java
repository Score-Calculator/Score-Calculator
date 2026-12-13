package com.scorecalculator.dao;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import db.Database;

public class ReferenceDao implements ReferenceDaoInterface {
  public List<String> findMentions() throws SQLException {
    return findValues("SELECT `mention` FROM `mention` ORDER BY `mention`");
  }

  public List<String> findNiveaux() throws SQLException {
    return findValues("SELECT `niveau` FROM `niveau` ORDER BY `niveau`");
  }

  public List<String> findMatieres() throws SQLException {
    return findValues("SELECT `matiere` FROM `matiere` ORDER BY `matiere`");
  }

  private List<String> findValues(String sql) throws SQLException {
    List<String> values = new ArrayList<>();

    try (Connection c = Database.getConnection();
        Statement s = c.createStatement();
        ResultSet rs = s.executeQuery(sql)) {
      while (rs.next()) {
        values.add(rs.getString(1));
      }
    }

    return values;
  }
}
