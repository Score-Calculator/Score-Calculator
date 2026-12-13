package com.scorecalculator.dao;

import com.scorecalculator.db.Database;
import com.scorecalculator.model.Student;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.sql.*;
import java.util.ArrayList;

import com.scorecalculator.model.Student;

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

  public String findProfName(int profId) throws SQLException {
    String sql = "SELECT name FROM prof WHERE id = ?";
    try (Connection con = Database.getConnection();
        PreparedStatement ps = con.prepareStatement(sql)) {
      ps.setInt(1, profId);
      try (ResultSet rs = ps.executeQuery()) {
        return rs.next() ? rs.getString("name") : "";
      }
    }
  }

  public List<String> findMentions(int profId) throws SQLException {
    return listOfStrings(
        "SELECT DISTINCT mention FROM enseignement WHERE prof_id = ? ORDER BY mention",
        profId);
  }

  public List<String> findNiveaux(int profId, String mention) throws SQLException {
    return listOfStrings(
        "SELECT DISTINCT niveau FROM enseignement WHERE prof_id = ? AND mention = ? ORDER BY niveau",
        profId, mention);
  }

  public List<String> findMatieres(int profId, String mention, String niveau) throws SQLException {
    return listOfStrings(
        "SELECT DISTINCT matiere FROM enseignement WHERE prof_id = ? AND mention = ? AND niveau = ? ORDER BY matiere",
        profId, mention, niveau);
  }

  public List<Student> findStudents(String mention, String niveau, String matiere, int semestre)
      throws SQLException {
    String sql =
        "SELECT s.id, s.name, s.mail, n.`value` "
            + "FROM student s "
            + "LEFT JOIN note n ON n.student_id = s.id AND n.matiere = ? AND n.semester = ? "
            + "WHERE s.mention = ? AND s.niveau = ? "
            + "ORDER BY s.id";
    List<Student> result = new ArrayList<>();
    try (Connection con = Database.getConnection();
        PreparedStatement ps = con.prepareStatement(sql)) {
      ps.setString(1, matiere);
      ps.setInt(2, semestre);
      ps.setString(3, mention);
      ps.setString(4, niveau);
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
          BigDecimal v = rs.getBigDecimal("value");
          result.add(new Student(
              rs.getInt("id"), rs.getString("name"), rs.getString("mail"),
              v == null ? "" : v.toPlainString()));
        }
      }
    }
    return result;
  }

  public void saveNotes(Map<Integer, BigDecimal> notes, String matiere, int semestre)
      throws SQLException {
    String sql =
        "INSERT INTO note (student_id, matiere, semester, `value`) VALUES (?, ?, ?, ?) "
            + "ON DUPLICATE KEY UPDATE `value` = VALUES(`value`)";
    try (Connection con = Database.getConnection()) {
      con.setAutoCommit(false);
      try (PreparedStatement ps = con.prepareStatement(sql)) {
        for (Map.Entry<Integer, BigDecimal> e : notes.entrySet()) {
          ps.setInt(1, e.getKey());
          ps.setString(2, matiere);
          ps.setInt(3, semestre);
          ps.setBigDecimal(4, e.getValue());
          ps.addBatch();
        }
        ps.executeBatch();
        con.commit();
      } catch (SQLException ex) {
        con.rollback();
        throw ex;
      }
    }
  }

  private List<String> listOfStrings(String sql, Object... params) throws SQLException {
    List<String> result = new ArrayList<>();
    try (Connection con = Database.getConnection();
        PreparedStatement ps = con.prepareStatement(sql)) {
      for (int i = 0; i < params.length; i++) {
        ps.setObject(i + 1, params[i]);
      }
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
          result.add(rs.getString(1));
        }
      }
    }
    return result;
  }
}