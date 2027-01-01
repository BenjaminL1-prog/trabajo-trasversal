import conexion.ConexionBD;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import vista.VentanaLogin;
import java.sql.Connection;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {
        try (Connection conexion = ConexionBD.obtenerConexion();
             var sentencia = conexion.prepareStatement("SELECT password_hash FROM usuarios LIMIT 0");
             var resultado = sentencia.executeQuery()) {
            // Comprobar configuración y esquema de autenticación.
        } catch (SQLException e) {
            String mensaje = "No se pudo conectar a la base de datos de Biblioteca Escolar. "
                    + "Revise la configuración JDBC y ejecute database/schema.sql en una instalación nueva.";
            System.err.println(mensaje);
            if (!java.awt.GraphicsEnvironment.isHeadless()) {
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null, mensaje));
            }
            return;
        }
        SwingUtilities.invokeLater(() -> new VentanaLogin().setVisible(true));
    }
}
