package flowfree.juego;

/** Punto de color (extremo de una pareja). */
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
        d.circulo(g.cx(columna), g.cy(fila), g.cs * 0.32f, color);
    }

    @Override
    public String getNombre() { return "Punto"; }
}
