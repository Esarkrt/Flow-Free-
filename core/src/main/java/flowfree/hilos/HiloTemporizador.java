
package flowfree.hilos;

public class HiloTemporizador extends HiloControlado {

    private final long limiteMs;
    private final OyenteTiempo oyente;
    private final Object reloj = new Object();

    private long acumuladoMs = 0;
    private long ultimoNano;
    private int segundoAvisado = 0;
    private boolean agotado = false;
    private boolean enPausa = false;

    public HiloTemporizador(long limiteMs,
                           OyenteTiempo oyente) {

        super("temporizador");

        this.limiteMs = limiteMs;
        this.oyente = oyente;
    }

    @Override
    protected void alIniciar() {

        synchronized (reloj) {
            ultimoNano = System.nanoTime();
        }
    }

    @Override
    protected void ciclo() throws InterruptedException {

        Thread.sleep(40);

        int desde, hasta;

        boolean avisarAgotado = false;

        synchronized (reloj) {

            long ahora = System.nanoTime();

            if (!enPausa && ultimoNano != 0L) {

                acumuladoMs +=
                        (ahora - ultimoNano) / 1_000_000L;
            }

            ultimoNano = ahora;

            desde = segundoAvisado;

            hasta = (int) (acumuladoMs / 1000L);

            segundoAvisado = Math.max(segundoAvisado, hasta);

            if (limiteMs > 0
                    && !agotado
                    && acumuladoMs >= limiteMs) {

                agotado = true;
                avisarAgotado = true;
            }
        }

        oyente.notificarCiclo(
                desde, hasta, avisarAgotado);
    }

    @Override
    public void pausar() {

        synchronized (reloj) {

            long ahora = System.nanoTime();

            if (!enPausa && ultimoNano != 0L) {

                acumuladoMs +=
                        (ahora - ultimoNano) / 1_000_000L;
            }

            ultimoNano = ahora;
            enPausa = true;
        }

        super.pausar();
    }

    @Override
    public void reanudar() {

        synchronized (reloj) {

            enPausa = false;
            ultimoNano = System.nanoTime();
        }

        super.reanudar();
    }

    public void restaurarCuenta(long tiempoMs) {
        synchronized (reloj) {
            acumuladoMs = Math.max(0L, tiempoMs);
            segundoAvisado = (int) (acumuladoMs / 1000L);
            agotado = false;
            ultimoNano = System.nanoTime();
        }
    }

    public void reiniciarCuenta() {

        synchronized (reloj) {

            acumuladoMs = 0;
            segundoAvisado = 0;
            agotado = false;
            ultimoNano = System.nanoTime();
        }
    }

    public long getMilisegundos() {

        synchronized (reloj) {
            return acumuladoMs;
        }
    }

    public int getSegundos() {

        return (int) (getMilisegundos() / 1000L);
    }
}
