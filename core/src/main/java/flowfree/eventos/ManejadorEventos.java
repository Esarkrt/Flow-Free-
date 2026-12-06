package flowfree.eventos;

public interface ManejadorEventos {

    void procesar(EventoJuego evento);

    static boolean eventoValido(EventoJuego evento) {

        return evento != null && evento.esValido();
    }

    default boolean validarEvento(EventoJuego evento) {

        return eventoValido(evento);
    }

    default boolean procesarEvento(EventoJuego evento) {

        if (!validarEvento(evento)) {

            if (evento != null) {
                manejarEventoInvalido(evento);
            }

            return false;
        }

        try {

            procesar(evento);

            return true;

        } catch (RuntimeException ex) {

            manejarError(evento, ex);

            return false;
        }
    }

    default void manejarEventoInvalido(EventoJuego evento) {

        System.err.println(
                "[Logica] Evento invalido: " + evento);
    }

    default void manejarError(
            EventoJuego evento, RuntimeException ex) {

        System.err.println(
                "[Logica] Error procesando "
                + evento + ": " + ex);
    }
}
