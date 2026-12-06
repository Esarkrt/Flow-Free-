package flowfree.juego;


public class ElementoJuego {

    private final int capa;

    public ElementoJuego(int capa) {
        this.capa = capa;
    }

    public int getCapa() {
        return capa;
    }

    public void dibujar(Dibujante d, Geometria g) {
        
    }

    public String getNombre() {
        return "ElementoJuego";
    }
}
