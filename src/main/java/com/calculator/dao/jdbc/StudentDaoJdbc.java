package com.calculator.dao.jdbc;

import com.calculator.dao.DaoException;
import com.calculator.dao.Database;
import com.calculator.dao.StudentDao;
import com.calculator.model.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.Optional;
import java.util.List;

public class StudentDaoJdbc implements StudentDao{
    private final String FIND_BY_ID="SELECT id, name, mention, niveau, mail FROM student WHERE id=?";
    private final String FIND_BY_NAME="SELECT id, name, mention, niveau, mail FROM student WHERE name=?";
    private final String FIND_BY_MAIL="SELECT id, name, mention, niveau, mail FROM student WHERE mail=?";
    private final String FIND_BY_MENTION_AND_NIVEAU="SELECT id, name, mention, niveau, mail FROM student WHERE mention=? AND niveau=?";

    @Override
    public Optional<Student> findById(String id) {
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
    public Optional<Student> findByName(String name) {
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
    public Optional<Student> findByMail(String mail) {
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

    @Override
    public List<Student> findByMentionAndNiveau(String mention, String niveau){
        List<Student> students = new ArrayList<>();
        try (Connection c = Database.getConnection();
            PreparedStatement ps = c.prepareStatement(FIND_BY_MENTION_AND_NIVEAU);){
            ps.setString(1,mention);
            ps.setString(2, niveau);
            try(ResultSet rs=ps.executeQuery()){
                while(rs.next()){
                    students.add(map(rs));
                }
                return students;
            }
        }
        catch(SQLException e){
            throw new DaoException("findByMentionAndNiveau failed: ", e);
        }
    }

    private Student map(ResultSet rs) throws SQLException {
        String id = rs.getString("id");
        String name = rs.getString("name");
        String email = rs.getString("mail");
        String mention = rs.getString("mention");
        String niveau = rs.getString("niveau");

        return new Student(id, name, email, mention, niveau);
    }
}
