package com.example.servlet;

import java.io.IOException;
import java.sql.SQLException;

import com.example.dao.ReferenceDao;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/professor")
public class ProfServlet extends HttpServlet {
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

    request.getRequestDispatcher("/WEB-INF/views/professor.jsp").forward(request, response);
  }
}
