package flowfree.juego;

import flowfree.modelo.Partida;
import flowfree.niveles.NivelBase;

public final class Reglas {

    private Reglas() {
    }

    public static int vidasDe(NivelBase n) {
        return n.tieneLimiteFallos() ? n.getFallosMaximos() : Partida.VIDAS_INICIALES;
    }

    public static int tiempoReferencia(NivelBase n) {
        return n.tieneTiempoLimite() ? n.getTiempoLimite() : 30 * n.getNumParejas() + 60;
    }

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
