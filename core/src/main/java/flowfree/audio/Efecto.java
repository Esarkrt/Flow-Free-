package flowfree.audio;

public enum Efecto {

    CLIC("clic.wav", 1.0f, false),
    ACIERTO("acierto.wav", 1.0f, false),
    FALLO("fallo.wav", 1.0f, false),
    VICTORIA("victoria.wav", 1.0f, true),
    DERROTA("derrota.wav", 1.0f, true);

    private static final String RUTA_BASE = "audio/efectos/";

    private final String archivo;
    private final float factorVolumen;
    private final boolean finNivel;

    private Efecto(String archivo, float factorVolumen,
            boolean finNivel) {

        this.archivo = archivo;
        this.factorVolumen = factorVolumen;
        this.finNivel = finNivel;
    }

    public String getArchivo() {
        return archivo;
    }

    public String getRuta() {
        return RUTA_BASE + archivo;
    }

    public float getFactorVolumen() {
        return factorVolumen;
    }

    public boolean esFinNivel() {
        return finNivel;
    }

    public float calcularVolumen(float volumenGeneral) {

        if (Float.isNaN(volumenGeneral)) {
            return 0f;
        }

        float volumen = volumenGeneral * factorVolumen;

        return Math.max(0f, Math.min(1f, volumen));
    }

    public boolean puedeReproducirse(float volumenGeneral) {
        return calcularVolumen(volumenGeneral) > 0f;
    }
}
