package dao;

import conexion.ConexionBD;
import modelo.Usuario;
import seguridad.Contrasenas;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UsuarioDAO {
    public Usuario iniciarSesion(String rut, char[] contrasena) {
        if (rut == null || rut.isBlank()) return null;
        String sql = "SELECT id, nombre, rut, correo, rol, password_hash FROM usuarios WHERE rut = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, rut.trim());
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next() && Contrasenas.verificar(contrasena, resultado.getString("password_hash"))) {
                    return new Usuario(resultado.getInt("id"), resultado.getString("nombre"),
                            resultado.getString("rut"), resultado.getString("correo"), resultado.getString("rol"));
                }
            }
        } catch (SQLException e) {
            System.err.println("No se pudo consultar el usuario: " + e.getSQLState());
        }
        return null;
    }
}
