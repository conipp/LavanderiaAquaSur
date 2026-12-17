package org.example.et_lavanderia_aquasur_moralespavon.repository;

import org.example.et_lavanderia_aquasur_moralespavon.dao.ICrudeable;
import org.example.et_lavanderia_aquasur_moralespavon.dao.OrdenDAO;
import org.example.et_lavanderia_aquasur_moralespavon.model.Orden;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class OrdenRepository {
    private final ICrudeable<Orden> ordenDAO;

    public OrdenRepository() {
        this.ordenDAO = new OrdenDAO();
    }

    public List<Orden> listarTodas() throws IOException, SQLException {
        return ordenDAO.readAll();
    }

    public void registrar(Orden orden) throws SQLException, IOException {
        if (ordenDAO.readById(orden.getCodigo()) != null) {
            throw new IllegalArgumentException("Ya existe una orden con el código " + orden.getCodigo());
        }
        ordenDAO.create(orden);
    }

    public void actualizar(Orden orden) throws SQLException {
        ordenDAO.update(orden);
    }

    public void eliminar(Orden orden) throws SQLException {
        orden.validarEliminable();
        ordenDAO.delete(orden);
    }
}

