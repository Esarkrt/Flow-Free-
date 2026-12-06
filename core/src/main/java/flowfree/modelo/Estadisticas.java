package flowfree.modelo;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Estadisticas implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final int MAX_HISTORIAL = 200;

    private int partidasJugadas;
    private int nivelesCompletados;
    private long tiempoTotalSeg;
    private int puntajeGeneral;
    private List<RegistroPartida> historial = new ArrayList<>();
    private boolean[] nivelesUnicos;
    private int victorias;
    private long tiempoVictoriasSeg;
    private boolean tiempoVictoriasInicializado = true;

    public synchronized void registrar(RegistroPartida r) {
        historial.add(r);

        while (historial.size() > MAX_HISTORIAL) {
            historial.remove(0);
        }

        partidasJugadas++;

        if (r.victoria) {
            victorias++;
            tiempoVictoriasSeg += r.tiempoSeg;

            if (r.nivel >= 1 && r.nivel <= Partida.TOTAL_NIVELES) {
                asegurarNivelesUnicos();
                nivelesUnicos[r.nivel - 1] = true;
            }
        }

        nivelesCompletados = contarNivelesUnicos();
        tiempoTotalSeg += r.tiempoSeg;
    }

    private void readObject(ObjectInputStream in)
            throws IOException, ClassNotFoundException {

        in.defaultReadObject();

        if (historial == null) {
            historial = new ArrayList<>();
        }

        asegurarNivelesUnicos();

        int victoriasHistorial = 0;
        long tiempoHistorial = 0;

        for (RegistroPartida r : historial) {
            if (r.victoria) {
                victoriasHistorial++;
                tiempoHistorial += r.tiempoSeg;

                if (r.nivel >= 1 && r.nivel <= Partida.TOTAL_NIVELES) {
                    nivelesUnicos[r.nivel - 1] = true;
                }
            }
        }

        if (victorias <= 0) {
            victorias = victoriasHistorial;
        }

        if (!tiempoVictoriasInicializado) {
            tiempoVictoriasSeg = tiempoHistorial;
            victorias = victoriasHistorial;
            tiempoVictoriasInicializado = true;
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
            if (b) {
                t++;
            }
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

   
    public synchronized long getTiempoPromedioNivel() {
        return victorias == 0 ? 0 : tiempoVictoriasSeg / victorias;
    }
}
