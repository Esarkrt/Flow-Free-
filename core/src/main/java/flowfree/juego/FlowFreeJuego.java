package flowfree.juego;

import flowfree.niveles.NivelBase;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** Flow Free: conectar las parejas llenando todo el tablero. Hereda de JuegoBase. */
public class FlowFreeJuego extends JuegoBase {
    private final Tablero tablero;
    private final List<ElementoJuego> fijos = new ArrayList<>();    // paredes, muros y obstaculos
    private volatile boolean mostrarSolucion = false;
    private float reloj = 0f;

    public FlowFreeJuego(NivelBase nivel) {
        super(nivel);
        this.tablero = new Tablero(nivel);
    }

    @Override
    public void iniciar() {
        fijos.clear();
        for (int[] m : nivel.getMuros()) fijos.add(new Muro(m[0], m[1]));
        for (int[] o : nivel.getObstaculos()) fijos.add(new Obstaculo(o[0], o[1]));
        for (int[] p : nivel.getParedes()) fijos.add(new Pared(p[0], p[1], p[2], p[3]));
    }

    @Override
    public void actualizar(float delta) { reloj += delta; }

    @Override
    public boolean verificarVictoria() { return tablero.victoria(); }

    /** Todo lo que hay que dibujar ahora, como ElementoJuego (cada uno se dibuja a su manera). */
    public List<ElementoJuego> elementos() {
        List<ElementoJuego> lista = new ArrayList<>(fijos);
        char[] et = nivel.getEtiquetas();
        if (mostrarSolucion) {                                      // ayuda: la solucion, semitransparente
            int[][][] sol = nivel.getSolucion();
            for (int i = 0; i < sol.length; i++) {
                List<int[]> celdas = new ArrayList<>();
                for (int[] c : sol[i]) celdas.add(c);
                lista.add(new Camino(celdas, Colores.conAlfa(Colores.de(et[i]), 0.35f), 1));
            }
        }
        for (int i = 0; i < tablero.getNumParejas(); i++) {
            int color = Colores.de(et[i]);
            lista.add(new Camino(tablero.getCamino(i), color, 2));
            int[] e = tablero.getExtremo(i);
            lista.add(new Punto(e[0], e[1], color));
            lista.add(new Punto(e[2], e[3], color));
        }
        Collections.sort(lista, new Comparator<ElementoJuego>() {
            @Override
            public int compare(ElementoJuego a, ElementoJuego b) { return Integer.compare(a.getCapa(), b.getCapa()); }
        });
        return lista;
    }

    @Override
    public void dibujar(Dibujante d, Geometria g) {
        d.rect(g.x0, g.y0, g.lado(), g.lado(), Colores.NEGRO);
        for (int i = 1; i < g.n; i++) {
            d.linea(g.x0 + i * g.cs, g.y0, g.x0 + i * g.cs, g.y0 + g.lado(), 1f, Colores.CUADRICULA);
            d.linea(g.x0, g.y0 + i * g.cs, g.x0 + g.lado(), g.y0 + i * g.cs, 1f, Colores.CUADRICULA);
        }
        for (ElementoJuego e : elementos()) e.dibujar(d, g);          // POLIMORFISMO
        float L = g.lado();
        d.linea(g.x0, g.y0, g.x0 + L, g.y0, 6f, Colores.PARED);
        d.linea(g.x0, g.y0 + L, g.x0 + L, g.y0 + L, 6f, Colores.PARED);
        d.linea(g.x0, g.y0, g.x0, g.y0 + L, 6f, Colores.PARED);
        d.linea(g.x0 + L, g.y0, g.x0 + L, g.y0 + L, 6f, Colores.PARED);
    }

    public Tablero getTablero() { return tablero; }
    public boolean isMostrarSolucion() { return mostrarSolucion; }
    public void setMostrarSolucion(boolean v) { mostrarSolucion = v; }
    public void alternarSolucion() { mostrarSolucion = !mostrarSolucion; }
    public float getReloj() { return reloj; }
}
