package flowfree.niveles;

/**
 * Nivel 2: 6x6. Tres caminos largos que se cruzan por todo el tablero sin
 * tocarse. Los muros de la esquina superior derecha y las paredes internas
 * tapan los atajos: cada pareja tiene que dar un rodeo de varios pasos.
 */
public class Nivel2 extends NivelBase {

    public Nivel2() {
        super(2, 6, 90, 3);
    }

    @Override
    public char[] getEtiquetas() {
        return new char[] { 'R', 'A', 'V' };
    }

    @Override
    public int[][] getParedes() {
        return new int[][] {
            {1,0,2,0}, {2,2,2,3}, {4,1,5,1}, {4,4,5,4}, {1,1,1,2}, {3,2,4,2},
            {3,0,4,0}, {2,1,3,1}, {2,4,2,5}, {4,3,4,4}, {2,4,3,4}, {2,1,2,2},
            {0,1,1,1}, {3,3,3,4}, {5,2,5,3}, {3,5,4,5}
        };
    }

    @Override
    public int[][] getMuros() {
        return new int[][] { {0,3}, {0,4}, {0,5}, {1,3} };
    }

    @Override
    public int[][][] getSolucion() {
        return new int[][][] {
            { {1,5}, {1,4}, {2,4}, {2,3}, {3,3}, {3,2}, {2,2}, {1,2},
              {0,2}, {0,1}, {0,0}, {1,0} },
            { {1,1}, {2,1}, {2,0}, {3,0}, {3,1}, {4,1}, {4,0}, {5,0},
              {5,1}, {5,2} },
            { {4,2}, {4,3}, {5,3}, {5,4}, {5,5}, {4,5}, {4,4}, {3,4},
              {3,5}, {2,5} }
        };
    }
}
