package dao;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Note;
import exception.NoteInvalideException;
import util.DBConnection;//mise anle (chemin) makany amle base de donnée

public class NoteDao 
{

    // Toutes les notes d'un étudiant (tous semestres)
    public List<Note> noteStudent(int studentId) throws SQLException, NoteInvalideException
    {
        String sql = "SELECT student_id, matiere, semester, value "
                   + "FROM note WHERE student_id = ? "
                   + "ORDER BY semester, matiere";
        List<Note> notes = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) 
        {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) 
            {
                while (rs.next()) 
                {
                    notes.add(creerNote(rs));
                }
            }
        }
        return notes;
    }

    // Les notes d'un étudiant pour un seul semestre
    public List<Note> noteStudentAndSemester(int studentId, int semester) throws SQLException,NoteInvalideException
    {
        String sql = "SELECT student_id, matiere, semester, value "
                   + "FROM note WHERE student_id = ? AND semester = ? "
                   + "ORDER BY matiere";
        List<Note> notes = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) 
        {
            ps.setInt(1, studentId);
            ps.setInt(2, semester);
            try (ResultSet rs = ps.executeQuery()) 
            {
                while (rs.next()) 
                {
                    notes.add(creerNote(rs));
                }
            }
        }
        return notes;
    }

    // Les semestres où l'étudiant a des notes (pour la liste déroulante)
    public List<Integer> findSemesters(int studentId) throws SQLException 
    {
        String sql = "SELECT DISTINCT semester FROM note "
                   + "WHERE student_id = ? ORDER BY semester";
        List<Integer> semesters = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) 
        {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) 
            {
                while (rs.next()) 
                {
                    semesters.add(rs.getInt("semester"));
                }
            }
        }
        return semesters;
    }

        // Récupère la moyenne d'un semestre, déjà calculée par l'autre groupe
    // Retourne null s'il n'y a pas encore de moyenne pour ce semestre
    public Double findMoyenne(int studentId, int semester) throws SQLException 
    {
        
        String sql = "SELECT value FROM moyenne "
                   + "WHERE student_id = ? AND semester = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) 
        {
            ps.setInt(1, studentId);
            ps.setInt(2, semester);
            try (ResultSet rs = ps.executeQuery()) 
            {
                if (rs.next()) 
                {
                    return rs.getDouble("value");
                }
            }
        }
        return null;
    }

    // Transforme une ligne de la base en objet Note
    private Note creerNote(ResultSet rs) throws SQLException,NoteInvalideException
    {
        return new Note(
            rs.getInt("student_id"),
            rs.getString("matiere"),
            rs.getInt("semester"),
            rs.getDouble("value")
        );
    }
}