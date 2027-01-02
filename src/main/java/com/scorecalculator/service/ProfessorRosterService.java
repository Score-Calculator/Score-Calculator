package mg.scorecalculator.service;

import java.util.List;

import mg.scorecalculator.config.TransactionRunner;
import mg.scorecalculator.dao.RosterDao;
import mg.scorecalculator.exception.AccessDeniedException;
import mg.scorecalculator.model.account.SessionUser;
import mg.scorecalculator.model.roster.ProfessorSubject;
import mg.scorecalculator.model.roster.RosterRow;

public class ProfessorRosterService
{

    private final TransactionRunner transactionRunner;
    private final RosterDao rosterDao;

    public ProfessorRosterService(TransactionRunner transactionRunner, RosterDao rosterDao)
    {
        this.transactionRunner = transactionRunner;
        this.rosterDao = rosterDao;
    }

    public List<ProfessorSubject> findSubjects(SessionUser professor)
    {
        Long professorId = checkedProfessorId(professor);
        return transactionRunner.run(connection -> rosterDao.findSubjects(connection, professorId));
    }

    public List<RosterRow> findRoster(SessionUser professor, String levelCode, Long parcoursId, Long academicYearId)
    {
        Long professorId = checkedProfessorId(professor);
        return transactionRunner.run(connection ->
                rosterDao.findRoster(connection, professorId, levelCode, parcoursId, academicYearId));
    }

    private Long checkedProfessorId(SessionUser professor)
    {
        if (professor == null || professor.getUserId() == null)
        {
            throw new AccessDeniedException("Vous devez être connecté en tant que professeur.");
        }
        return professor.getUserId();
    }
}
