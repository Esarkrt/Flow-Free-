package flowfree.hilos;

/**
 * Clase base ABSTRACTA de todos los hilos del juego. Define como se inician, se
 * PAUSAN y se DETIENEN de forma ordenada (sin dejar hilos sueltos). Cada hijo
 * implementa una iteracion en ciclo().
 */
public abstract class HiloControlado extends Thread {

    private final Object candado = new Object();
    private volatile boolean activo = true;
    private boolean pausado = false;                 // protegido por 'candado'

    protected HiloControlado(String nombre) {
        super("FF-" + nombre);
        setDaemon(true);                             // nunca impide cerrar el programa
    }

    /**
     * Una iteracion del hilo. Puede lanzar InterruptedException para salir.
     */
    protected abstract void ciclo() throws InterruptedException;

    protected void alIniciar() {
    }

    protected void alDetener() {
    }

    @Override
    public final void run() {
        alIniciar();
        try {
            while (activo) {
                esperarSiPausado();
                if (!activo) {
                    break;
                }
                ciclo();
            }
        } catch (InterruptedException e) {
            // salida ordenada pedida por detener()
        } finally {
            alDetener();
        }
    }

    private void esperarSiPausado() throws InterruptedException {
        synchronized (candado) {
            while (pausado && activo) {
                candado.wait();
            }
        }
    }

    public void pausar() {
        synchronized (candado) {
            pausado = true;
        }
    }

    public void reanudar() {
        synchronized (candado) {
            pausado = false;
            candado.notifyAll();
        }
    }

    public boolean estaPausado() {
        synchronized (candado) {
            return pausado;
        }
    }

    /**
     * Pide al hilo que termine y espera (como maximo 1,5 s) a que lo haga.
     */
    public void detener() {
        activo = false;
        synchronized (candado) {
            pausado = false;
            candado.notifyAll();
        }
        interrupt();
        if (Thread.currentThread() != this) {
            try {
                join(1500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public boolean estaVivo() {
        return activo && isAlive();
    }
}
