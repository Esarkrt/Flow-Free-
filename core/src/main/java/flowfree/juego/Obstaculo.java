
package flowfree.juego;

public class Obstaculo extends ElementoJuego {

    private final int fila, columna;

    public Obstaculo(int fila, int columna) {

        super(1);

        this.fila = fila;
        this.columna = columna;
    }

    @Override
    public void dibujar(Dibujante d, Geometria g) {

        // Fondo del obstaculo
        d.rectanguloCelda(
                g,
                fila,
                columna,
                2f,
                Colores.OBSTACULO_FONDO
        );

        // Aro exterior
        d.circuloCelda(
                g,
                fila,
                columna,
                g.cs * 0.22f,
                Colores.OBSTACULO_ARO
        );

        // Circulo interior
        d.circuloCelda(
                g,
                fila,
                columna,
                g.cs * 0.12f,
                Colores.OBSTACULO_FONDO
        );
    }

    @Override
    public String getNombre() {
        return "Obstaculo";
    }
}
