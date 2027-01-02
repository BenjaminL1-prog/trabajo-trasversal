package seguridad;

import conexion.ConexionBD;
import java.io.Console;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Arrays;

/** Herramienta administrativa local de aprovisionamiento; no es parte del login. */
public final class CrearUsuario {
    private CrearUsuario() {}
    public static void main(String[] args) {
        Console consola = System.console();
        if (consola == null) {
            System.err.println("Ejecute esta herramienta desde un terminal interactivo.");
            return;
        }
        String nombre = consola.readLine("Nombre: ");
        String rut = consola.readLine("RUT o identificador de demostración: ");
        String correo = consola.readLine("Correo: ");
        String rol = consola.readLine("Rol (bibliotecario/estudiante): ");
        if (nombre == null || rut == null || correo == null || rol == null
                || nombre.isBlank() || rut.isBlank() || correo.isBlank()
                || !(rol.equals("bibliotecario") || rol.equals("estudiante"))) {
            System.err.println("Datos o rol no válidos.");
            return;
        }
        char[] clave = consola.readPassword("Contraseña (al menos 15 caracteres): ");
        char[] confirmacion = consola.readPassword("Confirmar contraseña: ");
        try {
            if (clave == null || clave.length < 15 || clave.length > 1024 || !Arrays.equals(clave, confirmacion)) {
                System.err.println("Las contraseñas no coinciden o su longitud no es válida.");
                return;
            }
            String hash = Contrasenas.generar(clave);
            try (Connection conexion = ConexionBD.obtenerConexion();
                 PreparedStatement stmt = conexion.prepareStatement(
                         "INSERT INTO usuarios (nombre, rut, correo, rol, password_hash) VALUES (?, ?, ?, ?, ?)")) {
                stmt.setString(1, nombre.trim());
                stmt.setString(2, rut.trim());
                stmt.setString(3, correo.trim());
                stmt.setString(4, rol);
                stmt.setString(5, hash);
                stmt.executeUpdate();
                System.out.println("Cuenta creada.");
            } catch (SQLException e) {
                System.err.println("No se pudo crear la cuenta: " + e.getSQLState());
            }
        } finally {
            if (clave != null) Arrays.fill(clave, '\0');
            if (confirmacion != null) Arrays.fill(confirmacion, '\0');
        }
    }
}
