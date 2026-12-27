package com.calculator.dao;

import java.util.List;
import java.util.Optional;

import com.calculator.model.Enseignement;

public interface EnseignementDao {
    public Optional<List<Enseignement>> getEnseignementOf(String professorId);
}
