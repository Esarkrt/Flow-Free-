package flowfree.hilos;

import flowfree.audio.ColaAudio;
import flowfree.audio.ComandoAudio;
import flowfree.audio.ProcesadorAudio;

public class HiloAudio extends HiloControlado {

    private final ColaAudio cola;
    private final ProcesadorAudio procesador;
    private long ultimo = System.nanoTime();

    public HiloAudio(ColaAudio cola, ProcesadorAudio procesador) {
        super("audio");
        this.cola = cola;
        this.procesador = procesador;
    }

    @Override
    protected void alIniciar() {
        ultimo = System.nanoTime();
    }

    @Override
    protected void ciclo() throws InterruptedException {
        ComandoAudio c = cola.tomar(30);
        try {
            if (c != null) {
                procesador.ejecutar(c);
            }
            long ahora = System.nanoTime();
            long dt = (ahora - ultimo) / 1_000_000L;
            ultimo = ahora;
            procesador.tick(dt);
        } catch (RuntimeException e) {
            System.err.println("[Audio] Error: " + e);
        }
    }
}
