package com.calculator.dao;

import com.calculator.model.Student;

import java.util.Optional;
import java.util.List;
import java.sql.Connection;

public interface StudentDao {
    public Optional<Student> findById(String id);
    public Optional<Student> findByName(String name);
    public Optional<Student> findByMail(String mail);
    List<Student> findWithNotes(Connection conn, String niveau);
}
