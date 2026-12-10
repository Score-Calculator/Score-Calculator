package com.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import com.classe.Student;
import com.dao.EtudiantDAO;
import com.dao.NoteDao;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/accueil")
public class ProfilServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final EtudiantDAO etudiantDao = new EtudiantDAO();
    private final NoteDao noteDao = new NoteDao(); // findSemesters() existe déjà (Tsiky)

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // L'étudiant connecté vient de la session (même clé que NoteServlet : "student"), jamais de l'URL
        HttpSession session = request.getSession(false);
        Student connecte = (session == null) ? null : (Student) session.getAttribute("student");
        if (connecte == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        try {
            Student profil = etudiantDao.findById(connecte.getId());
            if (profil == null) {
                request.setAttribute("erreur", "Étudiant introuvable.");
            } else {
                List<Integer> semestres = noteDao.findSemesters(profil.getId());
                request.setAttribute("student", profil);
                request.setAttribute("semestres", semestres);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("erreur", "Impossible de charger votre profil pour le moment.");
        }

        request.getRequestDispatcher("/WEB-INF/views/accueil.jsp").forward(request, response);
    }
}
