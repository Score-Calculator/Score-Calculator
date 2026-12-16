package com.calculator.dao;

import com.calculator.model.Student;

import java.util.Optional;

public interface StudentDao {
    public Optional<Student> findById(String id);
    public Optional<Student> findByName(String name);
    public Optional<Student> findByEmail(String email);
}
