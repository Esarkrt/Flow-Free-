package flowfree.persistencia;

import flowfree.modelo.*;
import java.io.File;

public final class GestorPartidas {
    public static final int MAX = 3;

    private GestorPartidas() {}

    public static final class ResultadoNivel {
        public final boolean nuevoRecord;
        public final boolean juegoCompletado;
        public final boolean desbloqueoSiguiente;
        ResultadoNivel(boolean r, boolean c, boolean d) { nuevoRecord = r; juegoCompletado = c; desbloqueoSiguiente = d; }
    }

    public static File archivo(int slot) {
        return new File(GestorUsuarios.carpetaPartidas(Sesion.getCarpeta()), "partida" + slot + ".dat");
    }

    public static boolean existe(int slot) { return archivo(slot).isFile(); }

    public static Partida cargar(int slot) { return GestorArchivos.cargar(archivo(slot), Partida.class); }

    public static int primerLibre() {
        for (int s = 1; s <= MAX; s++) if (!existe(s)) return s;
        return -1;
    }

    public static int cuantas() {
        int t = 0;
        for (int s = 1; s <= MAX; s++) if (existe(s)) t++;
        return t;
    }

    public static Partida crear() {
        int slot = primerLibre();
        if (slot < 0) return null;
        Partida p = new Partida(slot);
        return guardar(p) ? p : null;
    }

    public static boolean guardar(Partida p) {
        synchronized (p) {
            p.setFechaGuardado(System.currentTimeMillis());
            return GestorArchivos.guardar(p, archivo(p.getSlot()));
        }
    }

    public static boolean eliminar(int slot) {
        GestorArchivos.borrarRecursivo(archivo(slot));
        boolean borrado = !existe(slot);
        actualizarPuntajeGeneral();
        return borrado;
    }

    public static int mejorPuntaje() {
        int mejor = 0;
        for (int s = 1; s <= MAX; s++) {
            Partida p = cargar(s);
            if (p != null) mejor = Math.max(mejor, p.getPuntaje());
        }
        return mejor;
    }

    private static void actualizarPuntajeGeneral() {
        Sesion.getEstadisticas().setPuntajeGeneral(mejorPuntaje());
        GestorUsuarios.guardarSesion();
    }

    public static ResultadoNivel alTerminarNivel(Partida p, int nivel, int puntaje, int estrellas,
                                                 int tiempoSeg, int vidasRestantes) {
        boolean estabaDesbloqueado = p.estaDesbloqueado(nivel + 1);
        boolean record = p.registrarVictoria(nivel, puntaje, estrellas, vidasRestantes);
        guardar(p);
        Sesion.getEstadisticas().registrar(new RegistroPartida(System.currentTimeMillis(), nivel, puntaje, tiempoSeg, true));
        actualizarPuntajeGeneral();
        return new ResultadoNivel(record, nivel == Partida.TOTAL_NIVELES && p.estaCompletado(Partida.TOTAL_NIVELES),
                nivel < Partida.TOTAL_NIVELES && !estabaDesbloqueado && p.estaDesbloqueado(nivel + 1));
    }

    public static void alPerderNivel(Partida p, int nivel, int tiempoSeg) {
        p.registrarDerrota();
        guardar(p);
        Sesion.getEstadisticas().registrar(new RegistroPartida(System.currentTimeMillis(), nivel, 0, tiempoSeg, false));
        GestorUsuarios.guardarSesion();
    }
}
