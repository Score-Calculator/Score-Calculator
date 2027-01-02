package com.scorecalculator.web.professor;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import com.scorecalculator.exception.DataAccessException;
import com.scorecalculator.model.account.SessionUser;
import com.scorecalculator.model.roster.RosterRow;
import com.scorecalculator.service.ProfessorRosterService;

public class StudentRosterServlet extends HttpServlet{

    private final String sessionAttribute = "sessionUser";
    private final ProfessorRosterService service;

    public StudentRosterServlet(ProfessorRosterService service)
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

        String level = emptyToNull(request.getParameter("niveau"));
        Long parcoursId = toLong(request.getParameter("parcours"));
        Long yearId = toLong(request.getParameter("annee"));

        List<RosterRow> rows = new ArrayList<>();
        Map<String, String> levelChoices = new TreeMap<>();
        Map<Long, String> parcoursChoices = new TreeMap<>();
        Map<Long, String> yearChoices = new TreeMap<>();

        try
        {
            List<RosterRow> all = service.findRoster(user, null, null, null);
            for (RosterRow row : all)
            {
                levelChoices.put(row.getLevelCode(), row.getLevelCode());
                parcoursChoices.put(row.getParcoursId(), row.getParcoursName());
                yearChoices.put(row.getAcademicYearId(), row.getYearLabel());
            }

            Boolean noFilter = (level == null && parcoursId == null && yearId == null);
            rows = noFilter ? all : service.findRoster(user, level, parcoursId, yearId);
        }
        catch (DataAccessException e)
        {
            request.setAttribute("error", "Impossible de charger la liste des étudiants pour le moment.");
        }

        request.setAttribute("rows", rows);
        request.setAttribute("levelChoices", levelChoices);
        request.setAttribute("parcoursChoices", parcoursChoices);
        request.setAttribute("yearChoices", yearChoices);

        request.getRequestDispatcher("/WEB-INF/views/professor/roster.jsp").forward(request, response);
    }

    private Long toLong(String text)
    {
        if (text == null || text.isBlank())
        {
            return null;
        }
        try
        {
            return Long.valueOf(text.trim());
        }
        catch (NumberFormatException e)
        {
            return null;
        }
    }

    private String emptyToNull(String text)
    {
        return (text == null || text.isBlank()) ? null : text.trim();
    }
}
