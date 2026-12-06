package flowfree.juego;

import flowfree.niveles.NivelBase;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class Tablero {

    public static final int IGNORADO = 0, AVANZO = 1, INVALIDO = 2, OBSTACULO = 3, COMPLETO = 4;

    private final NivelBase nivel;
    private final int n;
    private final int k;
    private final int[][] extremos;
    private final int[][] dueno;
    private final boolean[][] bloqueada;
    private final boolean[][] esObstaculo;
    private final List<List<int[]>> caminos = new ArrayList<>();
    private final boolean[] conectado;
    private final int[][][] obstaculosMoviles;
    private final int[] indiceMovil;
    private float relojMoviles = 0f;

    private int activo = -1;
    private boolean cambio = false;
    private int movimientos = 0;
    private int fallos = 0;
    private int falloF = -1, falloC = -1;

    private final Deque<Estado> pilaDeshacer = new ArrayDeque<>();
    private int limiteDeshacer = 100;

    private static final class Estado {

        final int[][] dueno;
        final List<List<int[]>> caminos;
        final boolean[] conectado;
        final int movimientos;

        Estado(int[][] d, List<List<int[]>> c, boolean[] con, int mov) {
            dueno = new int[d.length][];
            for (int i = 0; i < d.length; i++) {
                dueno[i] = d[i].clone();
            }
            caminos = new ArrayList<>();
            for (List<int[]> l : c) {
                caminos.add(new ArrayList<>(l));
            }
            conectado = con.clone();
            movimientos = mov;
        }
    }

    public Tablero(NivelBase nivel) {
        this.nivel = nivel;
        this.n = nivel.getTamano();
        this.k = nivel.getNumParejas();
        this.extremos = new int[k][4];
        this.dueno = new int[n][n];
        this.bloqueada = new boolean[n][n];
        this.esObstaculo = new boolean[n][n];
        this.conectado = new boolean[k];
        this.obstaculosMoviles = nivel.getObstaculosMoviles();
        this.indiceMovil = new int[obstaculosMoviles.length];
        for (int[] m : nivel.getMuros()) {
            bloqueada[m[0]][m[1]] = true;
        }
        for (int[] o : nivel.getObstaculos()) {
            bloqueada[o[0]][o[1]] = true;
            esObstaculo[o[0]][o[1]] = true;
        }
        aplicarObstaculosMoviles();
        for (int i = 0; i < k; i++) {
            int[][] e = nivel.getExtremos(i);
            extremos[i] = new int[]{e[0][0], e[0][1], e[1][0], e[1][1]};
            caminos.add(new ArrayList<>());
        }
        reiniciar();
    }

    public final synchronized void reiniciar() {
        for (int[] fila : dueno) {
            java.util.Arrays.fill(fila, -1);
        }
        for (int i = 0; i < k; i++) {
            caminos.get(i).clear();
            conectado[i] = false;
            dueno[extremos[i][0]][extremos[i][1]] = i;
            dueno[extremos[i][2]][extremos[i][3]] = i;
        }
        pilaDeshacer.clear();
        activo = -1;
        cambio = false;
        movimientos = 0;
        fallos = 0;
        falloF = falloC = -1;
        relojMoviles = 0f;
        java.util.Arrays.fill(indiceMovil, 0);
        aplicarObstaculosMoviles();
    }

    private boolean dentro(int r, int c) {
        return r >= 0 && r < n && c >= 0 && c < n;
    }

    public synchronized int colorExtremo(int r, int c) {
        for (int i = 0; i < k; i++) {
            if ((extremos[i][0] == r && extremos[i][1] == c) || (extremos[i][2] == r && extremos[i][3] == c)) {
                return i;
            }
        }
        return -1;
    }

    private void guardarEstado() {
        pilaDeshacer.push(new Estado(dueno, caminos, conectado, movimientos));
        while (pilaDeshacer.size() > limiteDeshacer) {
            pilaDeshacer.removeLast();
        }
    }

    private void restaurar(Estado e) {
        for (int i = 0; i < n; i++) {
            dueno[i] = e.dueno[i].clone();
        }
        for (int i = 0; i < k; i++) {
            caminos.get(i).clear();
            caminos.get(i).addAll(e.caminos.get(i));
            conectado[i] = e.conectado[i];
        }
        movimientos = e.movimientos;
    }

    public synchronized boolean iniciarTrazo(int r, int c) {
        if (!dentro(r, c) || activo >= 0) {
            return false;
        }
        int col = colorExtremo(r, c);
        if (col < 0) {
            col = dueno[r][c];
        }
        if (col < 0) {
            return false;
        }

        guardarEstado();
        cambio = false;
        falloF = falloC = -1;
        List<int[]> cam = caminos.get(col);
        if (colorExtremo(r, c) == col) {
            // tocar un punto: el camino de ese color se reinicia desde ahi
            if (!cam.isEmpty()) {
                cambio = true;
            }
            limpiarCamino(col);
            cam.add(new int[]{r, c});
        } else {
            // tocar un camino por la mitad: se recorta hasta ahi y se continua
            int idx = indiceEn(cam, r, c);
            if (idx < 0) {
                pilaDeshacer.pop();
                return false;
            }
            if (idx < cam.size() - 1) {
                cambio = true;
            }
            recortarDesde(col, idx + 1);
        }
        activo = col;
        return true;
    }

    public synchronized int moverA(int r, int c) {
        if (activo < 0 || !dentro(r, c)) {
            return IGNORADO;
        }
        List<int[]> cam = caminos.get(activo);
        int[] cab = cam.get(cam.size() - 1);
        if (cab[0] == r && cab[1] == c) {
            return IGNORADO;
        }
        if (Math.abs(cab[0] - r) + Math.abs(cab[1] - c) != 1) {
            return IGNORADO;
        }

        // retroceder sobre la casilla anterior
        if (cam.size() >= 2) {
            int[] prev = cam.get(cam.size() - 2);
            if (prev[0] == r && prev[1] == c) {
                retirarCabeza();
                return AVANZO;
            }
        }
        if (conectado[activo]) {
            return IGNORADO;                    // camino ya completo
        }
        if (nivel.hayPared(cab[0], cab[1], r, c)) {
            return invalido(r, c);  // pared fina
        }
        if (esObstaculo[r][c]) {
            contarFallo(r, c);
            cancelarTrazo();
            return OBSTACULO;
        }
        if (bloqueada[r][c]) {
            return invalido(r, c);                   // muro
        }
        int ex = colorExtremo(r, c);
        if (ex >= 0 && ex != activo) {
            return invalido(r, c);          // punto de otro color
        }
        if (ex == activo) {                                         // llega al otro extremo
            int[] ini = cam.get(0);
            if (ini[0] == r && ini[1] == c) {
                return INVALIDO;
            }
            cam.add(new int[]{r, c});
            conectado[activo] = true;
            cambio = true;
            return COMPLETO;
        }
        int d = dueno[r][c];
        if (d == activo) {                                          // se cruza a si mismo: recorta
            recortarDesde(activo, indiceEn(cam, r, c) + 1);
            cambio = true;
            return AVANZO;
        }
        if (d >= 0) {                                               // camino de otro color: no se puede cruzar
            return invalido(r, c);
        }
        dueno[r][c] = activo;
        cam.add(new int[]{r, c});
        cambio = true;
        return AVANZO;
    }

    private int invalido(int r, int c) {
        contarFallo(r, c);
        return INVALIDO;
    }

    private void contarFallo(int r, int c) {
        if (r != falloF || c != falloC) {
            fallos++;
            falloF = r;
            falloC = c;
        }
    }

    public synchronized void terminarTrazo() {
        if (activo < 0) {
            return;
        }
        if (cambio) {
            movimientos++;
        } else {
            pilaDeshacer.pop();
        }
        activo = -1;
        cambio = false;
    }

    private void cancelarTrazo() {
        if (!pilaDeshacer.isEmpty()) {
            int mov = movimientos;
            restaurar(pilaDeshacer.pop());
            movimientos = mov;
        }
        activo = -1;
        cambio = false;
    }

    public synchronized void cancelarTrazoActual() {
        if (activo >= 0) {
            cancelarTrazo();
        }
    }

    public synchronized boolean deshacer() {
        if (activo >= 0 || pilaDeshacer.isEmpty()) {
            return false;
        }
        restaurar(pilaDeshacer.pop());
        return true;
    }

    public synchronized boolean puedeDeshacer() {
        return !pilaDeshacer.isEmpty() && activo < 0;
    }

    public synchronized int[][][] getTrazos() {
        int[][][] copia = new int[k][][];
        for (int i = 0; i < k; i++) {
            List<int[]> cam = caminos.get(i);
            copia[i] = new int[cam.size()][];
            for (int j = 0; j < cam.size(); j++) {
                copia[i][j] = cam.get(j).clone();
            }
        }
        return copia;
    }

    public synchronized void cargarTrazos(int[][][] trazos, int fallosGuardados, int movimientosGuardados) {
        reiniciar();
        if (trazos == null) {
            return;
        }
        for (int color = 0; color < Math.min(k, trazos.length); color++) {
            int[][] camino = trazos[color];
            if (camino == null || camino.length == 0) {
                continue;
            }
            if (!iniciarTrazo(camino[0][0], camino[0][1])) {
                continue;
            }
            for (int j = 1; j < camino.length; j++) {
                int res = moverA(camino[j][0], camino[j][1]);
                if (res == OBSTACULO || res == INVALIDO) {
                    break;
                }
            }
            terminarTrazo();
        }
        pilaDeshacer.clear();
        fallos = Math.max(0, fallosGuardados);
        movimientos = Math.max(0, movimientosGuardados);
    }

    private static final float SEGUNDOS_POR_PASO = 2.5f;

    public synchronized void actualizarObstaculos(float delta) {
        if (obstaculosMoviles.length == 0) {
            return;
        }
        relojMoviles += Math.max(0f, delta);
        while (relojMoviles >= SEGUNDOS_POR_PASO) {
            relojMoviles -= SEGUNDOS_POR_PASO;
            for (int i = 0; i < indiceMovil.length; i++) {
                indiceMovil[i] = (indiceMovil[i] + 1) % obstaculosMoviles[i].length;
            }
            aplicarObstaculosMoviles();
        }
    }

    private void aplicarObstaculosMoviles() {
        for (int i = 0; i < obstaculosMoviles.length; i++) {
            for (int[] p : obstaculosMoviles[i]) {
                esObstaculo[p[0]][p[1]] = false;
            }
            int[] actual = obstaculosMoviles[i][indiceMovil[i]];
            esObstaculo[actual[0]][actual[1]] = true;
        }
    }

    public synchronized int[][] getPosicionesObstaculosMoviles() {
        int[][] pos = new int[indiceMovil.length][];
        for (int i = 0; i < indiceMovil.length; i++) {
            pos[i] = obstaculosMoviles[i][indiceMovil[i]].clone();
        }
        return pos;
    }

    private int indiceEn(List<int[]> cam, int r, int c) {
        for (int i = 0; i < cam.size(); i++) {
            if (cam.get(i)[0] == r && cam.get(i)[1] == c) {
                return i;
            }
        }
        return -1;
    }

    /**
     * no.
     */
    private void recortarDesde(int col, int desde) {
        List<int[]> cam = caminos.get(col);
        for (int i = cam.size() - 1; i >= desde; i--) {
            int[] p = cam.get(i);
            if (colorExtremo(p[0], p[1]) != col) {
                dueno[p[0]][p[1]] = -1;
            }
            cam.remove(i);
        }
        conectado[col] = false;
    }

    private void limpiarCamino(int col) {
        recortarDesde(col, 0);
    }

    private void retirarCabeza() {
        List<int[]> cam = caminos.get(activo);
        recortarDesde(activo, cam.size() - 1);
        cambio = true;
    }

    private boolean conecta(int r, int c, int col, int[] meta, boolean[][] vis) {
        if (r == meta[0] && c == meta[1]) {
            return true;
        }
        vis[r][c] = true;
        int[] dr = {1, -1, 0, 0}, dc = {0, 0, 1, -1};
        for (int d = 0; d < 4; d++) {
            int rr = r + dr[d], cc = c + dc[d];
            if (!dentro(rr, cc) || vis[rr][cc] || dueno[rr][cc] != col) {
                continue;
            }
            if (nivel.hayPared(r, c, rr, cc)) {
                continue;
            }
            if (conecta(rr, cc, col, meta, vis)) {
                return true;      // llamada recursiva
            }
        }
        return false;
    }

    public synchronized boolean estaConectada(int col) {
        int[] e = extremos[col];
        return conecta(e[0], e[1], col, new int[]{e[2], e[3]}, new boolean[n][n]);
    }

    public synchronized int parejasConectadas() {
        int t = 0;
        for (int i = 0; i < k; i++) {
            if (estaConectada(i)) {
                t++;
            }
        }
        return t;
    }

    public synchronized int casillasOcupadas() {
        int t = 0;
        for (int r = 0; r < n; r++) {
            for (int c = 0; c < n; c++) {
                if (dueno[r][c] >= 0) {
                    t++;
                }
            }
        }
        return t;
    }

    public synchronized int porcentaje() {

        if (victoria()) {
            return 100;
        }

        int libres = nivel.getCasillasLibres();
        int base = 2 * k;
        int objetivo = libres - base;

        if (objetivo <= 0) {
            return 0;
        }

        int ocupadas = casillasOcupadas() - base;

        if (ocupadas < 0) {
            ocupadas = 0;
        }

        if (ocupadas > objetivo) {
            ocupadas = objetivo;
        }

        int porcentaje = ocupadas * 100 / objetivo;

        return Math.min(99, porcentaje);
    }

    public synchronized boolean victoria() {

        
        for (int i = 0; i < k; i++) {
            if (!conectado[i]) {
                return false;
            }
        }

        
        if (parejasConectadas() != k) {
            return false;
        }

        
        return casillasOcupadas() == nivel.getCasillasLibres();
    }

    public synchronized NivelBase getNivel() {
        return nivel;
    }

    public synchronized int getTamano() {
        return n;
    }

    public synchronized int getNumParejas() {
        return k;
    }

    public synchronized int getMovimientos() {
        return movimientos;
    }

    public synchronized int getFallos() {
        return fallos;
    }

    public synchronized int getActivo() {
        return activo;
    }

    public synchronized int getDueno(int r, int c) {
        return dueno[r][c];
    }

    public synchronized List<int[]> getCamino(int col) {
        return new ArrayList<>(caminos.get(col));
    }

    public synchronized int[] getExtremo(int col) {
        return extremos[col];
    }
}
