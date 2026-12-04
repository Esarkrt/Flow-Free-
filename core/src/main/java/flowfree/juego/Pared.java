package flowfree.juego;

/**
 * Pared fina entre dos casillas vecinas. Estilo laberinto con sombra y extremos
 * redondeados.
 */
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
        float x1, y1, x2, y2;
        if (f1 == f2) {                                   // casillas en la misma fila: la pared es vertical
            float x = g.x0 + Math.max(c1, c2) * g.cs;
            float yb = g.y0 + (g.n - 1 - f1) * g.cs;
            x1 = x;
            y1 = yb;
            x2 = x;
            y2 = yb + g.cs;
        } else {                                          // misma columna: pared horizontal
            float y = g.y0 + (g.n - Math.max(f1, f2)) * g.cs;
            float xl = g.x0 + c1 * g.cs;
            x1 = xl;
            y1 = y;
            x2 = xl + g.cs;
            y2 = y;
        }

        int sombra = Colores.conAlfa(Colores.NEGRO, 0.40f);
        float grosor = 5f;

        // sombra / contorno
        d.linea(x1, y1, x2, y2, grosor + 2.5f, sombra);
        d.circulo(x1, y1, grosor / 2f + 1.2f, sombra);
        d.circulo(x2, y2, grosor / 2f + 1.2f, sombra);

        // cuerpo verde
        d.linea(x1, y1, x2, y2, grosor, Colores.PARED);
        d.circulo(x1, y1, grosor / 2f, Colores.PARED);
        d.circulo(x2, y2, grosor / 2f, Colores.PARED);
    }

    @Override
    public String getNombre() {
        return "Pared";
    }
}
