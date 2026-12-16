package com.calculator.dao;

public interface SubjectDao {
    public Optional<Subject> findByName(String name);
}
