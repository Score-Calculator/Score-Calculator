package com.calculator.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import com.calculator.model.academic.Formation;
import com.calculator.model.academic.Mention;
import com.calculator.model.academic.Parcours;

public interface ReferenceDao 
{
        List<Formation> findAllFormations(Connection connection) throws SQLException;
        List<Mention> findAllMentions(Connection connection) throws SQLException;
        List<Parcours> findAllParcours(Connection connection) throws SQLException;
}
