package flowfree.persistencia;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Proteccion de contrasenas (PBKDF2 con sal aleatoria) y requisitos de la contrasena. */
public final class Seguridad {
    private static final int ITERACIONES = 20000;
    private static final SecureRandom RNG = new SecureRandom();

    private Seguridad() {}

    /** {longitud >= 8, mayuscula, minuscula, numero, simbolo} */
    public static boolean[] requisitos(String clave) {
        boolean[] r = new boolean[5];
        if (clave == null) return r;
        r[0] = clave.length() >= 8;
        for (int i = 0; i < clave.length(); i++) {
            char c = clave.charAt(i);
            if (Character.isUpperCase(c)) r[1] = true;
            else if (Character.isLowerCase(c)) r[2] = true;
            else if (Character.isDigit(c)) r[3] = true;
            else if (!Character.isLetterOrDigit(c) && !Character.isWhitespace(c)) r[4] = true;
        }
        return r;
    }

    public static boolean claveValida(String clave) {
        for (boolean b : requisitos(clave)) if (!b) return false;
        return true;
    }

    /** Comprueba que la sal y el hash de un perfil serializado sean hexadecimales validos. */
    public static boolean formatoValido(String salHex, String hashHex) {
        if (salHex == null || hashHex == null || salHex.length() % 2 != 0 || hashHex.length() != 64) return false;
        for (int i = 0; i < salHex.length(); i++) if (Character.digit(salHex.charAt(i), 16) < 0) return false;
        for (int i = 0; i < hashHex.length(); i++) if (Character.digit(hashHex.charAt(i), 16) < 0) return false;
        return true;
    }

    public static String nuevaSal() {
        byte[] s = new byte[16];
        RNG.nextBytes(s);
        return hex(s);
    }

    public static String hash(String clave, String salHex) {
        PBEKeySpec spec = new PBEKeySpec(clave.toCharArray(), deHex(salHex), ITERACIONES, 256);
        try {
            return hex(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded());
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No se pudo calcular el hash", e);
        } finally {
            spec.clearPassword();
        }
    }

    /** Comparacion en tiempo constante. */
    public static boolean verificar(String clave, String salHex, String hashEsperado) {
        if (clave == null || salHex == null || hashEsperado == null) return false;
        try {
            return MessageDigest.isEqual(hash(clave, salHex).getBytes(), hashEsperado.getBytes());
        } catch (IllegalArgumentException e) {
            // perfil.dat danado (sal no hexadecimal): es un error de archivo, no un fallo de la aplicacion
            System.err.println("[Seguridad] Sal invalida en el perfil: " + e);
            return false;
        }
    }

    private static String hex(byte[] b) {
        StringBuilder sb = new StringBuilder();
        for (byte x : b) sb.append(String.format("%02x", x));
        return sb.toString();
    }

    private static byte[] deHex(String s) {
        if (s == null || s.length() % 2 != 0) throw new IllegalArgumentException("Sal no hexadecimal");
        byte[] b = new byte[s.length() / 2];
        for (int i = 0; i < b.length; i++) {
            int alto = Character.digit(s.charAt(2 * i), 16);
            int bajo = Character.digit(s.charAt(2 * i + 1), 16);
            if (alto < 0 || bajo < 0) throw new IllegalArgumentException("Sal no hexadecimal");
            b[i] = (byte) ((alto << 4) | bajo);
        }
        return b;
    }
}
