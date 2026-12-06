    package flowfree.juego;

import flowfree.niveles.NivelBase;

/**
 * Clase base ABSTRACTA de un juego: define lo que todo juego debe hacer
 * (iniciar, actualizar, dibujar y verificar la victoria). Los juegos concretos
 * heredan de ella.
 */
public abstract class JuegoBase {

    protected final NivelBase nivel;

    protected JuegoBase(NivelBase nivel) {
        this.nivel = nivel;
    }

    public abstract void iniciar();

    /**
     * Logica por cuadro (animaciones). El tiempo del nivel lo lleva el hilo
     * temporizador.
     */
    public abstract void actualizar(float delta);

    public abstract void dibujar(Dibujante d, Geometria g);

    public abstract boolean verificarVictoria();

    public NivelBase getNivel() {
        return nivel;
    }
}
