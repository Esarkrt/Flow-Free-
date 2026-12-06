package flowfree.juego;

import java.util.List;

public interface Dibujante {

    void circulo(float x, float y, float radio, int rgba);

    void linea(float x1, float y1, float x2, float y2,
            float ancho, int rgba);

    void rect(float x, float y, float ancho,
            float alto, int rgba);

    static boolean dimensionValida(float dimension) {

        return Float.isFinite(dimension)
                && dimension > 0;
    }

    default void circuloCelda(Geometria g,
            int fila, int columna,
            float radio, int rgba) {

        if (!dimensionValida(radio)) {
            return;
        }

        circulo(g.cx(columna), g.cy(fila), radio, rgba);
    }

    default void rectanguloCelda(Geometria g,
            int fila, int columna,
            float margen, int rgba) {

        float lado = g.cs - margen * 2f;

        if (!dimensionValida(lado)) {
            return;
        }

        float x = g.x0 + columna * g.cs + margen;

        float y = g.y0
                + (g.n - 1 - fila) * g.cs + margen;

        rect(x, y, lado, lado, rgba);
    }

    default void lineaRedondeada(float x1, float y1,
            float x2, float y2,
            float ancho, float radio,
            int rgba) {

        if (!dimensionValida(ancho)
                || !dimensionValida(radio)) {
            return;
        }

        linea(x1, y1, x2, y2, ancho, rgba);

        circulo(x1, y1, radio, rgba);
        circulo(x2, y2, radio, rgba);
    }

    default void dibujarTrayectoria(List<int[]> celdas,
            Geometria g,
            float grosor,
            float radio,
            int rgba) {

        if (celdas == null
                || celdas.isEmpty()
                || !dimensionValida(grosor)
                || !dimensionValida(radio)) {

            return;
        }

        for (int i = 0; i < celdas.size(); i++) {

            int[] p = celdas.get(i);

            circuloCelda(g, p[0], p[1], radio, rgba);

            if (i > 0) {

                int[] q = celdas.get(i - 1);

                linea(
                        g.cx(q[1]),
                        g.cy(q[0]),
                        g.cx(p[1]),
                        g.cy(p[0]),
                        grosor,
                        rgba
                );
            }
        }
    }
}
