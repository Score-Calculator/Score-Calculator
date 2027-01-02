package com.calculator.dao.jdbc;

import com.calculator.dao.DaoException;
import com.calculator.dao.ScoreDao;
import com.calculator.model.Student;
import com.calculator.model.exam.Score;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class JdbcScoreDao implements ScoreDao {
    private String IS_TAUGHT_BY =
            "SELECT 1 FROM class " + "WHERE prof_id = ? AND mention = ? AND niveau = ? AND matiere = ? AND semester = ? "+ "LIMIT 1";

    private String FIND_SCORES ="SELECT s.id, s.name, s.mail, s.mention, s.niveau, n.`value` "+ "FROM student s "+ "LEFT JOIN note n ON n.student_id = s.id AND n.matiere = ? AND n.semester = ? "+ "WHERE s.mention = ? AND s.niveau = ? "+ "ORDER BY s.name";

    private String SAVE_SCORE =
            "INSERT INTO note (student_id, matiere, semester, `value`) VALUES (?, ?, ?, ?) AS new_note "+ "ON DUPLICATE KEY UPDATE `value` = new_note.`value`";

    private String FIND_MENTIONS =
            "SELECT DISTINCT mention FROM class WHERE prof_id = ? ORDER BY mention";

    private String FIND_NIVEAUX =
            "SELECT DISTINCT niveau FROM class WHERE prof_id = ? AND mention = ? ORDER BY niveau";

    private String FIND_MATIERES =
            "SELECT DISTINCT matiere FROM class "+ "WHERE prof_id = ? AND mention = ? AND niveau = ? ORDER BY matiere";

    private String FIND_SEMESTERS =
            "SELECT DISTINCT semester FROM class "+ "WHERE prof_id = ? AND mention = ? AND niveau = ? AND matiere = ? ORDER BY semester";
}
  @Override
    public List<String> findMentions(Connection connection, String professorId) {
        return column(connection, FIND_MENTIONS, String.class, professorId);
    }

    @Override
    public List<String> findNiveaux(Connection connection, String professorId, String mention) {
        return column(connection, FIND_NIVEAUX, String.class, professorId, mention);
    }

    @Override
    public List<String> findMatieres(Connection connection, String professorId,String mention, String niveau) {
        return column(connection, FIND_MATIERES, String.class, professorId, mention, niveau);
    }

    @Override
    public List<Integer> findSemesters(Connection connection, String professorId,String mention, String niveau, String matiere) {
        return column(connection, FIND_SEMESTERS, Integer.class,professorId, mention, niveau, matiere);
    }