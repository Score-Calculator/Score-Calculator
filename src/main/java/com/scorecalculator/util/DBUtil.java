package com.scorecalculator.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBUtil
{
    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private static String lire(String nom, String parDefaut) {
        String valeur = System.getenv(nom);
        if (valeur != null && !valeur.isEmpty()) {
            return valeur;
        }
        if (parDefaut != null) {
            return parDefaut;
        }
        throw new IllegalStateException("Variable d'environnement manquante : " + nom);
    }

    public static Connection getConnection() throws SQLException {
        String url = lire("DB_URL", "jdbc:postgresql://localhost:5432/Main");
        String user = lire("DB_USER", null);
        String password = lire("DB_PASSWORD", null);
        return DriverManager.getConnection(url, user, password);
    }
}
