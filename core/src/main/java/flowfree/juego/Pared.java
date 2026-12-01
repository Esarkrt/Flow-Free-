package flowfree.juego;

/** Pared fina entre dos casillas vecinas. */
public class Pared extends ElementoJuego {
    private final int f1, c1, f2, c2;

    public Pared(int f1, int c1, int f2, int c2) {
        super(5);
        this.f1 = f1;
        this.c1 = c1;
        this.f2 = f2;
        this.c2 = c2;
    }

    @Override
    public void dibujar(Dibujante d, Geometria g) {
        if (f1 == f2) {                                   // casillas en la misma fila: la pared es vertical
            float x = g.x0 + Math.max(c1, c2) * g.cs;
            float yb = g.y0 + (g.n - 1 - f1) * g.cs;
            d.linea(x, yb, x, yb + g.cs, 5f, Colores.PARED);
        } else {                                          // misma columna: pared horizontal
            float y = g.y0 + (g.n - Math.max(f1, f2)) * g.cs;
            float xl = g.x0 + c1 * g.cs;
            d.linea(xl, y, xl + g.cs, y, 5f, Colores.PARED);
        }
    }

    @Override
    public String getNombre() { return "Pared"; }
}
