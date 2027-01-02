package service;

import java.sql.SQLException;
import java.util.List;
import com.calculator.model.Notes;
import dao.NoteDao;
import exception.NoteInvalideException;

public class ResultService 
{
    private NoteDao noteDao = new NoteDao();

    // tableau de bord et liste déroulante
    public List<Integer> getSemestres(int studentId) throws SQLException 
    {
        return noteDao.findSemesters(studentId);
    }

    // Choisit le semestre à afficher : celui demandé s'il appartient à l'étudiant,
    // sinon son dernier semestre (0 s'il n'a aucune note)
    public int choisirSemestre(List<Integer> semestres, String param) 
    {
        if (semestres.isEmpty()) 
        {
            return 0;
        }
        try 
        {
            int s = Integer.parseInt(param);
            if (semestres.contains(s)) 
            {
                return s;
            }
        } 
        catch (NumberFormatException e) 
        {
            // paramètre absent ou invalide : on prend le dernier semestre
        }
        return semestres.get(semestres.size() - 1);
    }

    public Notes getNotes(int studentId, int semester) throws SQLException, NoteInvalideException 
    {
        return noteDao.findNotes(studentId, semester);
    }

    // Moyenne déjà calculée par l'autre groupe (null si absente)
    public Double getMoyenne(int studentId, int semester) throws SQLException 
    {
        return noteDao.findMoyenne(studentId, semester);
    }
}
