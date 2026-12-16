package com.calculator.dao;

import com.calculator.model.Professor;

import java.util.Optionnal;

public interface ProfessorDao {
    public Optionnal<Professor> findById (String id);
    public Optionnal<Professor> findByName (String name);
    public Optionnal<Professor> findByMail (String mail);
}
