package com.calculator.controller;

import com.calculator.dao.ProfessorDao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

import com.calculator.dao.ProfessorDao;
import com.calculator.dao.jdbc.ProfessorDaoJdbc;

@WebServlet("/professor")
public class ProfessorServlet extends HttpServlet {

    public ProfessorDao profDao = new ProfessorDaoJdbc();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/professor.jsp").forward(req,res);
    }
}
