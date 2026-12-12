package com.example.servlet;

import java.io.IOException;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/data")
public class InputDataServlet extends HttpServlet {
  @Override
  public void doGet(HttpServletRequest req, HttpServletResponse res)
      throws IOException, ServletException {
    String subject = req.getParameter("matieres");
    String mention = req.getParameter("mentions");
    String semester = req.getParameter("semestre");
    String niveau = req.getParameter("niveaux");
    req.setAttribute("subject", subject);
    req.setAttribute("mention", mention);
    req.setAttribute("semester", semester);
    req.setAttribute("niveau", niveau);
    req.getRequestDispatcher("/WEB-INF/views/professor.jsp").forward(req, res);
  }
}
