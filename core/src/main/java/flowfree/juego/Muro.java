
package flowfree.juego;

public class Muro extends ElementoJuego {

    private final int fila, columna;

    public Muro(int fila, int columna) {

        super(1);

        this.fila = fila;
        this.columna = columna;
    }

    @Override
    public void dibujar(Dibujante d, Geometria g) {

        d.rectanguloCelda(
                g,
                fila,
                columna,
                2f,
                Colores.MURO
        );
    }

    @Override
    public String getNombre() {
        return "Muro";
    }
}
