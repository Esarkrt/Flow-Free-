package flowfree.eventos;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * COLA de eventos del juego (FIFO, segura para varios hilos): clics, trazos,
 * fallos, victoria...
 */
public class ColaEventos {

    private final BlockingQueue<EventoJuego> cola = new LinkedBlockingQueue<>();

    public void encolar(EventoJuego e) {
        cola.offer(e);
    }

    /**
     * Saca el siguiente evento esperando como maximo 'esperaMs'. Devuelve null
     * si no llego ninguno.
     */
    public EventoJuego tomar(long esperaMs) throws InterruptedException {
        return cola.poll(esperaMs, TimeUnit.MILLISECONDS);
    }

    public int tamano() {
        return cola.size();
    }

    public void limpiar() {
        cola.clear();
    }
}
