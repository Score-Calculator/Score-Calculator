package com.calculator.dao;

import com.calculator.model.Subject;

import java.util.Optional;

public interface SubjectDao {
    public Optional<Subject> findByName(String name);
}
