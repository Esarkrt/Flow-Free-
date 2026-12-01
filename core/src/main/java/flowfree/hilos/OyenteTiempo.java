package flowfree.hilos;

/** Avisos del hilo temporizador (se ejecutan en ese hilo). */
public interface OyenteTiempo {
    void alSegundo(int segundosTranscurridos);
    void alAgotarse();
}
