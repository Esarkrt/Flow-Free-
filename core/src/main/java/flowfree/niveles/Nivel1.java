package flowfree.niveles;

/**
 * Nivel 1: 5x5. 5 parejas; sin muros ni paredes.
 * Cada camino cubre todas las casillas libres (recorrido Hamiltoniano).
 */
public class Nivel1 extends NivelBase {

    public Nivel1() {
        super(1, 5, 180, 3);
    }

    @Override
    public char[] getEtiquetas() {
        return new char[] {'R', 'A', 'V', 'M', 'N' };
    }

    @Override
    public int[][] getParedes() {
        return new int[0][];
    }

    @Override
    public int[][] getMuros() {
        return new int[0][];
    }

    @Override
    public int[][][] getSolucion() {
        return new int[][][] {
            {{3, 3}, {2, 3}, {1, 3}, {1, 2}, {0, 2}},
            {{0, 3}, {0, 4}, {1, 4}, {2, 4}},
            {{3, 4}, {4, 4}, {4, 3}, {4, 2}},
            {{3, 2}, {3, 1}, {4, 1}, {4, 0}, {3, 0}, {2, 0}, {1, 0}},
            {{0, 0}, {0, 1}, {1, 1}, {2, 1}, {2, 2}}
        };
    }
}
