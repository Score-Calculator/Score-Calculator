package com.calculator.dao.jdbc;

import com.calculator.dao.DaoException;
import com.calculator.dao.Database;
import com.calculator.dao.StudentDao;
import com.calculator.model.Notes;
import com.calculator.model.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StudentDaoJdbc implements StudentDao {
	private final String FIND_BY_ID = "SELECT id, name, mention, niveau, mail FROM student WHERE id=?";
	private final String FIND_BY_NAME = "SELECT id, name, mention, niveau, mail FROM student WHERE name=?";
	private final String FIND_BY_MAIL = "SELECT id, name, mention, niveau, mail FROM student WHERE mail=?";

	@Override
	public Optional<Student> findById(String id) {
		try (Connection c = Database.getConnection();
				PreparedStatement ps = c.prepareStatement(FIND_BY_ID);) {
			ps.setString(1, id);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? Optional.of(map(rs)) : Optional.empty();
			}
		} catch (SQLException e) {
			throw new DaoException("findById failed: ", e);
		}
	}

	@Override
	public Optional<Student> findByName(String name) {
		try (Connection c = Database.getConnection();
				PreparedStatement ps = c.prepareStatement(FIND_BY_NAME);) {
			ps.setString(1, name);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? Optional.of(map(rs)) : Optional.empty();
			}
		} catch (SQLException e) {
			throw new DaoException("findByName failed: ", e);
		}
	}

	@Override
	public Optional<Student> findByMail(String mail) {
		try (Connection c = Database.getConnection();
				PreparedStatement ps = c.prepareStatement(FIND_BY_MAIL);) {
			ps.setString(1, mail);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? Optional.of(map(rs)) : Optional.empty();
			}
		} catch (SQLException e) {
			throw new DaoException("findByMail failed: ", e);
		}
	}

	private Student map(ResultSet rs) throws SQLException {
		String id = rs.getString("id");
		String name = rs.getString("name");
		String email = rs.getString("mail");
		String mention = rs.getString("mention");
		String niveau = rs.getString("niveau");

		return new Student(id, name, email, mention, niveau);
	}

	// Jonathan
	@Override
	public List<Student> findWithNotes(String niveau)
	{
		String sql = "SELECT e.id, e.nom, e.prenom, e.niveau, "
				+ "n.probabilite, n.programmation, n.reseau, n.admin_sys "
				+ "FROM etudiant e "
				+ "LEFT JOIN note n ON n.id_etudiant = e.id "
				+ "WHERE (? IS NULL OR e.niveau = ?) "
				+ "ORDER BY e.niveau, e.nom, e.prenom";
		List<Student> result = new ArrayList<>();

		try (Connection conn = Database.getConnection();
			PreparedStatement ps = conn.prepareStatement(sql))
		{
			ps.setObject(1, niveau);
			ps.setObject(2, niveau);

			try (ResultSet rs = ps.executeQuery())
			{
				while (rs.next())
				{
					Student stud = this.map(rs);
					stud.setNiveau(rs.getString("niveau"));
					Notes notes = new Notes(
							rs.getObject("probabilite", Double.class),
							rs.getObject("programmation", Double.class),
							rs.getObject("reseau", Double.class),
							rs.getObject("admin_sys", Double.class));
					stud.setNotes(notes);
					result.add(stud);
				}
			}
		} catch (SQLException ex) {
			throw new DaoException("Erreur lecture étudiants+notes", ex);
		}
		return result;
	}

	// Jonathan
	@Override
	public List<String> findDistinctNiveaux()
	{
		String sql = "SELECT DISTINCT niveau FROM etudiant ORDER BY niveau";
		List<String> niveaux = new ArrayList<>();

		try (Connection conn = Database.getConnection();
			PreparedStatement ps = conn.prepareStatement(sql);
				ResultSet rs = ps.executeQuery())
		{
			while (rs.next())
			{
				niveaux.add(rs.getString("niveau"));
			}
		} catch (SQLException ex) {
			throw new DaoException("Erreur lecture niveaux", ex);
		}
		return niveaux;
	}
}
