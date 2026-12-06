
package flowfree.niveles;


public class NivelBase {

    protected final int numero;
    protected final int tamano;
    protected final int tiempoLimite;
    protected final int fallosMaximos;

    public NivelBase(int numero, int tamano,
                     int tiempoLimite, int fallosMaximos) {
        this.numero = numero;
        this.tamano = tamano;
        this.tiempoLimite = tiempoLimite;
        this.fallosMaximos = fallosMaximos;
    }

    public int[][][] getSolucion() {
        return new int[0][][];
    }

    public int[][] getParedes() {
        return new int[0][];
    }

    public char[] getEtiquetas() {
        return new char[0];
    }

    public int[][] getMuros() {
        return new int[0][];
    }

    public int[][] getObstaculos() {
        return new int[0][];
    }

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

    public int getCasillasLibres() {
        return tamano * tamano
                - getMuros().length
                - getObstaculos().length;
    }

    public boolean hayPared(int r1, int c1, int r2, int c2) {
        for (int[] p : getParedes()) {
            if ((p[0] == r1 && p[1] == c1
                    && p[2] == r2 && p[3] == c2)
                    || (p[0] == r2 && p[1] == c2
                    && p[2] == r1 && p[3] == c1)) {
                return true;
            }
        }
        return false;
    }

    public int[][] getExtremos(int i) {
        int[][] camino = getSolucion()[i];

        return new int[][]{
            camino[0],
            camino[camino.length - 1]
        };
    }
}
