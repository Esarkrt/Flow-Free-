
package flowfree.audio;


public final class Pistas {

    
    public static final String[] ELEGIBLES = {
        "Menu1",
        "Menu2",
        "Menu3",
        "Menu4",
        "Menu5",
        "Menu6"
    };

    private Pistas() {
    }

    public static String deNivel(int nivel) {
        return "nivel_" + nivel;
    }

    public static String claveNombre(String id) {
        return "pista." + id;
    }

    public static String desplazar(String id, int delta) {
        int i = 0;

        for (int k = 0; k < ELEGIBLES.length; k++) {
            if (ELEGIBLES[k].equals(id)) {
                i = k;
                break;
            }
        }

        return ELEGIBLES[
            ((i + delta) % ELEGIBLES.length + ELEGIBLES.length)
            % ELEGIBLES.length
        ];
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
