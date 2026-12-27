package com.calculator.dao.jdbc;

import com.calculator.dao.DaoException;
import com.calculator.dao.Database;
import com.calculator.dao.EnseignementDao;
import com.calculator.model.Enseignement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EnseignementDaoJdbc implements EnseignementDao {
    private final String GET_ENSEIGNEMENT_OF = "SELECT prof_id, mention, niveau, matiere FROM class WHERE prof_id=?";

    @Override
    public Optional<List<Enseignement>> getEnseignementOf(String professorId) {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(GET_ENSEIGNEMENT_OF);
        ) {
            ps.setString(1, professorId);
            try (ResultSet rs = ps.executeQuery()){
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e){
            throw new DaoException("getEnseignementOf failed: ", e);
        }
    }

    private List<Enseignement> map(ResultSet rs) throws SQLException{
        List<Enseignement> lEs = new ArrayList<>();
        while(true){
            String mention = rs.getString("mention");
            String niveau = rs.getString("niveau");
            String subject = rs.getString("matiere");
            Enseignement es = new Enseignement(rs.getString("prof_id"),mention, niveau, subject);
            lEs.add(es);
            if(!rs.next()) {
                break;
            }
        }
        return lEs;
    }

}
