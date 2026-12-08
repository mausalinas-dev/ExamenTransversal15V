package cl.duoc.fabricacionestome.dao;

import cl.duoc.fabricacionestome.model.Producto;

import java.util.List;

public interface ProductoDAO {
    List<Producto> obtenerTodos() throws PersistenciaException;
}
