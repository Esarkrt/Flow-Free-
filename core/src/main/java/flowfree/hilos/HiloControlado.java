package flowfree.hilos;

public abstract class HiloControlado extends Thread {

    private final Object candado = new Object();
    private volatile boolean activo = true;
    private boolean pausado = false;

    protected HiloControlado(String nombre) {
        super("FF-" + nombre);
        setDaemon(true);
    }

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
