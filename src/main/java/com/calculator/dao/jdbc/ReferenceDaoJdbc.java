package com.calculator.dao.jdbc;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.calculator.dao.ReferenceDao;
import com.calculator.model.academic.Formation;
import com.calculator.model.academic.Mention;
import com.calculator.model.academic.Parcours;

public class ReferenceDaoJdbc implements ReferenceDao
{
    
	@Override
	public List<Formation> findAllFormations(Connection connection) throws SQLException
	{
		List<Formation> formations= new ArrayList<>();
		String sql="SELECT id,code,name FROM formation";
		
		try(PreparedStatement statement= connection.prepareStatement(sql);
				ResultSet result=statement.executeQuery())
		{
			while(result.next())
			{
				Formation formation =new Formation(result.getObject("id",Integer.class),result.getString("code"),result.getString("name"));
				formations.add(Formation);
			}
		}
		 return formations;
	}
	
	@Override
	public List<Mention> findAllMentions(Connection connection) throws SQLException 
	{

	    List<Mention> mentions = new ArrayList<>();

	    String sql = "SELECT id, formation_id, code, name FROM mention";

	    try (PreparedStatement statement = connection.prepareStatement(sql);
	         ResultSet result = statement.executeQuery()) 
	    {

	        while (result.next()) 
	        {
	        	
	        	Mention mention = new Mention(result.getString("mention"), result.getObject("id", Integer.class), result.getObject("formation_id", Integer.class), result.getString("code"), result.getString("name"));
	            mentions.add(mention);
	        }
	    }

	    return mentions;
	}
	
	@Override
	public List<Parcours> findAllParcours(Connection connection) throws SQLException 
	{

	    List<Parcours> parcours = new ArrayList<>();

	    String sql = "SELECT id, mention_id, code, name FROM parcours";

	    try (PreparedStatement statement = connection.prepareStatement(sql);
	         ResultSet result = statement.executeQuery())
	    {

	        while (result.next()) 
	        {

	            Parcours parcour = new Parcours(result.getObject("id", Integer.class), result.getObject("mention_id", Integer.class), result.getString("code"), result.getString("name"));

	            parcours.add(parcour);
	        }
	    }

	    return parcours;
	}
	 
}
