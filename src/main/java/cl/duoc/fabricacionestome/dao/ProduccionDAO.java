package cl.duoc.fabricacionestome.dao;

import cl.duoc.fabricacionestome.model.Produccion;

import java.util.List;

public interface ProduccionDAO {
    List<Produccion> obtenerTodos() throws PersistenciaException;

    void insertar(Produccion produccion) throws PersistenciaException;

    void actualizar(Produccion produccion) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}
