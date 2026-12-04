package flowfree.juego;

import flowfree.audio.Efecto;

/**
 * Lo que el controlador le avisa a la pantalla. OJO: se llama desde los hilos
 * del juego, no desde el hilo grafico.
 */
public interface OyenteNivel {

    void alGanar(ResumenNivel resumen);

    void alPerder(String claveMotivo);

    void alEfecto(Efecto efecto);
}
