package flowfree.juego;

/**
 * Clase base ABSTRACTA de todo lo que se dibuja en el tablero (jerarquia de
 * elementos). El juego los trata a todos a traves de esta clase: POLIMORFISMO
 * (cada hijo se dibuja a su manera).
 */
public abstract class ElementoJuego {

    private final int capa;      // orden de dibujo: primero las capas bajas

    protected ElementoJuego(int capa) {
        this.capa = capa;
    }

    public int getCapa() {
        return capa;
    }

    public abstract void dibujar(Dibujante d, Geometria g);

    public abstract String getNombre();
}
