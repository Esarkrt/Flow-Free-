package flowfree.util;

import java.text.MessageFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public final class Idiomas {
    private static String codigo = "es";
    private static Map<String, String> actual = mapa(Textos.ES);

    private Idiomas() {}

    private static Map<String, String> mapa(String[][] pares) {
        Map<String, String> m = new HashMap<>();
        for (String[] p : pares) m.put(p[0], p[1]);
        return m;
    }

    public static void cargar(String cod) {
        codigo = "en".equals(cod) ? "en" : "es";
        actual = mapa("en".equals(codigo) ? Textos.EN : Textos.ES);
    }

    public static String t(String clave) {
        String v = actual.get(clave);
        return v == null ? "??" + clave + "??" : v;
    }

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
