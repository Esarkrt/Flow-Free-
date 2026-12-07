package flowfree.eventos;

import java.util.ArrayDeque;
import java.util.Deque;

public class ColaMensajes {

    private final Deque<String> pendientes = new ArrayDeque<>();
    private final long duracionMs;
    private String actual;
    private long hasta;

    public ColaMensajes(long duracionMs) {
        this.duracionMs = duracionMs;
    }

    public synchronized void encolar(String clave) {
        pendientes.addLast(clave);
    }

    public synchronized String actualizar(long ahoraMs) {
        if (actual != null && ahoraMs >= hasta) {
            actual = null;
        }
        if (actual == null && !pendientes.isEmpty()) {
            actual = pendientes.pollFirst();
            hasta = ahoraMs + duracionMs;
        }
        return actual;
    }

    public synchronized int pendientes() {
        return pendientes.size() + (actual == null ? 0 : 1);
    }

    public synchronized void limpiar() {
        pendientes.clear();
        actual = null;
    }
}
