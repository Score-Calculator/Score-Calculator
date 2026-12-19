package com.calculator.dao.jdbc;

import com.calculator.dao.DaoException;
import com.calculator.dao.Database;
import com.calculator.dao.ProfessorDao;
import com.calculator.model.Professor;

import java.sql.*;
import java.util.Optional;

public class ProfessorDaoJdbc implements ProfessorDao {
    private final String FIND_BY_ID="SELECT id, name, mail FROM professor WHERE id=?";
    private final String FIND_BY_NAME="SELECT id, name, mail FROM professor WHERE name=?";
    private final String FIND_BY_MAIL="SELECT id, name, mail FROM professor WHERE mail=?";

    @Override
    public Optional<Professor> findById(String id) {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(FIND_BY_ID);){
            ps.setString(1,id);
            try (ResultSet rs=ps.executeQuery()){
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e){
            throw new DaoException("findById failed: ", e);
        }
    }

    @Override
    public Optional<Professor> findByName(String name) {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(FIND_BY_NAME);){
            ps.setString(1,name);
            try (ResultSet rs=ps.executeQuery()){
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e){
            throw new DaoException("findByName failed: ", e);
        }
    }

    @Override
    public Optional<Professor> findByMail(String mail) {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(FIND_BY_MAIL);){
            ps.setString(1,mail);
            try (ResultSet rs=ps.executeQuery()){
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e){
            throw new DaoException("findByMail failed: ", e);
        }
    }

    private Professor map(ResultSet rs) throws SQLException {
        String id = rs.getString("id");
        String name = rs.getString("name");
        String email = rs.getString("mail");

        return new Professor(id, name, email);
    }
}
