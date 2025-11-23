package com.google.genai.Financas.BancoMySQL;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexao {
    private static final String URL = System.getenv("DB_URL") != null ?
        System.getenv("DB_URL") : "jdbc:mysql://localhost:3306/cadastro";
    private static final String USER = System.getenv("DB_USER") != null ?
        System.getenv("DB_USER") : "root";
    private static final String SENHA = System.getenv("DB_PASSWORD") != null ?
        System.getenv("DB_PASSWORD") : "Moises20@";

    public static Connection ConectaBanco() throws SQLException {
        return DriverManager.getConnection(URL, USER, SENHA);
    }
}


