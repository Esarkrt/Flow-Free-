package flowfree.pantallas;

import com.badlogic.gdx.graphics.Color;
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
        raiz.top().padTop(24f);

        if (confirmando > 0) {                           // pantalla de confirmacion
            Table tarjeta = crearTarjeta(new Color(0.13f, 0.15f, 0.38f, 0.97f), 22f);
            Label pregunta = new Label(t("partidas.confirmar", confirmando), skin);
            pregunta.setWrap(true);
            pregunta.setAlignment(Align.center);
            tarjeta.add(pregunta).width(340).padBottom(24).row();
            tarjeta.add(crearBoton(t("partidas.si"), () -> {
                GestorPartidas.eliminar(confirmando);
                confirmando = 0;
                mensaje = t("partidas.eliminada");
                reconstruir();
            })).width(320).height(58).pad(5).row();
            tarjeta.add(crearBoton(t("partidas.no"), () -> {
                confirmando = 0;
                reconstruir();
            })).width(320).height(58).pad(5);
            raiz.add(tarjeta).width(400).expandY().center();
            stage.addActor(raiz);
            return;
        }

        raiz.add(crearTitulo(t(modoEliminar ? "partidas.titulo.eliminar" : "partidas.titulo.continuar"))).padBottom(2).row();
        raiz.add(crearPuntos(12f)).padBottom(14).row();

        Table tarSombra = new Table();
        tarSombra.setBackground(juego.sombra());
        tarSombra.pad(3f);
        Table tarjeta = crearTarjeta(new Color(0.13f, 0.15f, 0.38f, 0.97f), 18f);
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
            tarjeta.add(b).width(360).height(76).pad(5).row();
        }
        tarSombra.add(tarjeta).width(408f);
        raiz.add(tarSombra).padBottom(8).row();

        Label lbl = new Label(mensaje, skin);
        lbl.setColor(1f, 0.85f, 0.4f, 1f);
        raiz.add(lbl).padTop(4).row();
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
