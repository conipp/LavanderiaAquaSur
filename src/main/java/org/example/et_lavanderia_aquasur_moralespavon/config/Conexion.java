package org.example.et_lavanderia_aquasur_moralespavon.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {
    private static final String URL = System.getenv().getOrDefault(
            "AQUASUR_DB_URL",
            "jdbc:mysql://localhost:3306/prueba_aquasur?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Santiago"
    );
    private static final String USER = System.getenv().getOrDefault("AQUASUR_DB_USER", "root");
    private static final String PASSWORD = System.getenv().getOrDefault("AQUASUR_DB_PASSWORD", "");

    private Conexion() { }

    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
