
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

    public static boolean esValida(String id) {
        for (String p : ELEGIBLES) {
            if (p.equals(id)) {
                return true;
            }
        }

        return false;
    }
}
