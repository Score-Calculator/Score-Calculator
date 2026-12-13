package com.scorecalculator.servlet;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import com.scorecalculator.dao.ProfDao;
import com.scorecalculator.dao.ReferenceDao;
import com.scorecalculator.db.Database;
import com.scorecalculator.model.Student;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/professor")
public class ProfessorServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        ReferenceDao dao = new ReferenceDao();
        ProfDao profDao = new ProfDao();

        try {
            // 1. Les listes déroulantes
            List<String> mentions = dao.findMentions();
            List<String> niveaux = dao.findNiveaux();
            List<String> matieres = dao.findMatieres();
            request.setAttribute("mentions", mentions);
            request.setAttribute("niveaux", niveaux);
            request.setAttribute("matieres", matieres);

            // 2. Le choix de l'utilisateur (paramètres du formulaire GET)
            String mention = request.getParameter("mentions");
            String niveau = request.getParameter("niveaux");
            String semester = request.getParameter("semestre");
            String subject = request.getParameter("matiere");

            // 3. Si les 4 choix sont valides : on charge les étudiants
            Integer semesterNumber = parseSemester(semester);
            if (mention != null && mentions.contains(mention)
                    && niveau != null && niveaux.contains(niveau)
                    && subject != null && matieres.contains(subject)
                    && semesterNumber != null) {

                request.setAttribute("mention", mention);
                request.setAttribute("niveau", niveau);
                request.setAttribute("semester", semester);
                request.setAttribute("subject", subject);

                List<Student> students = profDao.findStudents(mention, niveau, subject, semesterNumber);
                int entered = 0;
                for (Student s : students) {
                    if (s.hasValue()) {
                        entered++;
                    }
                }
                request.setAttribute("students", students);
                request.setAttribute("entered", entered);

                // 4. Message de confirmation après un enregistrement (?saved=N)
                String saved = request.getParameter("saved");
                if (saved != null && saved.matches("\\d{1,4}")) {
                    int n = Integer.parseInt(saved);
                    request.setAttribute("bannerKind", n > 0 ? "ok" : "info");
                    request.setAttribute("bannerText", n > 0
                            ? n + (n > 1 ? " notes enregistrées" : " note enregistrée")
                                + " pour " + subject + ", S" + semester + "."
                            : "Aucune note saisie : rien à enregistrer.");
                }
            }
        } catch (SQLException e) {
            throw new ServletException("Unable to load data from the database", e);
        }

        request.getRequestDispatcher("/WEB-INF/views/professor.jsp").forward(request, response);
    }

    // Reçoit les notes saisies et les enregistre dans la table note
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        String mention = request.getParameter("mentions");
        String niveau = request.getParameter("niveaux");
        String matiere = request.getParameter("matiere");
        String semestreTexte = request.getParameter("semestre");

        if (matiere == null || semestreTexte == null) {
            response.sendError(400, "Matière ou semestre manquant");
            return;
        }

        int semestre;
        try {
            semestre = Integer.parseInt(semestreTexte);
        } catch (NumberFormatException e) {
            response.sendError(400, "Semestre invalide");
            return;
        }

        String sql = "INSERT INTO note (student_id, matiere, semester, value) VALUES (?, ?, ?, ?) "
                   + "ON DUPLICATE KEY UPDATE value = VALUES(value)";
        int enregistrees = 0;

        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            // Chaque note arrive dans un champ nommé note_<id de l'étudiant>
            for (Map.Entry<String, String[]> champ : request.getParameterMap().entrySet()) {
                if (!champ.getKey().startsWith("note_")) {
                    continue;
                }

                String texte = champ.getValue()[0].trim().replace(',', '.');
                if (texte.isEmpty()) {
                    continue;
                }

                int studentId = Integer.parseInt(champ.getKey().substring(5));
                double valeur = Double.parseDouble(texte);

                if (valeur < 0 || valeur > 20) {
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

        } catch (SQLException | NumberFormatException e) {
            throw new ServletException("Erreur lors de l'enregistrement des notes", e);
        }

        // On revient sur la même sélection, avec le nombre de notes enregistrées
        response.sendRedirect(request.getContextPath() + "/professor"
                + "?mentions=" + encode(mention)
                + "&niveaux=" + encode(niveau)
                + "&semestre=" + semestre
                + "&matiere=" + encode(matiere)
                + "&saved=" + enregistrees);
    }

    /** Renvoie le numéro de semestre (1 à 10), ou null si le texte n'est pas valide. */
    private static Integer parseSemester(String value) {
        try {
            int n = Integer.parseInt(value);
            return (n >= 1 && n <= 10) ? n : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Encode un texte pour le mettre dans une adresse (accents, espaces...). */
    private static String encode(String value) {
        return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8);
    }
}