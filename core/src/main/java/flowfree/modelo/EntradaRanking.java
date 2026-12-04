package flowfree.modelo;

/**
 * Una fila del ranking.
 */
public class EntradaRanking {

    public final String usuario;
    public final int puntaje;
    public final int nivelesCompletados;

    public EntradaRanking(String usuario, int puntaje, int nivelesCompletados) {
        this.usuario = usuario;
        this.puntaje = puntaje;
        this.nivelesCompletados = nivelesCompletados;
    }
}
