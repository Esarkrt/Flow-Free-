package flowfree.hilos;

import flowfree.eventos.ColaEventos;
import flowfree.eventos.EventoJuego;
import flowfree.eventos.ManejadorEventos;


public class HiloLogica extends HiloControlado {

    private final ColaEventos cola;
    private final ManejadorEventos manejador;

    public HiloLogica(ColaEventos cola,
            ManejadorEventos manejador) {

        super("logica");

        this.cola = cola;
        this.manejador = manejador;
    }

    @Override
    protected void ciclo() throws InterruptedException {

        EventoJuego evento = cola.tomar(40);

        if (evento == null) {
            return;
        }

        manejador.procesarEvento(evento);
    }
}
