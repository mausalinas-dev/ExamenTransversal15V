package cl.duoc.fabricacionestome.dao;

import cl.duoc.fabricacionestome.conexion.ConexionBD;
import cl.duoc.fabricacionestome.model.Cliente;
import cl.duoc.fabricacionestome.model.Producto;
import cl.duoc.fabricacionestome.model.Venta;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class VentaDAOMySQL implements VentaDAO {
    private static final String SQL_GUARDAR_CLIENTE =
            "INSERT INTO cliente (rut, nombre) VALUES (?, ?) "
          + "ON DUPLICATE KEY UPDATE nombre = ?";

    @Override
    public List<Venta> obtenerTodos() throws PersistenciaException {
        String sql = "SELECT v.id, v.fecha, v.cantidad, v.valor_unitario, v.medio_pago, v.con_factura, "
                   + "p.id_producto, p.nombre AS nombre_producto, p.kg_por_unidad, p.precio_unitario, "
                   + "c.rut, c.nombre AS nombre_cliente "
                   + "FROM venta v "
                   + "INNER JOIN producto p ON v.id_producto = p.id_producto "
                   + "INNER JOIN cliente c ON v.rut_cliente = c.rut "
                   + "ORDER BY v.fecha DESC, v.id DESC";

        List<Venta> ventas = new ArrayList<>();
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Producto producto = new Producto(
                        rs.getInt("id_producto"),
                        rs.getString("nombre_producto"),
                        rs.getDouble("kg_por_unidad"),
                        rs.getInt("precio_unitario")
                );
                Cliente cliente = new Cliente(rs.getString("rut"), rs.getString("nombre_cliente"));
                Venta venta = new Venta(
                        producto,
                        cliente,
                        rs.getDate("fecha").toLocalDate(),
                        rs.getInt("cantidad"),
                        rs.getInt("valor_unitario"),
                        rs.getString("medio_pago"),
                        rs.getBoolean("con_factura")
                );
                venta.setId(rs.getInt("id"));
                ventas.add(venta);
            }
            return ventas;
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No fue posible consultar las ventas: " + e.getMessage());
        }
    }

    @Override
    public void insertar(Venta venta) throws PersistenciaException {
        String sql = "INSERT INTO venta (id_producto, rut_cliente, fecha, cantidad, valor_unitario, medio_pago, con_factura) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement psCliente = cn.prepareStatement(SQL_GUARDAR_CLIENTE);
             PreparedStatement ps = cn.prepareStatement(sql)) {
            guardarCliente(psCliente, venta.getCliente());

            ps.setInt(1, venta.getProducto().getId());
            ps.setString(2, venta.getCliente().getRut());
            ps.setDate(3, Date.valueOf(venta.getFecha()));
            ps.setInt(4, venta.getCantidad());
            ps.setInt(5, venta.getValorUnitario());
            ps.setString(6, venta.getMedioPago());
            ps.setBoolean(7, venta.isFactura());

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se pudo registrar la venta.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar la venta: " + e.getMessage());
        }
    }

    @Override
    public void actualizar(Venta venta) throws PersistenciaException {
        String sql = "UPDATE venta SET id_producto = ?, rut_cliente = ?, fecha = ?, cantidad = ?, "
                   + "valor_unitario = ?, medio_pago = ?, con_factura = ? "
                   + "WHERE id = ?";

        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement psCliente = cn.prepareStatement(SQL_GUARDAR_CLIENTE);
             PreparedStatement ps = cn.prepareStatement(sql)) {
            guardarCliente(psCliente, venta.getCliente());

            ps.setInt(1, venta.getProducto().getId());
            ps.setString(2, venta.getCliente().getRut());
            ps.setDate(3, Date.valueOf(venta.getFecha()));
            ps.setInt(4, venta.getCantidad());
            ps.setInt(5, venta.getValorUnitario());
            ps.setString(6, venta.getMedioPago());
            ps.setBoolean(7, venta.isFactura());
            ps.setInt(8, venta.getId());

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No existe una venta con id " + venta.getId() + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar la venta: " + e.getMessage());
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM venta WHERE id = ?";

        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No existe una venta con id " + id + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar la venta: " + e.getMessage());
        }
    }

    private void guardarCliente(PreparedStatement ps, Cliente cliente) throws SQLException {
        ps.setString(1, cliente.getRut());
        ps.setString(2, cliente.getNombre());
        ps.setString(3, cliente.getNombre());
        ps.executeUpdate();
    }
}
