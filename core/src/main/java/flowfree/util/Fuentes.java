package flowfree.util;

// Escala de los bitmaps de texto: se generan al triple y se dibujan a un tercio.
public final class Fuentes {
    public static final float ESCALA_HD = 3f;

    private Fuentes() {}

    /** Convierte un tamano logico al factor que espera Label.setFontScale. */
    public static float escala(float tamanoLogico) {
        return tamanoLogico / ESCALA_HD;
    }
}
