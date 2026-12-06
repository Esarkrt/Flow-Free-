package flowfree.audio;

public final class ComandoAudio {

    public enum Tipo {

        EFECTO(true, false, false),
        MUSICA(false, true, true),
        DETENER_MUSICA(false, false, true);

        private final boolean requiereEfecto;
        private final boolean requierePista;
        private final boolean modificaMusica;

        private Tipo(boolean requiereEfecto,
                boolean requierePista,
                boolean modificaMusica) {

            this.requiereEfecto = requiereEfecto;
            this.requierePista = requierePista;
            this.modificaMusica = modificaMusica;
        }

        public boolean requiereEfecto() {
            return requiereEfecto;
        }

        public boolean requierePista() {
            return requierePista;
        }

        public boolean modificaMusica() {
            return modificaMusica;
        }

        public boolean validar(Efecto efecto, String pista) {

            if (requiereEfecto) {

                if (efecto == null) {
                    return false;
                }

            } else if (efecto != null) {
                return false;
            }

            if (requierePista) {

                if (pista == null || pista.trim().isEmpty()) {
                    return false;
                }

            } else if (pista != null) {
                return false;
            }

            return true;
        }
    }

    public final Tipo tipo;
    public final Efecto efecto;
    public final String pista;

    private ComandoAudio(Tipo t, Efecto e, String p) {

        if (t == null || !t.validar(e, p)) {

            throw new IllegalArgumentException(
                    "Datos invalidos para el comando de audio");
        }

        tipo = t;
        efecto = e;
        pista = p;
    }

    public static ComandoAudio efecto(Efecto e) {

        return new ComandoAudio(
                Tipo.EFECTO, e, null);
    }

    public static ComandoAudio musica(String pista) {

        return new ComandoAudio(
                Tipo.MUSICA, null, pista);
    }

    public static ComandoAudio detenerMusica() {

        return new ComandoAudio(
                Tipo.DETENER_MUSICA, null, null);
    }

    public boolean esValido() {

        return tipo != null
                && tipo.validar(efecto, pista);
    }

    public boolean modificaMusica() {

        return tipo.modificaMusica();
    }

    @Override
    public String toString() {

        return tipo
                + (efecto != null ? ":" + efecto : "")
                + (pista != null ? ":" + pista : "");
    }
}
