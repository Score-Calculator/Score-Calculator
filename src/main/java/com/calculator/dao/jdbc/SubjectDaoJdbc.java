package com.calculator.dao.jdbc;

import com.calculator.dao.DaoException;
import com.calculator.dao.Database;
import com.calculator.dao.SubjectDao;
import com.calculator.model.Subject;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class SubjectDaoJdbc implements SubjectDao {
    private static final String FIND_BY_NAME="SELECT matiere FROM matiere WHERE name=?";

    @Override
    public Optional<Subject> findByName(String name){
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(FIND_BY_NAME);){
            ps.setString(1,name);
            try(ResultSet rs = ps.executeQuery()){
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch(SQLException e){
            throw new DaoException("Find matiere by name failed: ", e);
        }
    }

    private Subject map(ResultSet rs)
            throws SQLException {
        String name = rs.getString("matiere");
        return new Subject(name);
    }
}
