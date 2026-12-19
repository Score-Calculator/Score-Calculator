package com.calculator.dao;

import com.calculator.model.Professor;

import java.util.Optional;

public interface ProfessorDao {
    public Optional<Professor> findById (String id);
    public Optional<Professor> findByName (String name);
    public Optional<Professor> findByMail (String mail);
}
