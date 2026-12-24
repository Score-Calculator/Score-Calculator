package servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import classe.Student;
import dao.NoteDao;
import model.Note;
import exception.NoteInvalideException;

import jakarta.servlet.ServletException;         
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/notes")
public class NoteServlet extends HttpServlet 
{

    private NoteDao noteDao = new NoteDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)throws ServletException, IOException 
    {

        //  Récupérer l'étudiant connecté (depuis la session, jamais depuis l'URL)
        HttpSession session = request.getSession(false);
        
        Student student = (session == null) ? null : (Student) session.getAttribute("student"); 
        // Pas connecté : retour à la page de connexion
        if (student == null) 
        {
            
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        try 
        {
            int studentId = student.getId();

            //  Les semestres de l'étudiant (pour la liste déroulante)
            List<Integer> semestres = noteDao.findSemesters(studentId);

            // Le semestre demandé (par défaut : le dernier)
            int semester = 0;
            String param = request.getParameter("semestre");

            if (param != null) 
            {
                try 
                {
                    semester = Integer.parseInt(param);
                } 
                catch (NumberFormatException e) 
                {
                    semester = 0;
                }
            }
            if (!semestres.contains(semester) && !semestres.isEmpty()) 
            {
                semester = semestres.get(semestres.size() - 1);
            }

            // Les notes et la moyenne (si l'étudiant a au moins un semestre)
            List<Note> notes = null;
            Double moyenne = null;
            
            if (!semestres.isEmpty()) 
            {
                notes = noteDao.noteStudentAndSemester(studentId, semester);
                moyenne = noteDao.findMoyenne(studentId, semester);
            }

     
            request.setAttribute("student", student);
            request.setAttribute("semestres", semestres);
            request.setAttribute("semestreChoisi", semester);
            request.setAttribute("notes", notes);
            request.setAttribute("moyenne", moyenne);  

            request.getRequestDispatcher("/WEB-INF/views/notes.jsp").forward(request, response);

        } 
        catch (SQLException e) 
        {
            e.printStackTrace();
            request.setAttribute("erreur", "Impossible de charger vos notes pour le moment.");
            request.getRequestDispatcher("/WEB-INF/views/erreur.jsp").forward(request, response);
        }
        catch (NoteInvalideException e) 
        {
          
            e.printStackTrace();
            request.setAttribute("erreur", "Une note enregistrée est invalide : " + e.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/erreur.jsp").forward(request, response);
        }
    }
}