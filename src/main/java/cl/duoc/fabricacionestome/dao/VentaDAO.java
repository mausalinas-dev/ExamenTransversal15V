package cl.duoc.fabricacionestome.dao;

import cl.duoc.fabricacionestome.model.Venta;

import java.util.List;

public interface VentaDAO {
    List<Venta> obtenerTodos() throws PersistenciaException;

    void insertar(Venta venta) throws PersistenciaException;

    void actualizar(Venta venta) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}
