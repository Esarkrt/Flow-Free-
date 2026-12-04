package flowfree.juego;

import java.util.List;

/**
 * Camino trazado de un color (una lista de casillas seguidas). Estilo tuberia
 * con sombra y brillo.
 */
public class Camino extends ElementoJuego {

    private final List<int[]> celdas;
    private final int color;

    public Camino(List<int[]> celdas, int color, int capa) {
        super(capa);
        this.celdas = celdas;
        this.color = color;
    }

    @Override
    public void dibujar(Dibujante d, Geometria g) {
        float grosor = g.cs * 0.34f;
        int sombra = Colores.conAlfa(Colores.NEGRO, 0.45f);

        // contorno (sombra) para dar volumen
        for (int i = 0; i < celdas.size(); i++) {
            int[] p = celdas.get(i);
            d.circulo(g.cx(p[1]), g.cy(p[0]), grosor / 2f + 1.5f, sombra);
            if (i > 0) {
                int[] q = celdas.get(i - 1);
                d.linea(g.cx(q[1]), g.cy(q[0]), g.cx(p[1]), g.cy(p[0]), grosor + 3f, sombra);
            }
        }

        // cuerpo del color
        for (int i = 0; i < celdas.size(); i++) {
            int[] p = celdas.get(i);
            d.circulo(g.cx(p[1]), g.cy(p[0]), grosor / 2f, color);
            if (i > 0) {
                int[] q = celdas.get(i - 1);
                d.linea(g.cx(q[1]), g.cy(q[0]), g.cx(p[1]), g.cy(p[0]), grosor, color);
            }
        }

        // brillo central
        int brillo = Colores.conAlfa(Colores.aclarar(color, 0.45f), 0.55f);
        for (int i = 0; i < celdas.size(); i++) {
            int[] p = celdas.get(i);
            d.circulo(g.cx(p[1]), g.cy(p[0]), grosor * 0.16f, brillo);
            if (i > 0) {
                int[] q = celdas.get(i - 1);
                d.linea(g.cx(q[1]), g.cy(q[0]), g.cx(p[1]), g.cy(p[0]), grosor * 0.20f, brillo);
            }
        }
    }

    public int cantidad() {
        return celdas.size();
    }

    @Override
    public String getNombre() {
        return "Camino";
    }
}
