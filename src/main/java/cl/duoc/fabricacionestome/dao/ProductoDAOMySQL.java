package cl.duoc.fabricacionestome.dao;

import cl.duoc.fabricacionestome.conexion.ConexionBD;
import cl.duoc.fabricacionestome.model.Producto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAOMySQL implements ProductoDAO {
    @Override
    public List<Producto> obtenerTodos() throws PersistenciaException {
        String sql = "SELECT id_producto, nombre, kg_por_unidad, precio_unitario "
                   + "FROM producto "
                   + "ORDER BY nombre";

        List<Producto> productos = new ArrayList<>();
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                productos.add(new Producto(
                        rs.getInt("id_producto"),
                        rs.getString("nombre"),
                        rs.getDouble("kg_por_unidad"),
                        rs.getInt("precio_unitario")
                ));
            }
            return productos;
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No fue posible consultar los productos: " + e.getMessage());
        }
    }
}
