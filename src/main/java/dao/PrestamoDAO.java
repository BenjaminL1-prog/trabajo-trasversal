package dao;

import conexion.ConexionBD;
import modelo.Prestamo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PrestamoDAO {

    public List<Prestamo> listarPrestamos() {
        List<Prestamo> prestamos = new ArrayList<>();

        String sql = "SELECT id, id_estudiante, id_libro, "
                + "fecha_prestamo, fecha_devolucion, devuelto "
                + "FROM prestamos ORDER BY id";

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            try (PreparedStatement sentencia = conexion.prepareStatement(sql);
                 ResultSet resultado = sentencia.executeQuery()) {

                while (resultado.next()) {
                    prestamos.add(new Prestamo(
                            resultado.getInt("id"),
                            resultado.getInt("id_estudiante"),
                            resultado.getInt("id_libro"),
                            resultado.getDate("fecha_prestamo"),
                            resultado.getDate("fecha_devolucion"),
                            resultado.getBoolean("devuelto")
                    ));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al consultar los préstamos.");
            System.err.println("SQLState: " + e.getSQLState());
        }

        return prestamos;
    }

    public boolean registrarPrestamo(int idEstudiante, int idLibro) {
        String sqlStock = "SELECT stock FROM libros WHERE id = ? FOR UPDATE";
        String sqlInsertar = "INSERT INTO prestamos "
                + "(id_estudiante, id_libro, fecha_prestamo, "
                + "fecha_devolucion, devuelto) "
                + "VALUES (?, ?, CURRENT_DATE, NULL, FALSE)";
        String sqlActualizarStock =
                "UPDATE libros SET stock = stock - 1 WHERE id = ?";

        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);

            try {
                int stock;

                try (PreparedStatement sentencia =
                             conexion.prepareStatement(sqlStock)) {
                    sentencia.setInt(1, idLibro);

                    try (ResultSet resultado = sentencia.executeQuery()) {
                        if (!resultado.next()) {
                            conexion.rollback();
                            return false;
                        }

                        stock = resultado.getInt("stock");
                    }
                }

                if (stock <= 0) {
                    conexion.rollback();
                    return false;
                }

                try (PreparedStatement sentencia =
                             conexion.prepareStatement(sqlInsertar)) {
                    sentencia.setInt(1, idEstudiante);
                    sentencia.setInt(2, idLibro);
                    sentencia.executeUpdate();
                }

                try (PreparedStatement sentencia =
                             conexion.prepareStatement(sqlActualizarStock)) {
                    sentencia.setInt(1, idLibro);
                    sentencia.executeUpdate();
                }

                conexion.commit();
                return true;

            } catch (SQLException | RuntimeException e) {
                conexion.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.out.println("Error al registrar el préstamo.");
            System.err.println("SQLState: " + e.getSQLState());
            return false;
        }
    }

    public boolean registrarDevolucion(int idPrestamo) {
        String sqlBuscar = "SELECT id_libro, devuelto FROM prestamos "
                + "WHERE id = ? FOR UPDATE";
        String sqlDevolver = "UPDATE prestamos SET devuelto = TRUE, "
                + "fecha_devolucion = CURRENT_DATE WHERE id = ?";
        String sqlStock = "UPDATE libros SET stock = stock + 1 WHERE id = ?";

        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);

            try {
                int idLibro;
                boolean devuelto;

                try (PreparedStatement sentencia =
                             conexion.prepareStatement(sqlBuscar)) {
                    sentencia.setInt(1, idPrestamo);

                    try (ResultSet resultado = sentencia.executeQuery()) {
                        if (!resultado.next()) {
                            conexion.rollback();
                            return false;
                        }

                        idLibro = resultado.getInt("id_libro");
                        devuelto = resultado.getBoolean("devuelto");
                    }
                }

                if (devuelto) {
                    conexion.rollback();
                    return false;
                }

                try (PreparedStatement sentencia =
                             conexion.prepareStatement(sqlDevolver)) {
                    sentencia.setInt(1, idPrestamo);
                    sentencia.executeUpdate();
                }

                try (PreparedStatement sentencia =
                             conexion.prepareStatement(sqlStock)) {
                    sentencia.setInt(1, idLibro);
                    sentencia.executeUpdate();
                }

                conexion.commit();
                return true;

            } catch (SQLException | RuntimeException e) {
                conexion.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.out.println("Error al registrar la devolución.");
            System.err.println("SQLState: " + e.getSQLState());
            return false;
        }
    }
}
