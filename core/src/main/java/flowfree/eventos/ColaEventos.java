package flowfree.eventos;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

public class ColaEventos {

    private final BlockingQueue<EventoJuego> cola = new LinkedBlockingQueue<>();

    public void encolar(EventoJuego e) {
        cola.offer(e);
    }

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
