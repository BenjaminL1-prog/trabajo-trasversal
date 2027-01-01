package dao;

import conexion.ConexionBD;
import modelo.Estudiante;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EstudianteDAO {

    public List<Estudiante> listarEstudiantes() {
        List<Estudiante> estudiantes = new ArrayList<>();

        String sql = "SELECT id, nombre, rut, curso, correo "
                + "FROM estudiantes ORDER BY id";

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            try (PreparedStatement sentencia = conexion.prepareStatement(sql);
                 ResultSet resultado = sentencia.executeQuery()) {

                while (resultado.next()) {
                    Estudiante estudiante = new Estudiante(
                            resultado.getInt("id"),
                            resultado.getString("nombre"),
                            resultado.getString("rut"),
                            resultado.getString("curso"),
                            resultado.getString("correo")
                    );

                    estudiantes.add(estudiante);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al consultar los estudiantes.");
            System.err.println("SQLState: " + e.getSQLState());
        }

        return estudiantes;
    }

    public boolean registrarEstudiante(Estudiante estudiante) {
        String sql = "INSERT INTO estudiantes "
                + "(nombre, rut, curso, correo) VALUES (?, ?, ?, ?)";

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
                sentencia.setString(1, estudiante.getNombre().trim());
                sentencia.setString(2, estudiante.getRut().trim());
                sentencia.setString(3, estudiante.getCurso().trim());
                sentencia.setString(4, estudiante.getCorreo().trim());

                return sentencia.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error al registrar el estudiante.");
            System.err.println("SQLState: " + e.getSQLState());
            return false;
        }
    }

    public boolean actualizarEstudiante(Estudiante estudiante) {
        String sql = "UPDATE estudiantes SET nombre = ?, rut = ?, "
                + "curso = ?, correo = ? WHERE id = ?";

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
                sentencia.setString(1, estudiante.getNombre().trim());
                sentencia.setString(2, estudiante.getRut().trim());
                sentencia.setString(3, estudiante.getCurso().trim());
                sentencia.setString(4, estudiante.getCorreo().trim());
                sentencia.setInt(5, estudiante.getId());

                return sentencia.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error al actualizar el estudiante.");
            System.err.println("SQLState: " + e.getSQLState());
            return false;
        }
    }

    public boolean eliminarEstudiante(int id) {
        String sql = "DELETE FROM estudiantes WHERE id = ?";

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
                sentencia.setInt(1, id);
                return sentencia.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error al eliminar el estudiante.");
            System.err.println("SQLState: " + e.getSQLState());
            return false;
        }
    }
}
