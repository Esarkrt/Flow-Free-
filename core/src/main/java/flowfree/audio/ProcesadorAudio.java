package flowfree.audio;

public interface ProcesadorAudio {

    void ejecutar(ComandoAudio comando);

 
    void tick(long dtMs);
}
