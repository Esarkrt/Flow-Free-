package flowfree.modelo;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.Serializable;

/**
 * Una partida guardada (hasta 3 por usuario, cada una en su propio archivo
 * .dat). Guarda: nivel alcanzado, puntaje, vidas, tiempo jugado, el estado de
 * los niveles desbloqueados y el tablero del intento en curso para poder
 * continuarlo.
 */
public class Partida implements Serializable {

    private static final long serialVersionUID = 1L;
    public static final int TOTAL_NIVELES = 8;
    public static final int VIDAS_INICIALES = 10;

    private final int slot;
    private final long fechaCreacion;
    private long fechaGuardado;
    private int[] estrellas = new int[TOTAL_NIVELES];   // 0 = sin completar
    private int[] puntajes = new int[TOTAL_NIVELES];    // mejor puntaje de cada nivel
    private int vidas = VIDAS_INICIALES;                      // vidas que quedaron en el ultimo intento
    private long tiempoSeg = 0;

    // Estado del intento en curso: permite que "Continuar partida" recupere el tablero exacto.
    private int nivelEnCurso = 0;
    private int[][][] trazosEnCurso;
    private int fallosEnCurso = 0;
    private int movimientosEnCurso = 0;
    private int vidasInicio = 0;

    public Partida(int slot) {
        this.slot = slot;
        this.fechaCreacion = System.currentTimeMillis();
        this.fechaGuardado = fechaCreacion;
    }

    // Las partidas antiguas guardadas con 5 niveles se amplian a 8 al cargarlas.
    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        estrellas = java.util.Arrays.copyOf(estrellas == null ? new int[0] : estrellas, TOTAL_NIVELES);
        puntajes = java.util.Arrays.copyOf(puntajes == null ? new int[0] : puntajes, TOTAL_NIVELES);
    }

    public synchronized int getSlot() {
        return slot;
    }

    public synchronized long getFechaCreacion() {
        return fechaCreacion;
    }

    public synchronized long getFechaGuardado() {
        return fechaGuardado;
    }

    public synchronized void setFechaGuardado(long t) {
        fechaGuardado = t;
    }

    public synchronized int getVidas() {
        return vidas;
    }

    public synchronized long getTiempoSeg() {
        return tiempoSeg;
    }

    public synchronized void sumarTiempo(long seg) {
        tiempoSeg += Math.max(0, seg);
    }

    public synchronized int getEstrellas(int nivel) {
        return estrellas[nivel - 1];
    }

    public synchronized int getPuntajeNivel(int nivel) {
        return puntajes[nivel - 1];
    }

    public synchronized boolean estaCompletado(int nivel) {
        return nivel >= 1 && nivel <= TOTAL_NIVELES && estrellas[nivel - 1] > 0;
    }

    /**
     * Mayor nivel jugable: un nivel se desbloquea SOLO al superar el anterior.
     */
    public synchronized int getNivelAlcanzado() {
        int n = 1;
        while (n < TOTAL_NIVELES && estaCompletado(n)) {
            n++;
        }
        return n;
    }

    public synchronized boolean estaDesbloqueado(int nivel) {
        return nivel >= 1 && nivel <= getNivelAlcanzado();
    }

    /**
     * El puntaje de la partida es la suma de los mejores puntajes de cada
     * nivel.
     */
    public synchronized int getPuntaje() {
        int t = 0;
        for (int p : puntajes) {
            t += p;
        }
        return t;
    }

    public synchronized boolean estaTerminada() {
        return estaCompletado(TOTAL_NIVELES) && getNivelAlcanzado() == TOTAL_NIVELES;
    }

    public synchronized int nivelesCompletados() {
        int t = 0;
        for (int i = 1; i <= TOTAL_NIVELES; i++) {
            if (estaCompletado(i)) {
                t++;
            }
        }
        return t;
    }

    /**
     * Devuelve true si es un nuevo record del nivel.
     */
    public synchronized boolean registrarVictoria(int nivel, int puntaje, int estrellasObtenidas, int vidasRestantes) {
        boolean record = puntaje > puntajes[nivel - 1];
        if (record) {
            puntajes[nivel - 1] = puntaje;
        }
        estrellas[nivel - 1] = Math.max(estrellas[nivel - 1], estrellasObtenidas);
        vidas = Math.max(0, vidasRestantes);
        return record;
    }

    public synchronized void registrarDerrota() {
        vidas = 0;
    }

    // -------------------------------------------------- tablero en curso (serializado)
    /**
     * Guarda una copia del tablero del nivel indicado (lo usa el autoguardado).
     */
    public synchronized void guardarTablero(int nivel, int[][][] trazos, int fallos, int movimientos, int vidasAlInicio) {
        nivelEnCurso = nivel;
        trazosEnCurso = copiar(trazos);
        fallosEnCurso = Math.max(0, fallos);
        movimientosEnCurso = Math.max(0, movimientos);
        vidasInicio = Math.max(0, vidasAlInicio);
    }

    public synchronized boolean hayTablero(int nivel) {
        return nivelEnCurso == nivel && trazosEnCurso != null;
    }

    public synchronized int[][][] getTrazosEnCurso() {
        return copiar(trazosEnCurso);
    }

    public synchronized int getFallosEnCurso() {
        return fallosEnCurso;
    }

    public synchronized int getMovimientosEnCurso() {
        return movimientosEnCurso;
    }

    public synchronized int getVidasInicio() {
        return vidasInicio;
    }

    /**
     * El nivel ya termino: no hay tablero que recuperar.
     */
    public synchronized void limpiarTablero() {
        nivelEnCurso = 0;
        trazosEnCurso = null;
        fallosEnCurso = 0;
        movimientosEnCurso = 0;
        vidasInicio = 0;
    }

    private static int[][][] copiar(int[][][] t) {
        if (t == null) {
            return null;
        }
        int[][][] copia = new int[t.length][][];
        for (int i = 0; i < t.length; i++) {
            if (t[i] == null) {
                copia[i] = new int[0][];
                continue;
            }
            copia[i] = new int[t[i].length][];
            for (int j = 0; j < t[i].length; j++) {
                copia[i][j] = t[i][j] == null ? new int[0] : t[i][j].clone();
            }
        }
        return copia;
    }
}
