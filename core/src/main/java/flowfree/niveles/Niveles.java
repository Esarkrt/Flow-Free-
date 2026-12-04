package flowfree.niveles;

/**
 * Fabrica de niveles: crea el NivelN segun su numero.
 */
public final class Niveles {

    public static final int TOTAL = 5;

    private Niveles() {
    }

    public static NivelBase crear(int numero) {
        switch (numero) {
            case 1:
                return new Nivel1();
            case 2:
                return new Nivel2();
            case 3:
                return new Nivel3();
            case 4:
                return new Nivel4();
            case 5:
                return new Nivel5();
            default:
                throw new IllegalArgumentException("Nivel inexistente: " + numero);
        }
    }
}
