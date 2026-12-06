package flowfree.juego;

/**
 * Paleta del juego (inspiración móvil moderna/neón).
 */
public final class Colores {

    public static final int NEGRO = rgba(8, 10, 22, 255);
    // tablero tipo app oscura con rejilla suave
    public static final int CUADRICULA = rgba(34, 40, 72, 255);
    public static final int PARED = rgba(140, 240, 190, 255);
    public static final int MURO = rgba(60, 64, 90, 255);
    public static final int OBSTACULO_FONDO = rgba(70, 52, 44, 255);
    public static final int OBSTACULO_ARO = rgba(255, 220, 120, 255);

    private Colores() {
    }

    public static int rgba(int r, int g, int b, int a) {
        return (r << 24) | (g << 16) | (b << 8) | a;
    }

    public static int conAlfa(int rgba, float alfa) {
        int a = Math.max(0, Math.min(255, Math.round(alfa * 255f)));
        return (rgba & 0xFFFFFF00) | a;
    }

    /**
     * Aclara un color acercandolo al blanco (f = 0..1).
     */
    public static int aclarar(int rgba, float f) {
        int r = (rgba >>> 24) & 0xFF, g = (rgba >>> 16) & 0xFF, b = (rgba >>> 8) & 0xFF, a = rgba & 0xFF;
        r = Math.min(255, Math.round(r + (255 - r) * f));
        g = Math.min(255, Math.round(g + (255 - g) * f));
        b = Math.min(255, Math.round(b + (255 - b) * f));
        return rgba(r, g, b, a);
    }

    /**
     * Mezcla lineal entre dos colores (t = 0 -> a, t = 1 -> b).
     */
    public static int mezclar(int a, int b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int ar = (a >>> 24) & 0xFF, ag = (a >>> 16) & 0xFF, ab = (a >>> 8) & 0xFF, aa = a & 0xFF;
        int br = (b >>> 24) & 0xFF, bg = (b >>> 16) & 0xFF, bb = (b >>> 8) & 0xFF, ba = b & 0xFF;
        return rgba(
                Math.round(ar + (br - ar) * t),
                Math.round(ag + (bg - ag) * t),
                Math.round(ab + (bb - ab) * t),
                Math.round(aa + (ba - aa) * t));
    }

    public static int de(char letra) {
        switch (letra) {
            case 'R':
                return rgba(255, 80, 95, 255);
            case 'A':
                return rgba(70, 170, 255, 255);
            case 'V':
                return rgba(80, 230, 140, 255);
            case 'M':
                return rgba(190, 110, 255, 255);
            case 'N':
                return rgba(255, 165, 70, 255);
            case 'C':
                return rgba(90, 235, 245, 255);
            case 'B':
                return rgba(245, 245, 250, 255);
            case 'G':
                return rgba(180, 185, 200, 255);
            case 'P':
                return rgba(255, 120, 200, 255);
            case 'L':
                return rgba(170, 255, 60, 255);
            case 'E':
                return rgba(120, 120, 255, 255);
            default:
                return rgba(255, 230, 90, 255);      // 'Y'
        }
    }
}
