package org.example.et_lavanderia_aquasur_moralespavon.dao;

import org.example.et_lavanderia_aquasur_moralespavon.config.Conexion;
import org.example.et_lavanderia_aquasur_moralespavon.model.Cliente;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO implements ICrudeable<Cliente> {
    @Override
    public void create(Cliente cliente) throws IOException, SQLException {
        String sql = "INSERT INTO clientes (rut, nombres, apellidos, telefono, correo) VALUES (?, ?, ?, ?, ?)";
        try (Connection conexion = Conexion.conectar(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombres());
            ps.setString(3, cliente.getApellidos());
            ps.setString(4, cliente.getTelefono());
            ps.setString(5, cliente.getCorreo());
            ps.executeUpdate();
        }
    }

    @Override
    public List<Cliente> readAll() throws IOException, SQLException {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT rut, nombres, apellidos, telefono, correo FROM clientes ORDER BY nombres, apellidos";
        try (Connection conexion = Conexion.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Cliente(rs.getString("rut"), rs.getString("nombres"),
                        rs.getString("apellidos"), rs.getString("telefono"), rs.getString("correo")));
            }
        }
        return lista;
    }

    @Override
    public Cliente readById(String rut) throws SQLException {
        String sql = "SELECT rut, nombres, apellidos, telefono, correo FROM clientes WHERE rut = ?";
        try (Connection conexion = Conexion.conectar(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return new Cliente(rs.getString("rut"), rs.getString("nombres"),
                        rs.getString("apellidos"), rs.getString("telefono"), rs.getString("correo"));
            }
        }
    }

    @Override
    public void update(Cliente cliente) throws SQLException {
        String sql = "UPDATE clientes SET nombres = ?, apellidos = ?, telefono = ?, correo = ? WHERE rut = ?";
        try (Connection conexion = Conexion.conectar(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, cliente.getNombres());
            ps.setString(2, cliente.getApellidos());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getCorreo());
            ps.setString(5, cliente.getRut());
            if (ps.executeUpdate() == 0) throw new SQLException("No se encontró el cliente que se intentó modificar.");
        }
    }

    @Override
    public void delete(Cliente cliente) throws SQLException {
        String sql = "DELETE FROM clientes WHERE rut = ?";
        try (Connection conexion = Conexion.conectar(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, cliente.getRut());
            if (ps.executeUpdate() == 0) throw new SQLException("No se encontró el cliente que se intentó eliminar.");
        }
    }
}
