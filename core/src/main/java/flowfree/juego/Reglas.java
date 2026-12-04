package flowfree.juego;

import flowfree.modelo.Partida;
import flowfree.niveles.NivelBase;

/**
 * Reglas de puntaje, estrellas y vidas. Todos los numeros se ajustan aqui, en
 * un solo lugar.
 */
public final class Reglas {

    private Reglas() {
    }

    /**
     * Vidas del nivel: el limite de fallos del nivel, o las vidas iniciales si
     * no tiene limite.
     */
    public static int vidasDe(NivelBase n) {
        return n.tieneLimiteFallos() ? n.getFallosMaximos() : Partida.VIDAS_INICIALES;
    }

    /**
     * Tiempo de referencia (s): el limite del nivel o, si no tiene, 30 s por
     * pareja mas 60 s.
     */
    public static int tiempoReferencia(NivelBase n) {
        return n.tieneTiempoLimite() ? n.getTiempoLimite() : 30 * n.getNumParejas() + 60;
    }

    /**
     * Movimientos ideales: un trazo por pareja.
     */
    public static int movimientosIdeales(NivelBase n) {
        return n.getNumParejas();
    }

    public static int puntaje(NivelBase n, int tiempoSeg, int movimientos, int fallos) {
        int base = 1000 * n.getNumero();
        int bonoTiempo = Math.max(0, tiempoReferencia(n) - tiempoSeg) * 5;
        int extra = Math.max(0, movimientos - movimientosIdeales(n));
        int bonoMov = Math.max(0, 300 - 30 * extra);
        return Math.max(0, base + bonoTiempo + bonoMov - 100 * fallos);
    }

    /**
     * 1 estrella por superar el nivel, +1 por pocos movimientos, +1 por rapido
     * y sin fallos.
     */
    public static int estrellas(NivelBase n, int tiempoSeg, int movimientos, int fallos) {
        int e = 1;
        if (movimientos <= 2 * movimientosIdeales(n)) {
            e++;
        }
        if (fallos == 0 && tiempoSeg <= tiempoReferencia(n) * 0.6) {
            e++;
        }
        return e;
    }
}
