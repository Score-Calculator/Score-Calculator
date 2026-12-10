
package com.scorecalculator.servlet;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/professor")
public class ProfessorServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // Transfère la requête vers le fichier JSP protégé dans WEB-INF
        request.getRequestDispatcher("/WEB-INF/views/professor.jsp").forward(request, response);
    }
}
