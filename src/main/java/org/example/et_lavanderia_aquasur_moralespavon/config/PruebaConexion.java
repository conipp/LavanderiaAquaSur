package org.example.et_lavanderia_aquasur_moralespavon.config;

import java.sql.Connection;
import java.sql.SQLException;

public class PruebaConexion {
    public static void main(String[] args) {
        try (Connection conexion = Conexion.conectar()) {
            System.out.println("Conexión con MySQL establecida correctamente.");
            System.out.println("BASE DATOS: " + conexion.getCatalog());
        } catch (SQLException e) {
            System.out.println("No fue posible conectar con MySQL.");
            e.printStackTrace();
        }
    }
}
