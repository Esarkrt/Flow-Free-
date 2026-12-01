package flowfree.hilos;

import flowfree.eventos.ColaEventos;
import flowfree.eventos.EventoJuego;
import flowfree.eventos.ManejadorEventos;

/** Hilo de LOGICA Y EVENTOS: saca los eventos de la cola, de uno en uno y en orden, y los procesa. */
public class HiloLogica extends HiloControlado {
    private final ColaEventos cola;
    private final ManejadorEventos manejador;

    public HiloLogica(ColaEventos cola, ManejadorEventos manejador) {
        super("logica");
        this.cola = cola;
        this.manejador = manejador;
    }

    @Override
    protected void ciclo() throws InterruptedException {
        EventoJuego e = cola.tomar(40);
        if (e == null) return;
        try {
            manejador.procesar(e);
        } catch (RuntimeException ex) {              // un error en un evento no debe matar el hilo
            System.err.println("[Logica] Error procesando " + e + ": " + ex);
        }
    }
}
