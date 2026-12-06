package flowfree.audio;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;


public class ColaAudio {

    private final BlockingQueue<ComandoAudio> cola = new LinkedBlockingQueue<>();

    public void encolar(ComandoAudio c) {
        cola.offer(c);
    }

    public ComandoAudio tomar(long esperaMs) throws InterruptedException {
        return cola.poll(esperaMs, TimeUnit.MILLISECONDS);
    }

    public int tamano() {
        return cola.size();
    }
}
