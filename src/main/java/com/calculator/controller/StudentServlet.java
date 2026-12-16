package com.calculator.controller;

import com.calculator.dao.StudentDao;
import com.calculator.dao.StudentDaoJdbc;
import com.calculator.model.Student;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Optional;

@WebServlet("/student")
public class StudentServlet extends HttpServlet {
    private StudentDao studentDao = new StudentDaoJdbc();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        Student st=studentDao.findById("UA007845FS2026L1").get();
        req.setAttribute("st",st);
        req.getRequestDispatcher("/WEB-INF/views/student.jsp").forward(req,res);
    }
}
