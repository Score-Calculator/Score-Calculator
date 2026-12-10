package com.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.classe.Student;
import com.util.DBConnection;

public class EtudiantDAO {

    // Profil d'un étudiant (sans le mot de passe). Retourne null s'il est introuvable.
    public Student findById(int id) throws SQLException {
        String sql = "SELECT id, name, mail, mention, niveau FROM student WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Student s = new Student();
                    s.setId(rs.getInt("id"));
                    s.setName(rs.getString("name"));
                    s.setMail(rs.getString("mail"));
                    s.setMention(rs.getString("mention"));
                    s.setNiveau(rs.getString("niveau")); // 'L1'...'M2' -> Student.niveau doit être un String
                    return s;
                }
            }
        }
        return null;
    }
}
