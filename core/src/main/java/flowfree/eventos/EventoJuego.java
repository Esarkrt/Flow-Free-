
package flowfree.eventos;


public final class EventoJuego {

    public enum Tipo {

        TRAZO_INICIO(true, true),
        TRAZO_MOVER(true, true),
        TRAZO_FIN(false, true),
        DESHACER(false, true),
        REINICIAR(false, true),
        TIEMPO_AGOTADO(false, false);

        private final boolean requiereCoordenadas;
        private final boolean accionJugador;

        private Tipo(boolean requiereCoordenadas,
                     boolean accionJugador) {

            this.requiereCoordenadas = requiereCoordenadas;
            this.accionJugador = accionJugador;
        }

        public boolean requiereCoordenadas() {
            return requiereCoordenadas;
        }

        public boolean esAccionJugador() {
            return accionJugador;
        }

        public boolean esEventoSistema() {
            return !accionJugador;
        }

        public boolean esEventoTrazo() {

            return this == TRAZO_INICIO
                    || this == TRAZO_MOVER
                    || this == TRAZO_FIN;
        }

        public boolean validarCoordenadas(
                int fila, int columna) {

            if (requiereCoordenadas()) {

                return fila >= 0 && columna >= 0;
            }

            return fila == -1 && columna == -1;
        }
    }

    public final Tipo tipo;
    public final int fila, columna;

    private EventoJuego(Tipo tipo, int fila, int columna) {

        if (tipo == null) {

            throw new IllegalArgumentException(
                    "El tipo de evento no puede ser nulo");
        }

        this.tipo = tipo;
        this.fila = fila;
        this.columna = columna;
    }

    public static EventoJuego trazoInicio(int f, int c) {

        return new EventoJuego(
                Tipo.TRAZO_INICIO, f, c);
    }

    public static EventoJuego trazoMover(int f, int c) {

        return new EventoJuego(
                Tipo.TRAZO_MOVER, f, c);
    }

    public static EventoJuego trazoFin() {

        return new EventoJuego(
                Tipo.TRAZO_FIN, -1, -1);
    }

    public static EventoJuego deshacer() {

        return new EventoJuego(
                Tipo.DESHACER, -1, -1);
    }

    public static EventoJuego reiniciar() {

        return new EventoJuego(
                Tipo.REINICIAR, -1, -1);
    }

    public static EventoJuego tiempoAgotado() {

        return new EventoJuego(
                Tipo.TIEMPO_AGOTADO, -1, -1);
    }

    public boolean esValido() {

        return tipo.validarCoordenadas(fila, columna);
    }

    public boolean tieneCoordenadas() {

        return tipo.requiereCoordenadas();
    }

    @Override
    public String toString() {

        String origen = tipo.esEventoSistema()
                ? "SISTEMA" : "JUGADOR";

        String categoria = tipo.esEventoTrazo()
                ? "TRAZO" : "CONTROL";

        if (tieneCoordenadas()) {

            return origen + ":" + categoria + ":"
                    + tipo + "(" + fila + ","
                    + columna + ")";
        }

        return origen + ":" + categoria + ":" + tipo;
    }
}
