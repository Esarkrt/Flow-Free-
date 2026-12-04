package flowfree.juego;

/**
 * Casilla de muro: bloqueada del todo.
 */
public class Muro extends ElementoJuego {

    private final int fila, columna;

    public Muro(int fila, int columna) {
        super(1);
        this.fila = fila;
        this.columna = columna;
    }

    @Override
    public void dibujar(Dibujante d, Geometria g) {
        d.rect(g.x0 + columna * g.cs + 2f, g.y0 + (g.n - 1 - fila) * g.cs + 2f, g.cs - 4f, g.cs - 4f, Colores.MURO);
    }

    @Override
    public String getNombre() {
        return "Muro";
    }
}
