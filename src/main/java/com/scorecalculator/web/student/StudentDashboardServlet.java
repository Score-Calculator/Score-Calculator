package student;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import classe.Student;
import service.ResultService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/student/dashboard")
public class StudentDashboardServlet extends HttpServlet 
{
    private ResultService service = new ResultService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException 
    {
        // L'étudiant connecté vient de la session (nom d'attribut à adapter si besoin)
        HttpSession session = request.getSession(false);
        Student student = (session == null) ? null : (Student) session.getAttribute("student");

        if (student == null) 
        {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        try 
        {
            List<Integer> semestres = service.getSemestres(student.getId());

            request.setAttribute("student", student);
            request.setAttribute("semestres", semestres);
            request.getRequestDispatcher("/WEB-INF/views/student/dashboard.jsp").forward(request, response);
        } 
        catch (SQLException e) 
        {
            e.printStackTrace();
            request.setAttribute("erreur", "Impossible de charger votre tableau de bord pour le moment.");
        }
    }
}
