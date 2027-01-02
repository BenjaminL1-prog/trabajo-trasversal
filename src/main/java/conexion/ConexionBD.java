package conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Map;

/** Una conexión por operación; cada DAO cierra su propia conexión. */
public final class ConexionBD {
    private ConexionBD() {}

    public static Connection obtenerConexion() throws SQLException {
        Configuracion config = configuracion(System.getenv());
        return DriverManager.getConnection(config.url(), config.usuario(), config.contrasena());
    }

    static Configuracion configuracion(Map<String, String> entorno) throws SQLException {
        String url = entorno.getOrDefault("BIBLIOTECA_DB_URL", "jdbc:mysql://localhost:3306/biblioteca_escolar");
        if (url.isBlank() || !url.startsWith("jdbc:mysql://")) {
            throw new SQLException("BIBLIOTECA_DB_URL debe ser una URL JDBC de MySQL.");
        }
        return new Configuracion(url, requerida(entorno, "BIBLIOTECA_DB_USER"),
                requerida(entorno, "BIBLIOTECA_DB_PASSWORD"));
    }

    private static String requerida(Map<String, String> entorno, String nombre) throws SQLException {
        String valor = entorno.get(nombre);
        if (valor == null || valor.isBlank()) throw new SQLException("Falta la variable " + nombre);
        return valor;
    }

    record Configuracion(String url, String usuario, String contrasena) {
        @Override public String toString() { return "Configuracion[credenciales ocultas]"; }
    }
}
