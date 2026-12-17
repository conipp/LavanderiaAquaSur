package org.example.et_lavanderia_aquasur_moralespavon.repository;

import org.example.et_lavanderia_aquasur_moralespavon.dao.ClienteDAO;
import org.example.et_lavanderia_aquasur_moralespavon.dao.ICrudeable;
import org.example.et_lavanderia_aquasur_moralespavon.dao.OrdenDAO;
import org.example.et_lavanderia_aquasur_moralespavon.model.Cliente;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class ClienteRepository {
    private final ICrudeable<Cliente> clienteDAO;
    private final OrdenDAO ordenDAO;

    public ClienteRepository() {
        this.clienteDAO = new ClienteDAO();
        this.ordenDAO = new OrdenDAO();
    }

    public List<Cliente> listarTodos() throws IOException, SQLException {
        return clienteDAO.readAll();
    }

    public void registrar(Cliente cliente) throws IOException, SQLException {
        if (clienteDAO.readById(cliente.getRut()) != null) {
            throw new IllegalArgumentException("Ya existe un cliente con el RUT " + cliente.getRut());
        }
        clienteDAO.create(cliente);
    }

    public void actualizar(Cliente cliente) throws SQLException {
        clienteDAO.update(cliente);
    }

    public boolean tieneOrdenesAsociadas(String rut) throws SQLException {
        return ordenDAO.existenOrdenesDeCliente(rut);
    }

    public void eliminar(Cliente cliente) throws SQLException {
        if (tieneOrdenesAsociadas(cliente.getRut())) {
            throw new IllegalStateException(
                    "No se puede eliminar el cliente " + cliente.getRut() + " porque tiene órdenes asociadas.");
        }
        clienteDAO.delete(cliente);
    }
}
