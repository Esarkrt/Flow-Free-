
package flowfree.hilos;

public interface OyenteTiempo {

    void alSegundo(int segundosTranscurridos);

    void alAgotarse();

    static boolean intervaloValido(int desde, int hasta) {
        return desde >= 0 && hasta >= desde;
    }

    default void notificarSegundos(int desde, int hasta) {

        if (!intervaloValido(desde, hasta)) {
            throw new IllegalArgumentException(
                    "Intervalo de tiempo invalido");
        }

        for (long s = (long) desde + 1; s <= hasta; s++) {
            alSegundo((int) s);
        }
    }

    default void notificarAgotamiento(boolean agotado) {

        if (agotado) {
            alAgotarse();
        }
    }

    default void notificarCiclo(int desde, int hasta,
                                boolean agotado) {

        notificarSegundos(desde, hasta);
        notificarAgotamiento(agotado);
    }
}
