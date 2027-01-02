package seguridad;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ContrasenasTest {
    @Test
    void verificaSinGuardarTextoPlano() {
        char[] clave = "clave-exclusivamente-de-prueba".toCharArray();
        String hash = Contrasenas.generar(clave);
        assertFalse(hash.contains(new String(clave)));
        assertTrue(Contrasenas.verificar(clave, hash));
        assertFalse(Contrasenas.verificar("incorrecta".toCharArray(), hash));
    }

    @Test
    void mismaClaveTieneSalesDistintas() {
        char[] clave = "otra-clave-de-prueba".toCharArray();
        String a = Contrasenas.generar(clave);
        String b = Contrasenas.generar(clave);
        assertNotEquals(a, b);
        assertTrue(Contrasenas.verificar(clave, a));
        assertTrue(Contrasenas.verificar(clave, b));
    }

    @Test
    void rechazaHashesInvalidosYContraseñasVacias() {
        char[] clave = "prueba".toCharArray();
        assertFalse(Contrasenas.verificar(clave, null));
        assertFalse(Contrasenas.verificar(clave, "texto plano"));
        assertFalse(Contrasenas.verificar(clave, "pbkdf2-sha256-v1$999999999$AAAA$AAAA"));
        assertFalse(Contrasenas.verificar(clave, "pbkdf2-sha256-v1$600000$%%%%$%%%%"));
        assertThrows(IllegalArgumentException.class, () -> Contrasenas.generar(new char[0]));
        assertThrows(IllegalArgumentException.class, () -> Contrasenas.generar(new char[1025]));
    }
}
