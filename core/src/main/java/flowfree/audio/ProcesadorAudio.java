package flowfree.audio;

/**
 * Quien ejecuta realmente el audio (en el juego, GestorAudio con libGDX).
 */
public interface ProcesadorAudio {

    void ejecutar(ComandoAudio comando);

    /**
     * Se llama cada ~30 ms para avanzar los cambios graduales (fundidos de la
     * musica).
     */
    void tick(long dtMs);
}
