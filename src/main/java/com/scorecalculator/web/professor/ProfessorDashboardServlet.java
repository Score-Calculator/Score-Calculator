package com.scorecalculator.web.professor;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import com.scorecalculator.exception.DataAccessException;
import com.scorecalculator.model.account.SessionUser;
import com.scorecalculator.model.roster.ProfessorSubject;
import com.scorecalculator.service.ProfessorRosterService;

public class ProfessorDashboardServlet extends HttpServlet
{
    private final String sessionAttribute = "sessionUser";

    private final ProfessorRosterService service;

    public ProfessorDashboardServlet(ProfessorRosterService service)
    {
        this.service = service;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException
        {

        HttpSession session = request.getSession(false);
        SessionUser user = (session == null) ? null : (SessionUser) session.getAttribute(sessionAttribute);
        if (user == null)
        {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }

        List<ProfessorSubject> subjects = new ArrayList<>();
        try
        {
            subjects = service.findSubjects(user);
        } catch (DataAccessException e)
        {
            request.setAttribute("error", "Impossible de charger vos matières pour le moment.");
        }
        request.setAttribute("subjects", subjects);

        request.getRequestDispatcher("/WEB-INF/views/professor/dashboard.jsp").forward(request, response);
    }
}
