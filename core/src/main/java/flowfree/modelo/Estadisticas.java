package flowfree.modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Estadisticas acumuladas e historial de partidas del usuario.
 */
public class Estadisticas implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final int MAX_HISTORIAL = 200;

    private int partidasJugadas;
    private int nivelesCompletados;
    private long tiempoTotalSeg;
    private int puntajeGeneral;
    private final List<RegistroPartida> historial = new ArrayList<>();

    public synchronized void registrar(RegistroPartida r) {
        historial.add(r);
        while (historial.size() > MAX_HISTORIAL) {
            historial.remove(0);
        }
        partidasJugadas++;
        if (r.victoria) {
            nivelesCompletados++;
        }
        tiempoTotalSeg += r.tiempoSeg;
    }

    public synchronized int getPartidasJugadas() {
        return partidasJugadas;
    }

    public synchronized int getNivelesCompletados() {
        return nivelesCompletados;
    }

    public synchronized long getTiempoTotalSeg() {
        return tiempoTotalSeg;
    }

    public synchronized int getPuntajeGeneral() {
        return puntajeGeneral;
    }

    public synchronized void setPuntajeGeneral(int p) {
        puntajeGeneral = p;
    }

    public synchronized List<RegistroPartida> getHistorial() {
        return new ArrayList<>(historial);
    }

    /**
     * Tiempo promedio por nivel completado, en segundos.
     */
    public synchronized long getTiempoPromedioNivel() {
        return nivelesCompletados == 0 ? 0 : tiempoTotalSeg / nivelesCompletados;
    }
}
