package flowfree.niveles;

/**
 * Nivel 4: 8x8. 8 parejas; 4 muros, 12 paredes.
 * Cada camino cubre todas las casillas libres (recorrido Hamiltoniano).
 */
public class Nivel4 extends NivelBase {

    public Nivel4() {
        super(4, 8, 100, 3);
    }

    @Override
    public char[] getEtiquetas() {
        return new char[] {'R', 'A', 'V', 'M', 'N', 'C', 'B', 'G' };
    }

    @Override
    public int[][] getParedes() {
        return new int[][] {
            {3, 1, 2, 1},
            {3, 1, 4, 1},
            {3, 1, 3, 0},
            {1, 5, 0, 5},
            {1, 5, 2, 5},
            {1, 5, 1, 4},
            {1, 1, 0, 1},
            {1, 1, 1, 0},
            {1, 1, 1, 2},
            {6, 1, 5, 1},
            {6, 1, 7, 1},
            {6, 1, 6, 0}
        };
    }

    @Override
    public int[][] getMuros() {
        return new int[][] {
            {4, 2},
            {4, 3},
            {5, 2},
            {5, 3}
        };
    }

    @Override
    public int[][][] getSolucion() {
        return new int[][][] {
            {{5, 4}, {6, 4}, {6, 3}, {6, 2}, {6, 1}},
            {{5, 1}, {4, 1}, {4, 0}, {5, 0}, {6, 0}, {7, 0}, {7, 1}, {7, 2}, 
              {7, 3}, {7, 4}},
            {{7, 5}, {7, 6}, {7, 7}, {6, 7}, {6, 6}, {6, 5}, {5, 5}, {5, 6}, 
              {5, 7}, {4, 7}},
            {{3, 7}, {2, 7}, {1, 7}, {0, 7}, {0, 6}, {1, 6}, {1, 5}},
            {{0, 5}, {0, 4}, {1, 4}, {1, 3}, {0, 3}, {0, 2}, {1, 2}, {2, 2}, 
              {2, 1}, {1, 1}},
            {{0, 1}, {0, 0}, {1, 0}, {2, 0}, {3, 0}},
            {{3, 1}, {3, 2}, {3, 3}, {2, 3}, {2, 4}, {3, 4}, {3, 5}, {2, 5}},
            {{2, 6}, {3, 6}, {4, 6}, {4, 5}, {4, 4}}
        };
    }
}
