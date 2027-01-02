package com.calculator.dao;

import com.calculator.model.exam.Score;

import java.sql.Connection;
import java.util.List;
import java.util.Map;

public interface ScoreDao {

    Boolean isTaughtBy(Connection connection, String professorId, String mention, String niveau,String matiere, Integer semester);

    List<Score> findScores(Connection connection, String mention, String niveau,String matiere, Integer semester);

    void saveScores(Connection connection, Map<String, Double> notes,String matiere, Integer semester);

    List<String> findMentions(Connection connection, String professorId);

    List<String> findNiveaux(Connection connection, String professorId, String mention);

    List<String> findMatieres(Connection connection, String professorId, String mention, String niveau);

    List<Integer> findSemesters(Connection connection, String professorId, String mention,String niveau, String matiere);
}