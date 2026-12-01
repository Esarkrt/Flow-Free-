package flowfree.hilos;

/** Hilo de GUARDADO: ejecuta 'accion' cada cierto tiempo en segundo plano (autoguardado) sin congelar la pantalla. */
public class HiloGuardado extends HiloControlado {
    private final long periodoMs;
    private final Runnable accion;
    private long acumulado = 0;
    private volatile int guardados = 0;

    public HiloGuardado(long periodoMs, Runnable accion) {
        super("guardado");
        this.periodoMs = periodoMs;
        this.accion = accion;
    }

    @Override
    protected void ciclo() throws InterruptedException {
        Thread.sleep(50);
        acumulado += 50;
        if (acumulado < periodoMs) return;
        acumulado = 0;
        try {
            accion.run();
            guardados++;
        } catch (RuntimeException e) {
            System.err.println("[Guardado] Error en el autoguardado: " + e);
        }
    }

    public int getGuardados() { return guardados; }
}
