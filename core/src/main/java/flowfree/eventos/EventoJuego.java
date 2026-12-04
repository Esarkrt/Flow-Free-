package flowfree.eventos;

/**
 * Un suceso del juego (accion del jugador o del sistema) que se encola para que
 * el hilo de logica lo procese en orden.
 */
public final class EventoJuego {

    public enum Tipo {
        TRAZO_INICIO, TRAZO_MOVER, TRAZO_FIN, DESHACER, REINICIAR, TIEMPO_AGOTADO
    }

    public final Tipo tipo;
    public final int fila, columna;

    private EventoJuego(Tipo tipo, int fila, int columna) {
        this.tipo = tipo;
        this.fila = fila;
        this.columna = columna;
    }

    public static EventoJuego trazoInicio(int f, int c) {
        return new EventoJuego(Tipo.TRAZO_INICIO, f, c);
    }

    public static EventoJuego trazoMover(int f, int c) {
        return new EventoJuego(Tipo.TRAZO_MOVER, f, c);
    }

    public static EventoJuego trazoFin() {
        return new EventoJuego(Tipo.TRAZO_FIN, -1, -1);
    }

    public static EventoJuego deshacer() {
        return new EventoJuego(Tipo.DESHACER, -1, -1);
    }

    public static EventoJuego reiniciar() {
        return new EventoJuego(Tipo.REINICIAR, -1, -1);
    }

    public static EventoJuego tiempoAgotado() {
        return new EventoJuego(Tipo.TIEMPO_AGOTADO, -1, -1);
    }

    @Override
    public String toString() {
        return tipo + "(" + fila + "," + columna + ")";
    }
}
