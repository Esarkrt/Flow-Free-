package flowfree.modelo;

import java.io.Serializable;

/**
 * Una partida guardada (hasta 3 por usuario, cada una en su propio archivo .dat).
 * Guarda: nivel alcanzado, puntaje, vidas, tiempo jugado y el estado de los niveles
 * (estrellas y mejor puntaje de cada uno).
 */
public class Partida implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final int TOTAL_NIVELES = 5;
    public static final int VIDAS_INICIALES = 10;

    private final int slot;
    private final long fechaCreacion;
    private long fechaGuardado;
    private final int[] estrellas = new int[TOTAL_NIVELES];   // 0 = sin completar
    private final int[] puntajes = new int[TOTAL_NIVELES];    // mejor puntaje de cada nivel
    private int vidas = VIDAS_INICIALES;                      // vidas que quedaron en el ultimo intento
    private long tiempoSeg = 0;

    public Partida(int slot) {
        this.slot = slot;
        this.fechaCreacion = System.currentTimeMillis();
        this.fechaGuardado = fechaCreacion;
    }

    public synchronized int getSlot() { return slot; }
    public synchronized long getFechaCreacion() { return fechaCreacion; }
    public synchronized long getFechaGuardado() { return fechaGuardado; }
    public synchronized void setFechaGuardado(long t) { fechaGuardado = t; }
    public synchronized int getVidas() { return vidas; }
    public synchronized long getTiempoSeg() { return tiempoSeg; }
    public synchronized void sumarTiempo(long seg) { tiempoSeg += Math.max(0, seg); }
    public synchronized int getEstrellas(int nivel) { return estrellas[nivel - 1]; }
    public synchronized int getPuntajeNivel(int nivel) { return puntajes[nivel - 1]; }

    public synchronized boolean estaCompletado(int nivel) { return nivel >= 1 && nivel <= TOTAL_NIVELES && estrellas[nivel - 1] > 0; }

    /** Mayor nivel jugable: un nivel se desbloquea SOLO al superar el anterior. */
    public synchronized int getNivelAlcanzado() {
        int n = 1;
        while (n < TOTAL_NIVELES && estaCompletado(n)) n++;
        return n;
    }

    public synchronized boolean estaDesbloqueado(int nivel) { return nivel >= 1 && nivel <= getNivelAlcanzado(); }

    /** El puntaje de la partida es la suma de los mejores puntajes de cada nivel. */
    public synchronized int getPuntaje() {
        int t = 0;
        for (int p : puntajes) t += p;
        return t;
    }

    public synchronized boolean estaTerminada() { return estaCompletado(TOTAL_NIVELES) && getNivelAlcanzado() == TOTAL_NIVELES; }

    public synchronized int nivelesCompletados() {
        int t = 0;
        for (int i = 1; i <= TOTAL_NIVELES; i++) if (estaCompletado(i)) t++;
        return t;
    }

    /** Devuelve true si es un nuevo record del nivel. */
    public synchronized boolean registrarVictoria(int nivel, int puntaje, int estrellasObtenidas, int vidasRestantes) {
        boolean record = puntaje > puntajes[nivel - 1];
        if (record) puntajes[nivel - 1] = puntaje;
        estrellas[nivel - 1] = Math.max(estrellas[nivel - 1], estrellasObtenidas);
        vidas = vidasRestantes;
        return record;
    }

    public synchronized void registrarDerrota() { vidas = 0; }
}
