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

public class EnseignementDaoJdbc implements EnseignementDao {
    private static final String GET_ENSEIGNEMENT_OF = "SELECT prof_id, mention, niveau, matiere FROM class WHERE prof_id=? ORDER BY mention, niveau, matiere";

    @Override
    public List<Enseignement> getEnseignementOf(String professorId) {
        List<Enseignement> lEs =  new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(GET_ENSEIGNEMENT_OF);
        ) {
            ps.setString(1, professorId);
            try (ResultSet rs = ps.executeQuery()){
                while(rs.next()){
                    appendResult(rs,lEs);
                }
                return lEs;
            }
        } catch (SQLException e){
            throw new DaoException("getEnseignementOf failed: ", e);
        }
    }

    private void appendResult(ResultSet rs, List<Enseignement> lEs) throws SQLException {
        String mention = rs.getString("mention");
        String niveau = rs.getString("niveau");
        String matiere = rs.getString("matiere");
        boolean in = false;
        for(Enseignement e:lEs){
            if(e.getMention().equals(mention)){
                in = true;
                if(!e.getNiveau().contains(niveau)){
                    e.addToNiveaux(niveau);
                }
                e.addToSubject(matiere);
            }
        }
        if(!in){
            lEs.add(new Enseignement(rs.getString("prof_id"), mention, niveau, matiere));
        }
    }

}
