package flowfree.audio;

/**
 * Identificadores de las pistas de musica.
 */
public final class Pistas {

    /**
     * Las pistas que el usuario puede elegir para el menu y para el mapa (mín. 6).
     */
    public static final String[] ELEGIBLES = {"mgs_1", "mgs_2", "mgs_3", "mgs_4", "mgs_5", "pista_7"};

    private Pistas() {
    }

    /**
     * Cada nivel tiene su propia pista, distinta de las demas y de las del
     * menu.
     */
    public static String deNivel(int nivel) {
        return "nivel_" + nivel;
    }

    public static String claveNombre(String id) {
        return "pista." + id;
    }

    /**
     * La pista que esta 'delta' lugares despues (circular). Si no existe,
     * devuelve la primera.
     */
    public static String desplazar(String id, int delta) {
        int i = 0;
        for (int k = 0; k < ELEGIBLES.length; k++) {
            if (ELEGIBLES[k].equals(id)) {
                i = k;
            }
        }
        return ELEGIBLES[((i + delta) % ELEGIBLES.length + ELEGIBLES.length) % ELEGIBLES.length];
    }

    public static boolean esValida(String id) {
        for (String p : ELEGIBLES) {
            if (p.equals(id)) {
                return true;
            }
        }
        return false;
    }
}
