package com.calculator.controller;

import com.calculator.dao.EnseignementDao;
import com.calculator.dao.StudentDao;
import com.calculator.dao.jdbc.StudentDaoJdbc;
import com.calculator.model.Enseignement;
import com.calculator.model.Student;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

import com.calculator.dao.jdbc.EnseignementDaoJdbc;
import com.calculator.model.Enseignement;

@WebServlet("/professor/scores")
public class ProfessorServlet extends HttpServlet {

    private EnseignementDao enseignementDao = new EnseignementDaoJdbc();
    private StudentDao studentDao = new StudentDaoJdbc();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        List<Enseignement> lEs = enseignementDao.getEnseignementOf("2");
        List<Student> students = List.of();
        if (!lEs.isEmpty()) {
            String mention = req.getParameter("mention");
            String niveau = req.getParameter("niveau");
            Enseignement selected = lEs.stream()
                    .filter(e -> e.getMention().equals(mention) && e.getNiveau().equals(niveau))
                    .findFirst()
                    .orElse(lEs.get(0));
            students = studentDao.findByMentionAndNiveau(selected.getMention(), selected.getNiveau());
        }
        req.setAttribute("enseignements", lEs);
        req.setAttribute("students", students);
        req.getRequestDispatcher("/WEB-INF/views/exam/score-entry.jsp").forward(req,res);
    }
}
