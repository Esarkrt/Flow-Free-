
package flowfree.juego;

import java.util.List;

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

        // Sombra exterior
        int sombra = Colores.conAlfa(
                Colores.NEGRO, 0.45f);

        d.dibujarTrayectoria(
                celdas,
                g,
                grosor + 3f,
                grosor / 2f + 1.5f,
                sombra
        );

        // Cuerpo de la tuberia
        d.dibujarTrayectoria(
                celdas,
                g,
                grosor,
                grosor / 2f,
                color
        );

        // Brillo central
        int brillo = Colores.conAlfa(
                Colores.aclarar(color, 0.45f),
                0.55f
        );

        d.dibujarTrayectoria(
                celdas,
                g,
                grosor * 0.20f,
                grosor * 0.16f,
                brillo
        );
    }

    public int cantidad() {
        return celdas.size();
    }

    @Override
    public String getNombre() {
        return "Camino";
    }
}
