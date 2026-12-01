package flowfree.juego;

/** Paleta del juego. Cada color de pareja se identifica con una letra (R, A, V, M, N, C, B, G, P, Y). */
public final class Colores {
    public static final int NEGRO = rgba(0, 0, 0, 255);
    public static final int CUADRICULA = rgba(36, 56, 36, 255);
    public static final int PARED = rgba(171, 240, 150, 255);
    public static final int MURO = rgba(71, 74, 82, 255);
    public static final int OBSTACULO_FONDO = rgba(92, 64, 41, 255);
    public static final int OBSTACULO_ARO = rgba(255, 209, 110, 255);

    private Colores() {}

    public static int rgba(int r, int g, int b, int a) { return (r << 24) | (g << 16) | (b << 8) | a; }

    public static int conAlfa(int rgba, float alfa) {
        int a = Math.max(0, Math.min(255, Math.round(alfa * 255f)));
        return (rgba & 0xFFFFFF00) | a;
    }

    public static int de(char letra) {
        switch (letra) {
            case 'R': return rgba(232, 77, 61, 255);
            case 'A': return rgba(51, 153, 219, 255);
            case 'V': return rgba(46, 204, 112, 255);
            case 'M': return rgba(156, 89, 181, 255);
            case 'N': return rgba(230, 125, 33, 255);
            case 'C': return rgba(26, 214, 222, 255);
            case 'B': return rgba(245, 245, 245, 255);
            case 'G': return rgba(150, 150, 150, 255);
            case 'P': return rgba(237, 99, 171, 255);
            default:  return rgba(240, 209, 41, 255);      // 'Y'
        }
    }
}
