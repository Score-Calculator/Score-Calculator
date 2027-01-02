package com.servlet;

import java.io.IOException;
import java.sql.SQLException;

import com.classe.Student;
import com.dao.EtudiantDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** TEMPORAIRE, pour tester sans le vrai login : /dev-login?id=1  -- NE PAS COMMITER */
@WebServlet("/dev-login")
public class DevLoginServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            Student s = new EtudiantDAO().findById(Integer.parseInt(req.getParameter("id")));
            if (s == null) { resp.sendError(404, "Aucun étudiant avec cet id"); return; }
            req.getSession().setAttribute("student", s);   // même clé que NoteServlet
            resp.sendRedirect(req.getContextPath() + "/accueil");
        } catch (SQLException | NumberFormatException e) {
            throw new ServletException(e);
        }
    }
}