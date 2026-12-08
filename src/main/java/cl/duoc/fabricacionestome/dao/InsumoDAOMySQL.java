package cl.duoc.fabricacionestome.dao;

import cl.duoc.fabricacionestome.conexion.ConexionBD;
import cl.duoc.fabricacionestome.model.Bobina;
import cl.duoc.fabricacionestome.model.Bolsa;
import cl.duoc.fabricacionestome.model.Insumo;
import cl.duoc.fabricacionestome.model.Tubete;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class InsumoDAOMySQL implements InsumoDAO {
    private static final int TIPO_BOBINA = 1;
    private static final int TIPO_BOLSA = 2;
    private static final int TIPO_TUBETE = 3;

    @Override
    public List<Insumo> obtenerTodos() throws PersistenciaException {
        String sql = "SELECT id, id_tipo, fecha_ingreso, descripcion, cantidad, kilos, sin_logo "
                   + "FROM insumo "
                   + "ORDER BY fecha_ingreso DESC, id DESC";

        List<Insumo> insumos = new ArrayList<>();
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int tipo = rs.getInt("id_tipo");
                Insumo insumo;
                if (tipo == TIPO_BOBINA) {
                    insumo = new Bobina(
                            rs.getDate("fecha_ingreso").toLocalDate(),
                            rs.getString("descripcion"),
                            rs.getInt("cantidad"),
                            rs.getDouble("kilos")
                    );
                } else if (tipo == TIPO_BOLSA) {
                    insumo = new Bolsa(
                            rs.getDate("fecha_ingreso").toLocalDate(),
                            rs.getString("descripcion"),
                            rs.getInt("cantidad"),
                            rs.getBoolean("sin_logo")
                    );
                } else if (tipo == TIPO_TUBETE) {
                    insumo = new Tubete(
                            rs.getDate("fecha_ingreso").toLocalDate(),
                            rs.getString("descripcion"),
                            rs.getInt("cantidad")
                    );
                } else {
                    throw new PersistenciaException("Tipo de insumo desconocido: " + tipo);
                }
                insumo.setId(rs.getInt("id"));
                insumos.add(insumo);
            }
            return insumos;
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No fue posible consultar los insumos: " + e.getMessage());
        }
    }

    @Override
    public void insertar(Insumo insumo) throws PersistenciaException {
        String sql = "INSERT INTO insumo (id_tipo, fecha_ingreso, descripcion, cantidad, kilos, sin_logo) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            cargarParametros(ps, insumo);

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se pudo registrar el insumo.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar el insumo: " + e.getMessage());
        }
    }

    @Override
    public void actualizar(Insumo insumo) throws PersistenciaException {
        String sql = "UPDATE insumo SET id_tipo = ?, fecha_ingreso = ?, descripcion = ?, cantidad = ?, "
                   + "kilos = ?, sin_logo = ? "
                   + "WHERE id = ?";

        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            cargarParametros(ps, insumo);
            ps.setInt(7, insumo.getId());

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No existe un insumo con id " + insumo.getId() + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar el insumo: " + e.getMessage());
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM insumo WHERE id = ?";

        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No existe un insumo con id " + id + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar el insumo: " + e.getMessage());
        }
    }

    private void cargarParametros(PreparedStatement ps, Insumo insumo) throws SQLException {
        ps.setDate(2, Date.valueOf(insumo.getFechaIngreso()));
        ps.setString(3, insumo.getDescripcion());
        ps.setInt(4, insumo.getCantidad());

        if (insumo instanceof Bobina bobina) {
            ps.setInt(1, TIPO_BOBINA);
            ps.setDouble(5, bobina.getKilos());
            ps.setNull(6, Types.BOOLEAN);
        } else if (insumo instanceof Bolsa bolsa) {
            ps.setInt(1, TIPO_BOLSA);
            ps.setNull(5, Types.DECIMAL);
            ps.setBoolean(6, bolsa.isSinLogo());
        } else {
            ps.setInt(1, TIPO_TUBETE);
            ps.setNull(5, Types.DECIMAL);
            ps.setNull(6, Types.BOOLEAN);
        }
    }
}
