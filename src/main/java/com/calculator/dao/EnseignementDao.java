package com.calculator.dao;

import java.util.Optional;

import com.calculator.model.Enseignement;

public interface EnseignementDao {
    public Optional<Enseignement> getEnseignementOf(String professorId);
}
