package com.calculator.controller;

import com.calculator.dao.EnseignementDao;
import com.calculator.dao.ProfessorDao;
import com.calculator.model.Enseignement;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.calculator.dao.EnseignementDao;
import com.calculator.dao.jdbc.EnseignementDaoJdbc;
import com.calculator.model.Enseignement;

@WebServlet("/professor")
public class ProfessorServlet extends HttpServlet {

    public EnseignementDao enseignementDao = new EnseignementDaoJdbc();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        List<Enseignement> lEs = enseignementDao.getEnseignementOf("1");
        req.setAttribute("enseignements", lEs);
        req.getRequestDispatcher("/WEB-INF/views/exam/score-entry.jsp").forward(req,res);
    }
}
