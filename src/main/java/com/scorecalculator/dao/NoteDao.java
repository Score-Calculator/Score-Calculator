package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.calculator.model.Notes;
import exception.NoteInvalideException;
import com.calculator.dao.Database;

public class NoteDao 
{
    // À ADAPTER : noms exacts des matières tels qu'ils sont enregistrés dans la table "matiere"
    private static final String M_PROBABILITES = "Probabilités";
    private static final String M_PROGRAMMATION = "Programmation";
    private static final String M_RESEAU = "Réseau";
    private static final String M_ADMIN_SYS = "Administration système";

    // Les notes d'un étudiant pour un semestre, rangées dans un objet Notes
    // Une matière sans note reste à null
    public Notes findNotes(int studentId, int semester) throws SQLException, NoteInvalideException
    {
        String sql = "SELECT matiere, value FROM note "
                   + "WHERE student_id = ? AND semester = ?";
        Notes notes = new Notes();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) 
        {
            ps.setInt(1, studentId);
            ps.setInt(2, semester);
            try (ResultSet rs = ps.executeQuery()) 
            {
                while (rs.next()) 
                {
                    String matiere = rs.getString("matiere");
                    double valeur = rs.getDouble("value");

                    verifierNote(matiere, valeur);

                    if (matiere.equalsIgnoreCase(M_PROBABILITES)) 
                    {
                        notes.setProbabilite(valeur);
                    } 
                    else if (matiere.equalsIgnoreCase(M_PROGRAMMATION)) 
                    {
                        notes.setProgrammation(valeur);
                    } 
                    else if (matiere.equalsIgnoreCase(M_RESEAU)) 
                    {
                        notes.setReseau(valeur);
                    } 
                    else if (matiere.equalsIgnoreCase(M_ADMIN_SYS)) 
                    {
                        notes.setAdminSys(valeur);
                    }
                    // les autres matières (Anglais, etc.) n'existent pas dans Notes : ignorées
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
        // À ADAPTER : nom de la table et des colonnes de la moyenne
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

    // Exception faite main : refuse une note impossible
    private void verifierNote(String matiere, double valeur) throws NoteInvalideException 
    {
        if (matiere == null || matiere.trim().isEmpty()) 
        {
            throw new NoteInvalideException("La matière ne peut pas être vide.");
        }
        if (Double.isNaN(valeur) || valeur < 0 || valeur > 20) 
        {
            throw new NoteInvalideException("La note de " + matiere
                    + " doit être comprise entre 0 et 20 (reçu : " + valeur + ").");
        }
    }
}
