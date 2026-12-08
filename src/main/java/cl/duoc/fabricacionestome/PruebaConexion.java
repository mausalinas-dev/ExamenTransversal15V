package cl.duoc.fabricacionestome;

import cl.duoc.fabricacionestome.conexion.ConexionBD;
import java.sql.Connection;
import java.sql.SQLException;

/** Ejecuta esta clase para comprobar que la conexión a MySQL funciona. */
public class PruebaConexion {

    public static void main(String[] args) {
        try (Connection conexion = ConexionBD.getConnection()) {
            System.out.println("Conexión Exitosa a MySQL");
        } catch (SQLException e) {
            System.out.println("Error de Conexión: " + e.getMessage());
        }
    }
}
