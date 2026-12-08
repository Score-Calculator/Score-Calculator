package com.example;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/professor")
public class HelloServlet extends HttpServlet {
  @Override 
  protected void doGet(HttpServletRequest request, HttpServletResponse response)
    throws ServletException, IOException {
    request.setAttribute("message", "Hello from the servlet");
    request.getRequestDispatcher("/WEB-INF/views/professor.jsp").forward(request,response);
  }
}
