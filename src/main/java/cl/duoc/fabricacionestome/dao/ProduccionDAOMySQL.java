package cl.duoc.fabricacionestome.dao;

import cl.duoc.fabricacionestome.conexion.ConexionBD;
import cl.duoc.fabricacionestome.model.Produccion;
import cl.duoc.fabricacionestome.model.Producto;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProduccionDAOMySQL implements ProduccionDAO {
    @Override
    public List<Produccion> obtenerTodos() throws PersistenciaException {
        String sql = "SELECT pr.id, pr.fecha, pr.cantidad, pr.kilos_merma, "
                   + "p.id_producto, p.nombre, p.kg_por_unidad, p.precio_unitario "
                   + "FROM produccion pr "
                   + "INNER JOIN producto p ON pr.id_producto = p.id_producto "
                   + "ORDER BY pr.fecha DESC, pr.id DESC";

        List<Produccion> producciones = new ArrayList<>();
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Producto producto = new Producto(
                        rs.getInt("id_producto"),
                        rs.getString("nombre"),
                        rs.getDouble("kg_por_unidad"),
                        rs.getInt("precio_unitario")
                );
                Produccion produccion = new Produccion(
                        producto,
                        rs.getDate("fecha").toLocalDate(),
                        rs.getInt("cantidad"),
                        rs.getDouble("kilos_merma")
                );
                produccion.setId(rs.getInt("id"));
                producciones.add(produccion);
            }
            return producciones;
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No fue posible consultar la producción: " + e.getMessage());
        }
    }

    @Override
    public void insertar(Produccion produccion) throws PersistenciaException {
        String sql = "INSERT INTO produccion (id_producto, fecha, cantidad, kilos_merma) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, produccion.getProducto().getId());
            ps.setDate(2, Date.valueOf(produccion.getFecha()));
            ps.setInt(3, produccion.getCantidad());
            ps.setDouble(4, produccion.getKilosMerma());

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se pudo registrar la producción.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar la producción: " + e.getMessage());
        }
    }

    @Override
    public void actualizar(Produccion produccion) throws PersistenciaException {
        String sql = "UPDATE produccion SET id_producto = ?, fecha = ?, cantidad = ?, kilos_merma = ? "
                   + "WHERE id = ?";

        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, produccion.getProducto().getId());
            ps.setDate(2, Date.valueOf(produccion.getFecha()));
            ps.setInt(3, produccion.getCantidad());
            ps.setDouble(4, produccion.getKilosMerma());
            ps.setInt(5, produccion.getId());

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No existe un registro de producción con id " + produccion.getId() + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar la producción: " + e.getMessage());
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM produccion WHERE id = ?";

        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No existe un registro de producción con id " + id + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar la producción: " + e.getMessage());
        }
    }
}
