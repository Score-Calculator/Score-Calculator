package com.scorecalculator.servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.scorecalculator.dao.ReferenceDao;
import db.Database;

import classe.Student;
import classe.StudentNote;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/professor")
public class ProfServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		ReferenceDao dao = new ReferenceDao();

		try {
			request.setAttribute("mentions", dao.findMentions());
			request.setAttribute("niveaux", dao.findNiveaux());
			request.setAttribute("matieres", dao.findMatieres());
		} catch (SQLException e) {
			throw new ServletException("Unable to load reference data from the database", e);
		}

		String mention = request.getParameter("mention");
		String niveau = request.getParameter("niveau");
		String semestreTexte = request.getParameter("semestre");
		String matiere = request.getParameter("matiere");

		Integer semestre = null;
		if (semestreTexte != null && !semestreTexte.isEmpty()) {
			try {
				semestre = Integer.parseInt(semestreTexte);
			} catch (NumberFormatException e) {
				semestre = null;
			}
		}

		request.setAttribute("mention", mention);
		request.setAttribute("niveau", niveau);
		request.setAttribute("semester", semestreTexte);
		request.setAttribute("subject", matiere);

		List<StudentNote > etudiants = new ArrayList<>();
		if (niveau != null && !niveau.isEmpty()) {
			try
			{
				etudiants = chargerEtudiants(niveau, semestre, matiere);
			}
			catch (SQLException e)
			{
				throw new ServletException("Erreur lors du chargement des étudiants", e);
			}
		}
		request.setAttribute("etudiants", etudiants);

		request.getRequestDispatcher("/WEB-INF/views/professor.jsp").forward(request, response);
	}

	private List<StudentNote > chargerEtudiants(String niveau, Integer semestre, String matiere) throws SQLException
	{

		String sql =
			"SELECT e.id, e.nom, e.mail, e.mention, e.niveau, n.value AS note "
			+ "FROM etudiant e "
			+ "LEFT JOIN note n ON n.student_id = e.id "
			+ "AND n.matiere = ? AND n.semester = ? "
			+ "WHERE e.niveau = ? "
			+ "ORDER BY e.nom ASC";

		String matiereParam = (matiere != null && !matiere.isEmpty()) ? matiere : "";
		int semestreParam = (semestre != null) ? semestre : 0;

		List<StudentNote > liste = new ArrayList<>();

		try (Connection con = Database.getConnection();
			 PreparedStatement ps = con.prepareStatement(sql))
		{

			ps.setString(1, matiereParam);
			ps.setInt(2, semestreParam);
			ps.setString(3, niveau);

			try (ResultSet rs = ps.executeQuery())
			{
				while (rs.next())
				{
					Student etu = new Student(
						rs.getInt("id"),
						rs.getString("nom"),
						rs.getString("mail"),
						rs.getString("niveau"),
						rs.getString("mention")
					);
					Double note = null;
					Object noteObj = rs.getObject("note");
					
					if (noteObj != null){
						note = rs.getDouble("note");
					}
					
					liste.add(new StudentNote(etu, note));
				}
			}
		}
		return liste;
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException
	{
		request.setCharacterEncoding("UTF-8");
		String matiere = request.getParameter("matiere");
		String semestreTexte = request.getParameter("semestre");

		if (matiere == null || semestreTexte == null)
		{
			response.sendError(400, "Matière ou semestre manquant");
			return;
		}

		int semestre;
		try
		{
			semestre = Integer.parseInt(semestreTexte);
		}
		catch (NumberFormatException e)
		{
			response.sendError(400, "Semestre invalide");
			return;
		}

		String sql = "INSERT INTO note (student_id, matiere, semester, value) VALUES (?, ?, ?, ?) "
				   + "ON DUPLICATE KEY UPDATE value = VALUES(value)";
		int enregistrees = 0;

		try (Connection con = Database.getConnection();
			 PreparedStatement ps = con.prepareStatement(sql))
		{

			for (Map.Entry<String, String[]> champ : request.getParameterMap().entrySet())
			{
				if (!champ.getKey().startsWith("note_"))
				{
					continue;
				}

				String texte = champ.getValue()[0].trim().replace(',', '.');
				if (texte.isEmpty())
				{
					continue;
				}

				int studentId = Integer.parseInt(champ.getKey().substring(5));
				double valeur = Double.parseDouble(texte);

				if (valeur < 0 || valeur > 20)
				{
					response.sendError(400, "Note hors de l'intervalle 0 à 20");
					return;
				}

				ps.setInt(1, studentId);
				ps.setString(2, matiere);
				ps.setInt(3, semestre);
				ps.setDouble(4, valeur);
				ps.addBatch();
				enregistrees++;
			}
			ps.executeBatch();

		} catch (SQLException | NumberFormatException e)
		{
			throw new ServletException("Erreur lors de l'enregistrement des notes", e);
		}

		response.sendRedirect(request.getContextPath() + "/professor?saved=" + enregistrees);
	}
}