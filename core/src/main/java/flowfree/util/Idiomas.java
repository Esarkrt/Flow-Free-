package flowfree.util;

import java.text.MessageFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Idioma activo (es / en). Los textos viven en la clase Textos: no se usan archivos de texto. */
public final class Idiomas {
    private static String codigo = "es";
    private static Map<String, String> actual = mapa(Textos.ES);

    private Idiomas() {}

    private static Map<String, String> mapa(String[][] pares) {
        Map<String, String> m = new HashMap<>();
        for (String[] p : pares) m.put(p[0], p[1]);
        return m;
    }

    /** Cambia el idioma: "es" o "en" (cualquier otro valor deja espanol). */
    public static void cargar(String cod) {
        codigo = "en".equals(cod) ? "en" : "es";
        actual = mapa("en".equals(codigo) ? Textos.EN : Textos.ES);
    }

    /** Texto de la clave; si no existe devuelve ??clave?? para que el error se note sin cerrar el juego. */
    public static String t(String clave) {
        String v = actual.get(clave);
        return v == null ? "??" + clave + "??" : v;
    }

    /** Texto con parametros {0}, {1}... */
    public static String t(String clave, Object... args) {
        String base = t(clave);
        try {
            return new MessageFormat(base, Locale.ROOT).format(args);
        } catch (IllegalArgumentException e) {
            return base;
        }
    }

    public static String getCodigo() { return codigo; }
}
