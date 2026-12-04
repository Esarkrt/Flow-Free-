package flowfree.audio;

/**
 * Una orden para el hilo de audio.
 */
public final class ComandoAudio {

    public enum Tipo {
        EFECTO, MUSICA, DETENER_MUSICA
    }

    public final Tipo tipo;
    public final Efecto efecto;
    public final String pista;

    private ComandoAudio(Tipo t, Efecto e, String p) {
        tipo = t;
        efecto = e;
        pista = p;
    }

    public static ComandoAudio efecto(Efecto e) {
        return new ComandoAudio(Tipo.EFECTO, e, null);
    }

    public static ComandoAudio musica(String pista) {
        return new ComandoAudio(Tipo.MUSICA, null, pista);
    }

    public static ComandoAudio detenerMusica() {
        return new ComandoAudio(Tipo.DETENER_MUSICA, null, null);
    }

    @Override
    public String toString() {
        return tipo + (efecto != null ? ":" + efecto : "") + (pista != null ? ":" + pista : "");
    }
}
