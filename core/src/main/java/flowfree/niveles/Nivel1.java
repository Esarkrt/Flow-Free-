package flowfree.niveles;

/** Nivel 1: 6x6, 6 parejas, 12 paredes finas. Dificultad: ALTA. */
public class Nivel1 extends NivelBase {

    public Nivel1() {
        super(1, 6, 0, -1);
    }

    @Override
    public int[][] getParedes() {
        return new int[][] {
            {0,1,1,1},
            {1,2,1,3},
            {2,0,3,0},
            {2,1,2,2},
            {2,2,2,3},
            {2,3,2,4},
            {3,1,3,2},
            {3,3,4,3},
            {4,3,5,3},
            {4,4,5,4},
            {4,4,4,5},
            {5,0,5,1}
        };
    }

    @Override
    public char[] getEtiquetas() {
        return new char[] { 'R', 'V', 'C', 'N', 'A', 'M' };
    }

    @Override
    public int[][][] getSolucion() {
        return new int[][][] {
            { {2,0}, {1,0}, {0,0}, {0,1}, {0,2} },
            { {4,1}, {5,1}, {5,2}, {4,2}, {4,3}, {4,4}, {3,4}, {3,3} },
            { {5,3}, {5,4}, {5,5}, {4,5} },
            { {3,5}, {2,5}, {2,4}, {1,4}, {1,3}, {2,3} },
            { {0,3}, {0,4}, {0,5}, {1,5} },
            { {3,2}, {2,2}, {1,2}, {1,1}, {2,1}, {3,1}, {3,0}, {4,0}, {5,0} }
        };
    }
}
