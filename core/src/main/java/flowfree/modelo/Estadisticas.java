package flowfree.modelo;

import java.io.IOException;
import java.io.ObjectInputStream;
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
    private int nivelesCompletados;          // compatibilidad con archivos antiguos
    private long tiempoTotalSeg;
    private int puntajeGeneral;
    private List<RegistroPartida> historial = new ArrayList<>();
    private boolean[] nivelesUnicos;         // nivel completado al menos una vez
    private int victorias;                   // intentos ganados (para el promedio)

    public synchronized void registrar(RegistroPartida r) {
        historial.add(r);
        while (historial.size() > MAX_HISTORIAL) {
            historial.remove(0);
        }
        partidasJugadas++;
        if (r.victoria) {
            victorias++;
            if (r.nivel >= 1 && r.nivel <= Partida.TOTAL_NIVELES) {
                asegurarNivelesUnicos();
                nivelesUnicos[r.nivel - 1] = true;
            }
        }
        nivelesCompletados = contarNivelesUnicos();
        tiempoTotalSeg += r.tiempoSeg;
    }

    // Las estadisticas antiguas solo traen el historial: de ahi se deducen los niveles unicos.
    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        if (historial == null) historial = new ArrayList<>();   // archivos muy antiguos
        asegurarNivelesUnicos();
        int victoriasHistorial = 0;
        if (historial != null) {
            for (RegistroPartida r : historial) {
                if (r.victoria) {
                    victoriasHistorial++;
                    if (r.nivel >= 1 && r.nivel <= Partida.TOTAL_NIVELES) {
                        nivelesUnicos[r.nivel - 1] = true;
                    }
                }
            }
        }
        if (victorias <= 0) {
            victorias = victoriasHistorial;      // archivos antiguos: se deduce del historial
        }
        nivelesCompletados = contarNivelesUnicos();
    }

    private void asegurarNivelesUnicos() {
        if (nivelesUnicos == null || nivelesUnicos.length != Partida.TOTAL_NIVELES) {
            boolean[] nuevo = new boolean[Partida.TOTAL_NIVELES];
            if (nivelesUnicos != null) {
                System.arraycopy(nivelesUnicos, 0, nuevo, 0, Math.min(nivelesUnicos.length, nuevo.length));
            }
            nivelesUnicos = nuevo;
        }
    }

    private int contarNivelesUnicos() {
        asegurarNivelesUnicos();
        int t = 0;
        for (boolean b : nivelesUnicos) {
            if (b) t++;
        }
        return t;
    }

    public synchronized int getPartidasJugadas() {
        return partidasJugadas;
    }

    public synchronized int getNivelesCompletados() {
        return contarNivelesUnicos();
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
     * Tiempo promedio por nivel ganado, en segundos.
     */
    public synchronized long getTiempoPromedioNivel() {
        return victorias == 0 ? 0 : tiempoTotalSeg / victorias;
    }
}
