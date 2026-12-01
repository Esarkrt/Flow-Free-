package flowfree.pantallas;

import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.utils.Align;
import flowfree.Main;
import flowfree.modelo.Partida;
import flowfree.persistencia.GestorPartidas;
import flowfree.util.Formato;
import static flowfree.util.Idiomas.t;

/** Lista de las 3 partidas: para continuar una o para eliminarla (siempre con confirmacion). */
public class PantallaPartidas extends PantallaBase {
    private final boolean modoEliminar;
    private int confirmando = 0;          // espacio que se esta por eliminar (0 = ninguno)
    private String mensaje = "";

    public PantallaPartidas(Main juego, boolean modoEliminar) {
        super(juego);
        this.modoEliminar = modoEliminar;
    }

    @Override
    protected void construirUI() {
        Table raiz = new Table();
        raiz.setFillParent(true);

        if (confirmando > 0) {                           // pantalla de confirmacion
            Label pregunta = new Label(t("partidas.confirmar", confirmando), skin);
            pregunta.setWrap(true);
            pregunta.setAlignment(Align.center);
            raiz.add(pregunta).width(340).padBottom(24).row();
            raiz.add(crearBoton(t("partidas.si"), () -> {
                GestorPartidas.eliminar(confirmando);
                confirmando = 0;
                mensaje = t("partidas.eliminada");
                reconstruir();
            })).width(320).height(58).pad(5).row();
            raiz.add(crearBoton(t("partidas.no"), () -> {
                confirmando = 0;
                reconstruir();
            })).width(320).height(58).pad(5);
            stage.addActor(raiz);
            return;
        }

        raiz.add(crearTitulo(t(modoEliminar ? "partidas.titulo.eliminar" : "partidas.titulo.continuar"))).padBottom(24).row();
        for (int slot = 1; slot <= GestorPartidas.MAX; slot++) {
            final int s = slot;
            String texto;
            boolean habilitado;
            Partida p = null;
            if (!GestorPartidas.existe(slot)) {
                texto = t("partidas.vacia", slot);
                habilitado = false;
            } else {
                p = GestorPartidas.cargar(slot);
                if (p == null) {                         // archivo danado
                    texto = t("partidas.danada", slot);
                    habilitado = modoEliminar;           // se puede eliminar para liberar el espacio
                } else {
                    texto = t("partidas.info", slot, Formato.fecha(p.getFechaGuardado())) + "\n"
                          + t("partidas.detalle", p.getNivelAlcanzado(), p.getPuntaje(), Formato.tiempo(p.getTiempoSeg()));
                    habilitado = true;
                }
            }
            final Partida partida = p;
            TextButton b = crearBoton(texto, () -> elegir(s, partida));
            b.setDisabled(!habilitado);
            raiz.add(b).width(360).height(76).pad(6).row();
        }

        Label lbl = new Label(mensaje, skin);
        lbl.setColor(1f, 0.85f, 0.4f, 1f);
        raiz.add(lbl).padTop(8).row();
        raiz.add(crearBoton(t("nivel.regresar"), () -> juego.nav.regresar())).width(320).height(52).padTop(12);
        stage.addActor(raiz);
    }

    private void elegir(int slot, Partida p) {
        if (modoEliminar) {
            confirmando = slot;                          // siempre se pide confirmacion
            reconstruir();
        } else if (p != null) {
            juego.nav.avanzar(new PantallaMapa(juego, p));
        }
    }

    @Override
    protected String pistaMusica() { return pistaMenu(); }
}
