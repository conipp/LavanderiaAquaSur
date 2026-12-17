package org.example.et_lavanderia_aquasur_moralespavon.dao;

import java.io.IOException;
import org.example.et_lavanderia_aquasur_moralespavon.config.Conexion;
import org.example.et_lavanderia_aquasur_moralespavon.model.*;

import java.io.IOException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class OrdenDAO implements ICrudeable<Orden> {
    private static final String INSERT_ORDEN = "INSERT INTO ordenes (codigo, rut_cliente, fecha_ingreso, tipo_servicio, modalidad, estado) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String INSERT_PESO = "INSERT INTO detalle_lavado_peso (codigo_orden, peso) VALUES (?, ?)";
    private static final String INSERT_SECO = "INSERT INTO detalle_lavado_seco (codigo_orden, categoria, cantidad) VALUES (?, ?, ?)";

    @Override
    public void create(Orden orden) throws SQLException {
        Servicio servicio = orden.getServicio();
        String tipo = obtenerTipo(servicio);

        try (Connection conexion = Conexion.conectar()) {
            conexion.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conexion.prepareStatement(INSERT_ORDEN)) {
                    ps.setString(1, orden.getCodigo());
                    ps.setString(2, orden.getCliente().getRut());
                    ps.setDate(3, Date.valueOf(orden.getFechaIngreso()));
                    ps.setString(4, tipo);
                    ps.setString(5, servicio.getModalidad().name());
                    ps.setString(6, orden.getEstado().name());
                    ps.executeUpdate();
                }
                insertarDetalle(conexion, orden);
                conexion.commit();
            } catch (SQLException | RuntimeException e) {
                conexion.rollback();
                throw e;
            } finally {
                conexion.setAutoCommit(true);
            }
        }
    }

    private static final String SELECT_ORDENES =
            "SELECT o.codigo, o.fecha_ingreso, o.tipo_servicio, o.modalidad, o.estado, " +
                    "c.rut, c.nombres, c.apellidos, c.telefono, c.correo, dp.peso, ds.categoria, ds.cantidad " +
                    "FROM ordenes o INNER JOIN clientes c ON o.rut_cliente = c.rut " +
                    "LEFT JOIN detalle_lavado_peso dp ON o.codigo = dp.codigo_orden " +
                    "LEFT JOIN detalle_lavado_seco ds ON o.codigo = ds.codigo_orden ";

    @Override
    public List<Orden> readAll() throws IOException, SQLException {
        List<Orden> lista = new ArrayList<>();
        String sql = SELECT_ORDENES + "ORDER BY o.fecha_ingreso DESC, o.codigo";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearOrden(rs));
            }
        }
        return lista;
    }

    @Override
    public Orden readById(String codigo) throws SQLException {
        String sql = SELECT_ORDENES + "WHERE o.codigo = ?";
        try (Connection conexion = Conexion.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapearOrden(rs) : null;
            }
        }
    }

    public boolean existenOrdenesDeCliente(String rut) throws SQLException {
        String sql = "SELECT COUNT(*) FROM ordenes WHERE rut_cliente = ?";
        try (Connection conexion = Conexion.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private Orden mapearOrden(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(rs.getString("rut"), rs.getString("nombres"),
                rs.getString("apellidos"), rs.getString("telefono"), rs.getString("correo"));
        ModalidadAtencion modalidad = ModalidadAtencion.valueOf(rs.getString("modalidad"));
        EstadoOrden estado = EstadoOrden.valueOf(rs.getString("estado"));
        String tipo = rs.getString("tipo_servicio");
        Servicio servicio;

        if ("PESO".equals(tipo)) {
            double peso = rs.getDouble("peso");
            if (rs.wasNull()) throw new SQLException("La orden " + rs.getString("codigo") + " no tiene detalle de lavado por peso.");
            servicio = new LavadoPeso(modalidad, peso);
        } else if ("SECO".equals(tipo)) {
            String categoriaTexto = rs.getString("categoria");
            int cantidad = rs.getInt("cantidad");
            if (categoriaTexto == null || rs.wasNull()) throw new SQLException("La orden " + rs.getString("codigo") + " no tiene detalle de lavado en seco.");
            servicio = new LavadoSeco(modalidad, CategoriaPrenda.valueOf(categoriaTexto), cantidad);
        } else {
            throw new SQLException("Tipo de servicio desconocido en la base de datos: " + tipo);
        }

        return new Orden(rs.getString("codigo"), cliente, rs.getDate("fecha_ingreso").toLocalDate(), servicio, estado);
    }

    @Override
    public void update(Orden orden) throws SQLException {
        String tipo = obtenerTipo(orden.getServicio());
        String sqlOrden = "UPDATE ordenes SET modalidad = ?, estado = ? WHERE codigo = ? AND estado = 'PENDIENTE' AND tipo_servicio = ?";
        String sqlPeso = "UPDATE detalle_lavado_peso SET peso = ? WHERE codigo_orden = ?";
        String sqlSeco = "UPDATE detalle_lavado_seco SET categoria = ?, cantidad = ? WHERE codigo_orden = ?";

        try (Connection conexion = Conexion.conectar()) {
            conexion.setAutoCommit(false);
            try {
                int filas;
                try (PreparedStatement ps = conexion.prepareStatement(sqlOrden)) {
                    ps.setString(1, orden.getServicio().getModalidad().name());
                    ps.setString(2, orden.getEstado().name());
                    ps.setString(3, orden.getCodigo());
                    ps.setString(4, tipo);
                    filas = ps.executeUpdate();
                }
                if (filas == 0) throw new SQLException("No se pudo actualizar la orden: no existe, ya fue entregada o el tipo de servicio no coincide.");

                int detalleActualizado;
                if (orden.getServicio() instanceof LavadoPeso peso) {
                    try (PreparedStatement ps = conexion.prepareStatement(sqlPeso)) {
                        ps.setDouble(1, peso.getPeso());
                        ps.setString(2, orden.getCodigo());
                        detalleActualizado = ps.executeUpdate();
                    }
                } else if (orden.getServicio() instanceof LavadoSeco seco) {
                    try (PreparedStatement ps = conexion.prepareStatement(sqlSeco)) {
                        ps.setString(1, seco.getCategoria().name());
                        ps.setInt(2, seco.getCantidad());
                        ps.setString(3, orden.getCodigo());
                        detalleActualizado = ps.executeUpdate();
                    }
                } else {
                    throw new IllegalArgumentException("Tipo de servicio no soportado.");
                }
                if (detalleActualizado == 0) throw new SQLException("No se encontró el detalle del servicio para actualizar.");
                conexion.commit();
            } catch (SQLException | RuntimeException e) {
                conexion.rollback();
                throw e;
            } finally {
                conexion.setAutoCommit(true);
            }
        }
    }

    @Override
    public void delete(Orden orden) throws SQLException {
        orden.validarEliminable();
        String sql = "DELETE FROM ordenes WHERE codigo = ? AND estado = 'PENDIENTE'";
        try (Connection conexion = Conexion.conectar(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, orden.getCodigo());
            if (ps.executeUpdate() == 0) throw new SQLException("No se pudo eliminar la orden: puede que ya esté entregada o no exista.");
        }
    }

    private String obtenerTipo(Servicio servicio) {
        if (servicio instanceof LavadoPeso) return "PESO";
        if (servicio instanceof LavadoSeco) return "SECO";
        throw new IllegalArgumentException("Tipo de servicio no soportado.");
    }

    private void insertarDetalle(Connection conexion, Orden orden) throws SQLException {
        if (orden.getServicio() instanceof LavadoPeso peso) {
            try (PreparedStatement ps = conexion.prepareStatement(INSERT_PESO)) {
                ps.setString(1, orden.getCodigo());
                ps.setDouble(2, peso.getPeso());
                ps.executeUpdate();
            }
        } else if (orden.getServicio() instanceof LavadoSeco seco) {
            try (PreparedStatement ps = conexion.prepareStatement(INSERT_SECO)) {
                ps.setString(1, orden.getCodigo());
                ps.setString(2, seco.getCategoria().name());
                ps.setInt(3, seco.getCantidad());
                ps.executeUpdate();
            }
        }
    }
}

