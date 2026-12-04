package flowfree.niveles;

/**
 * Clase base ABSTRACTA de los niveles (herencia).
 *
 * - paredes: segmentos FINOS entre dos casillas vecinas {f1,c1,f2,c2}. El trazo
 * no puede pasar de una casilla a la otra. Las casillas siguen siendo libres y
 * deben llenarse. - muros / obstaculos: casillas bloqueadas (opcionales; por
 * defecto ninguna). Un obstaculo cancela el trazo y cuenta como fallo. -
 * solucion[camino][paso] = {fila, columna} (fila 0 = arriba). Los extremos de
 * cada camino son los puntos de color. - etiquetas[i] = letra del color del
 * camino i.
 *
 * La victoria se valida por REGLAS (todas las parejas conectadas y todas las
 * casillas libres ocupadas), no comparando con la solucion.
 */
public abstract class NivelBase {

    protected final int numero;
    protected final int tamano;
    protected final int tiempoLimite;    // segundos, 0 = sin limite
    protected final int fallosMaximos;   // -1 = sin limite

    protected NivelBase(int numero, int tamano, int tiempoLimite, int fallosMaximos) {
        this.numero = numero;
        this.tamano = tamano;
        this.tiempoLimite = tiempoLimite;
        this.fallosMaximos = fallosMaximos;
    }

    public abstract int[][][] getSolucion();

    public abstract int[][] getParedes();

    public abstract char[] getEtiquetas();

    public int[][] getMuros() {
        return new int[0][];
    }

    public int[][] getObstaculos() {
        return new int[0][];
    }

    /**
     * Obstaculos que se desplazan por un ciclo de casillas. Todas las casillas
     * del ciclo estan incluidas en getMuros(), por lo que siempre son
     * bloqueadas; la casilla actual del ciclo ademas es una trampa (cuenta como
     * fallo si el trazo la pisa).
     */
    public int[][][] getObstaculosMoviles() {
        return new int[0][][];
    }

    public int getNumero() {
        return numero;
    }

    public int getTamano() {
        return tamano;
    }

    public int getTiempoLimite() {
        return tiempoLimite;
    }

    public int getFallosMaximos() {
        return fallosMaximos;
    }

    public int getNumParejas() {
        return getSolucion().length;
    }

    public boolean tieneTiempoLimite() {
        return tiempoLimite > 0;
    }

    public boolean tieneLimiteFallos() {
        return fallosMaximos >= 0;
    }

    /**
     * Casillas que deben quedar ocupadas para ganar.
     */
    public int getCasillasLibres() {
        return tamano * tamano - getMuros().length - getObstaculos().length;
    }

    /**
     * true si hay una pared fina entre las casillas (r1,c1) y (r2,c2).
     */
    public boolean hayPared(int r1, int c1, int r2, int c2) {
        for (int[] p : getParedes()) {
            if ((p[0] == r1 && p[1] == c1 && p[2] == r2 && p[3] == c2)
                    || (p[0] == r2 && p[1] == c2 && p[2] == r1 && p[3] == c1)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Extremos de la pareja i: {{f1,c1},{f2,c2}}.
     */
    public int[][] getExtremos(int i) {
        int[][] camino = getSolucion()[i];
        return new int[][]{camino[0], camino[camino.length - 1]};
    }
}
