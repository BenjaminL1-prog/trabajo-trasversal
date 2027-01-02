package conexion;

import org.junit.jupiter.api.Test;
import java.util.Map;
import java.sql.SQLException;
import static org.junit.jupiter.api.Assertions.*;

class ConexionBDTest {
    @Test
    void usaUrlLocalYNoExponeCredenciales() throws Exception {
        var config = ConexionBD.configuracion(Map.of("BIBLIOTECA_DB_USER", "demo",
                "BIBLIOTECA_DB_PASSWORD", "solo-prueba"));
        assertEquals("jdbc:mysql://localhost:3306/biblioteca_escolar", config.url());
        assertEquals("demo", config.usuario());
        assertFalse(config.toString().contains("solo-prueba"));
    }

    @Test
    void exigeCredenciales() {
        assertThrows(SQLException.class, () -> ConexionBD.configuracion(Map.of()));
        assertThrows(SQLException.class, () -> ConexionBD.configuracion(Map.of("BIBLIOTECA_DB_USER", "demo")));
    }

    @Test
    void noAceptaOtroProtocoloJdbc() {
        assertThrows(SQLException.class, () -> ConexionBD.configuracion(Map.of(
                "BIBLIOTECA_DB_URL", "jdbc:otro:db", "BIBLIOTECA_DB_USER", "demo",
                "BIBLIOTECA_DB_PASSWORD", "demo")));
    }
}
