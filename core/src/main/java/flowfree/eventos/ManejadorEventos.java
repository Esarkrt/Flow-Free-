package flowfree.eventos;

/**
 * Quien procesa los eventos (lo ejecuta el hilo de logica).
 */
public interface ManejadorEventos {

    void procesar(EventoJuego evento);
}
