    package flowfree.juego;

import flowfree.niveles.NivelBase;

public abstract class JuegoBase {

    protected final NivelBase nivel;

    protected JuegoBase(NivelBase nivel) {
        this.nivel = nivel;
    }

    public abstract void iniciar();

    public abstract void actualizar(float delta);

    public abstract void dibujar(Dibujante d, Geometria g);

    public abstract boolean verificarVictoria();

    public NivelBase getNivel() {
        return nivel;
    }
}
