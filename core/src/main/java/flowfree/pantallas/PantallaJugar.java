package flowfree.pantallas;

import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import flowfree.Main;
import flowfree.modelo.Partida;
import flowfree.persistencia.GestorPartidas;
import static flowfree.util.Idiomas.t;

/** Jugar: nueva partida, continuar o eliminar (hasta 3 partidas por usuario). */
public class PantallaJugar extends PantallaBase {
    private Label lblMensaje;

    public PantallaJugar(Main juego) {
        super(juego);
    }

    @Override
    protected void construirUI() {
        Table raiz = new Table();
        raiz.setFillParent(true);
        raiz.add(crearTitulo(t("jugar.titulo"))).padBottom(28).row();

        raiz.add(crearBoton(t("jugar.nueva"), this::nueva)).width(320).height(58).pad(5).row();
        raiz.add(crearBoton(t("jugar.continuar"), () -> abrirLista(false))).width(320).height(58).pad(5).row();
        raiz.add(crearBoton(t("jugar.eliminar"), () -> abrirLista(true))).width(320).height(58).pad(5).row();

        lblMensaje = new Label("", skin);
        lblMensaje.setColor(1f, 0.85f, 0.4f, 1f);
        lblMensaje.setWrap(true);
        lblMensaje.setAlignment(Align.center);
        raiz.add(lblMensaje).width(320).minHeight(60).padTop(8).row();

        raiz.add(crearBoton(t("nivel.regresar"), () -> juego.nav.regresar())).width(320).height(52).padTop(10);
        stage.addActor(raiz);
    }

    private void nueva() {
        Partida p = GestorPartidas.crear();
        if (p == null) {
            // si los 3 espacios estan ocupados se avisa y se ofrece eliminar una
            lblMensaje.setText(GestorPartidas.primerLibre() < 0 ? t("jugar.lleno") : t("jugar.error"));
            return;
        }
        juego.nav.avanzar(new PantallaMapa(juego, p));
    }

    private void abrirLista(boolean eliminar) {
        if (GestorPartidas.cuantas() == 0) {
            lblMensaje.setText(t("jugar.sin_partidas"));
            return;
        }
        juego.nav.avanzar(new PantallaPartidas(juego, eliminar));
    }

    @Override
    protected String pistaMusica() { return pistaMenu(); }
}
