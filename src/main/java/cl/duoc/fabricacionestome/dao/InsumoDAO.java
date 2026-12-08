package cl.duoc.fabricacionestome.dao;

import cl.duoc.fabricacionestome.model.Insumo;

import java.util.List;

public interface InsumoDAO {
    List<Insumo> obtenerTodos() throws PersistenciaException;

    void insertar(Insumo insumo) throws PersistenciaException;

    void actualizar(Insumo insumo) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}
