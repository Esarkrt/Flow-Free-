package flowfree.niveles;

/**
 * Nivel 3: 7x7. Cuatro parejas con los extremos en lados opuestos y un muro
 * central que parte el tablero. Las paredes cierran los pasos directos: cada
 * camino tiene que rodear el muro y buscar su hueco entre los demas trazos.
 */
public class Nivel3 extends NivelBase {

    public Nivel3() {
        super(3, 7, 120, 3);
    }

    @Override
    public char[] getEtiquetas() {
        return new char[] { 'R', 'A', 'V', 'M' };
    }

    @Override
    public int[][] getParedes() {
        return new int[][] {
            {0,0,1,0}, {6,4,6,5}, {2,5,3,5}, {2,2,3,2}, {4,4,4,5}, {4,2,4,3},
            {3,6,4,6}, {5,3,5,4}, {0,4,1,4}, {6,2,6,3}, {4,0,5,0}, {4,5,5,5},
            {0,1,1,1}, {5,6,6,6}, {1,6,2,6}, {3,1,4,1}
        };
    }

    @Override
    public int[][] getMuros() {
        return new int[][] { {3,3}, {4,3}, {5,3}, {6,3}, {6,4} };
    }

    @Override
    public int[][][] getSolucion() {
        return new int[][][] {
            { {0,0}, {0,1}, {0,2}, {1,2}, {1,1}, {1,0}, {2,0}, {3,0},
              {4,0}, {4,1}, {5,1} },
            { {5,0}, {6,0}, {6,1}, {6,2}, {5,2}, {4,2}, {3,2}, {3,1},
              {2,1}, {2,2}, {2,3} },
            { {5,4}, {4,4}, {3,4}, {2,4}, {1,4}, {1,3}, {0,3}, {0,4},
              {0,5}, {0,6}, {1,6} },
            { {1,5}, {2,5}, {2,6}, {3,6}, {3,5}, {4,5}, {4,6}, {5,6},
              {5,5}, {6,5}, {6,6} }
        };
    }
}
