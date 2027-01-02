package seguridad;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

/** Derivación de contraseñas con PBKDF2-HMAC-SHA256, sal aleatoria por cuenta. */
public final class Contrasenas {
    private static final int ITERACIONES = 600_000;
    private static final int SAL_BYTES = 16;
    private static final int HASH_BYTES = 32;
    private static final String VERSION = "pbkdf2-sha256-v1";
    private static final SecureRandom RANDOM = new SecureRandom();

    private Contrasenas() {}

    public static String generar(char[] contrasena) {
        if (contrasena == null || contrasena.length == 0 || contrasena.length > 1024) {
            throw new IllegalArgumentException("Longitud de contraseña no válida.");
        }
        byte[] sal = new byte[SAL_BYTES];
        RANDOM.nextBytes(sal);
        byte[] hash = derivar(contrasena, sal);
        try {
            return VERSION + "$" + ITERACIONES + "$" + Base64.getEncoder().encodeToString(sal)
                    + "$" + Base64.getEncoder().encodeToString(hash);
        } finally {
            Arrays.fill(hash, (byte) 0);
        }
    }

    public static boolean verificar(char[] contrasena, String almacenado) {
        if (contrasena == null || contrasena.length == 0 || contrasena.length > 1024
                || almacenado == null || almacenado.length() > 200) return false;
        try {
            String[] partes = almacenado.split("\\$", -1);
            if (partes.length != 4 || !VERSION.equals(partes[0])
                    || !Integer.toString(ITERACIONES).equals(partes[1])) return false;
            byte[] sal = Base64.getDecoder().decode(partes[2]);
            byte[] esperado = Base64.getDecoder().decode(partes[3]);
            if (sal.length != SAL_BYTES || esperado.length != HASH_BYTES) return false;
            byte[] calculado = derivar(contrasena, sal);
            try {
                return MessageDigest.isEqual(esperado, calculado);
            } finally {
                Arrays.fill(esperado, (byte) 0);
                Arrays.fill(calculado, (byte) 0);
            }
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] derivar(char[] contrasena, byte[] sal) {
        PBEKeySpec spec = new PBEKeySpec(contrasena, sal, ITERACIONES, HASH_BYTES * 8);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No está disponible PBKDF2-HMAC-SHA256.", e);
        } finally {
            spec.clearPassword();
        }
    }
}
