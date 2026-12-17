package org.example.et_lavanderia_aquasur_moralespavon.dao;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public interface ICrudeable<T> {
    void create(T t ) throws IOException, SQLException;
    List<T> readAll() throws IOException, SQLException;
    T readById(String id) throws SQLException;
    void update(T t) throws SQLException;
    void delete(T t) throws SQLException;
}
