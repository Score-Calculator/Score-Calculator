package com.scorecalculator.dao;

import java.sql.SQLException;
import java.util.ArrayList;

import com.scorecalculator.model.Student;

public interface ProfDaoInterface
{
	public String login(String id, String password) throws SQLException;
	public ArrayList<Student> loadStudents();
}
