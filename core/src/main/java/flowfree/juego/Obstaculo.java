package flowfree.juego;

/**
 * Casilla trampa: no se llena y, si el trazo entra, se cancela y cuenta como
 * fallo.
 */
public class Obstaculo extends ElementoJuego {

    private final int fila, columna;

    public Obstaculo(int fila, int columna) {
        super(1);
        this.fila = fila;
        this.columna = columna;
    }

    @Override
    public void dibujar(Dibujante d, Geometria g) {
        float lado = g.cs - 4f;
        d.rect(g.x0 + columna * g.cs + 2f, g.y0 + (g.n - 1 - fila) * g.cs + 2f, lado, lado, Colores.OBSTACULO_FONDO);
        d.circulo(g.cx(columna), g.cy(fila), g.cs * 0.22f, Colores.OBSTACULO_ARO);
        d.circulo(g.cx(columna), g.cy(fila), g.cs * 0.12f, Colores.OBSTACULO_FONDO);
    }

    @Override
    public String getNombre() {
        return "Obstaculo";
    }
}
