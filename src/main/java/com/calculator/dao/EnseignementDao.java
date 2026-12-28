package com.calculator.dao;

import java.util.List;

import com.calculator.model.Enseignement;

public interface EnseignementDao {
    public List<Enseignement> getEnseignementOf(String professorId);
}
