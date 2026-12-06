package flowfree.niveles;

/**
 * Nivel 2: 6x6. 6 parejas; 4 muros, 3 paredes.
 * Cada camino cubre todas las casillas libres (recorrido Hamiltoniano).
 */
public class Nivel2 extends NivelBase {

    public Nivel2() {
        super(2, 6, 150, 3);
    }

    @Override
    public char[] getEtiquetas() {
        return new char[] {'R', 'A', 'V', 'M', 'N', 'C' };
    }

    @Override
    public int[][] getParedes() {
        return new int[][] {
            {4, 3, 3, 3},
            {4, 3, 4, 2},
            {4, 3, 4, 4}
        };
    }

    @Override
    public int[][] getMuros() {
        return new int[][] {
            {2, 1},
            {2, 2},
            {3, 1},
            {3, 2}
        };
    }

    @Override
    public int[][][] getSolucion() {
        return new int[][][] {
            {{4, 3}, {5, 3}, {5, 2}, {4, 2}, {4, 1}, {5, 1}, {5, 0}, {4, 0}, 
              {3, 0}},
            {{2, 0}, {1, 0}, {0, 0}, {0, 1}},
            {{1, 1}, {1, 2}, {0, 2}, {0, 3}},
            {{1, 3}, {2, 3}, {3, 3}, {3, 4}, {4, 4}},
            {{5, 4}, {5, 5}, {4, 5}, {3, 5}},
            {{2, 5}, {2, 4}, {1, 4}, {1, 5}, {0, 5}, {0, 4}}
        };
    }
}
