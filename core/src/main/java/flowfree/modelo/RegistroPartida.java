package flowfree.modelo;

import java.io.Serializable;

public class RegistroPartida implements Serializable {

    private static final long serialVersionUID = 1L;

    public final long fecha;
    public final int nivel;
    public final int puntaje;
    public final int tiempoSeg;
    public final boolean victoria;

    public RegistroPartida(long fecha, int nivel, int puntaje, int tiempoSeg, boolean victoria) {
        this.fecha = fecha;
        this.nivel = nivel;
        this.puntaje = puntaje;
        this.tiempoSeg = tiempoSeg;
        this.victoria = victoria;
    }
}
