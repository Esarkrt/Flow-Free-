package flowfree.juego;

/**
 * Punto de color (extremo de una pareja). Con halo, sombra y brillo tipo app
 * movil.
 */
public class Punto extends ElementoJuego {

    private final int fila, columna, color;

    public Punto(int fila, int columna, int color) {
        super(3);
        this.fila = fila;
        this.columna = columna;
        this.color = color;
    }

    @Override
    public void dibujar(Dibujante d, Geometria g) {
        float cx = g.cx(columna), cy = g.cy(fila);
        float r = g.cs * 0.30f;
        // halo exterior
        d.circulo(cx, cy, r * 1.50f, Colores.conAlfa(color, 0.14f));
        d.circulo(cx, cy, r * 1.20f, Colores.conAlfa(color, 0.22f));
        // sombra
        d.circulo(cx, cy - g.cs * 0.05f, r, Colores.conAlfa(Colores.NEGRO, 0.60f));
        // cuerpo
        d.circulo(cx, cy, r, color);
        // brillo
        d.circulo(cx - r * 0.30f, cy + r * 0.32f, r * 0.30f, Colores.rgba(255, 255, 255, 150));
    }

    @Override
    public String getNombre() {
        return "Punto";
    }
}
