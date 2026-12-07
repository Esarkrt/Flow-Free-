package flowfree.util;

public final class Fuentes {
    public static final float ESCALA_HD = 3f;

    private Fuentes() {}

    public static float escala(float tamanoLogico) {
        return tamanoLogico / ESCALA_HD;
    }
}
