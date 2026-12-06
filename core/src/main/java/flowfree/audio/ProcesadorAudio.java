package flowfree.audio;

public interface ProcesadorAudio {

    void ejecutar(ComandoAudio comando);

    void tick(long dtMs);

    default boolean validarComando(ComandoAudio comando) {

        return comando != null && comando.esValido();
    }

    default boolean procesarComando(ComandoAudio comando) {

        if (!validarComando(comando)) {
            return false;
        }

        ejecutar(comando);

        return true;
    }

    default void actualizarTiempo(long dtMs) {

        long tiempo = normalizarTiempo(dtMs);

        if (tiempo > 0) {
            tick(tiempo);
        }
    }

    default boolean procesarCiclo(
            ComandoAudio comando, long dtMs) {

        boolean procesado = false;

        if (comando != null) {

            try {

                procesado = procesarComando(comando);

            } catch (RuntimeException e) {

                manejarError(e);
            }
        }

        try {

            actualizarTiempo(dtMs);

        } catch (RuntimeException e) {

            manejarError(e);
        }

        return procesado;
    }

    default void manejarError(RuntimeException e) {

        System.err.println(
                "[Audio] Error de procesamiento: "
                + e.getMessage());
    }

    static long normalizarTiempo(long dtMs) {

        return Math.max(0L, dtMs);
    }
}
