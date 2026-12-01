package flowfree.pantallas;

import com.badlogic.gdx.Game;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/** Pila de navegacion de pantallas: avanzar apila, regresar desapila y muestra la anterior. */
public class Navegador {
    private final Game juego;
    private final Deque<PantallaBase> pila = new ArrayDeque<>();     // PILA

    public Navegador(Game juego) { this.juego = juego; }

    /** Avanzar: se apila y se muestra. La anterior queda en la pila (sin liberar). */
    public void avanzar(PantallaBase p) {
        pila.push(p);
        juego.setScreen(p);
    }

    /** Regresar: se desapila la actual, se muestra la anterior y se libera la que salio. */
    public void regresar() {
        if (pila.size() <= 1) return;
        PantallaBase sale = pila.pop();
        juego.setScreen(pila.peek());
        sale.dispose();
    }

    /** Para cerrar sesion: vacia toda la pila y deja una sola pantalla. */
    public void reiniciarCon(PantallaBase p) {
        List<PantallaBase> viejas = new ArrayList<>(pila);
        pila.clear();
        pila.push(p);
        juego.setScreen(p);
        for (PantallaBase v : viejas) v.dispose();
    }

    public boolean puedeRegresar() { return pila.size() > 1; }

    public void limpiar() {
        for (PantallaBase p : pila) p.dispose();
        pila.clear();
    }
}
