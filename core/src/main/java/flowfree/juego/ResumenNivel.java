package flowfree.juego;

/** Resultado de un nivel superado, para mostrar en la pantalla de victoria. */
public final class ResumenNivel {
    public final int segundos, movimientos, ideales, fallos, puntaje, estrellas;
    public final boolean nuevoRecord, juegoCompletado, desbloqueoSiguiente;

    public ResumenNivel(int segundos, int movimientos, int ideales, int fallos, int puntaje, int estrellas,
                        boolean nuevoRecord, boolean juegoCompletado, boolean desbloqueoSiguiente) {
        this.segundos = segundos;
        this.movimientos = movimientos;
        this.ideales = ideales;
        this.fallos = fallos;
        this.puntaje = puntaje;
        this.estrellas = estrellas;
        this.nuevoRecord = nuevoRecord;
        this.juegoCompletado = juegoCompletado;
        this.desbloqueoSiguiente = desbloqueoSiguiente;
    }
}
