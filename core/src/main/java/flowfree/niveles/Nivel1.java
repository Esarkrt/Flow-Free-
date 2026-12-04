package flowfree.niveles;

/**
 * Nivel 1: 5x5. Tres parejas alrededor de un bloque central de muros.
 * Cada pareja tiene sus extremos separados y todas las rutas directas estan
 * tapadas: ninguna conexion recta completa el tablero, hay que rodear el bloque.
 */
public class Nivel1 extends NivelBase {

    public Nivel1() {
        super(1, 5, 60, 3);
    }

    @Override
    public char[] getEtiquetas() {
        return new char[] { 'R', 'A', 'V' };
    }

    @Override
    public int[][] getParedes() {
        return new int[][] {
            {1,0,2,0}, {0,2,0,3}, {2,1,3,1}, {2,4,3,4},
            {1,2,2,2}, {3,3,4,3}, {3,0,4,0}, {3,1,3,2}
        };
    }

    @Override
    public int[][] getMuros() {
        return new int[][] { {2,2}, {3,2}, {4,2} };
    }

    @Override
    public int[][][] getSolucion() {
        return new int[][][] {
            { {4,3}, {4,4}, {3,4}, {3,3}, {2,3}, {2,4}, {1,4} },
            { {0,4}, {0,3}, {1,3}, {1,2}, {0,2}, {0,1}, {0,0}, {1,0} },
            { {1,1}, {2,1}, {2,0}, {3,0}, {3,1}, {4,1}, {4,0} }
        };
    }
}
