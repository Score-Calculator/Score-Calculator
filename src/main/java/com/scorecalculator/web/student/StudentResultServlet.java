package servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import classe.Student;
import com.calculator.model.Notes; // Notes.java
import service.ResultService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/student/results")
public class StudentResultServlet extends HttpServlet 
{
    private ResultService service = new ResultService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException 
    {
        HttpSession session = request.getSession(false);
        Student student = (session == null) ? null : (Student) session.getAttribute("student");

        if (student == null) 
        {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        try 
        {
            int studentId = student.getId();   // Student.java

            List<Integer> semestres = service.getSemestres(studentId);
            int semester = service.choisirSemestre(semestres, request.getParameter("semestre"));

            Notes notes = null;
            Double moyenne = null;
            if (!semestres.isEmpty()) 
            {
                notes = service.getNotes(studentId, semester);
                moyenne = service.getMoyenne(studentId, semester);
            }

            request.setAttribute("student", student);
            request.setAttribute("semestres", semestres);
            request.setAttribute("semestreChoisi", semester);
            request.setAttribute("notes", notes);
            request.setAttribute("moyenne", moyenne);   // peut être null
            request.getRequestDispatcher("/WEB-INF/views/student/results.jsp").forward(request, response);
        } 
        catch (SQLException e) 
        {
            e.printStackTrace();
            request.setAttribute("erreur", "Impossible de charger vos notes pour le moment.");
            request.getRequestDispatcher("/WEB-INF/views/erreur.jsp").forward(request, response);
        } 
       
    }
}
