package flowfree.pantallas;

import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.utils.Align;
import flowfree.Main;
import flowfree.modelo.Partida;
import flowfree.persistencia.GestorPartidas;
import flowfree.util.Fuentes;
import static flowfree.util.Idiomas.t;

// Pantalla Jugar: nuevas/cargar/eliminar partidas.
public class PantallaJugar extends PantallaBase {
    private Label lblMensaje;
    private TextButton btnEliminar;

    public PantallaJugar(Main juego) {
        super(juego);
    }

    @Override
    protected void construirUI() {
        Table raiz = new Table();
        raiz.setFillParent(true);
        raiz.top().padTop(30f);

        raiz.add(crearTitulo(t("app.titulo"))).padBottom(2f).row();
        raiz.add(crearPuntos(12f)).padBottom(14f).row();

        Table tarSombra = new Table();
        tarSombra.setBackground(juego.sombra());
        tarSombra.pad(3f);
        Table tarjeta = crearTarjeta(new com.badlogic.gdx.graphics.Color(0.13f, 0.15f, 0.38f, 0.97f), 22f);

        Label titu = crearTitulo(t("jugar.titulo"));
        titu.setColor(0.98f, 1f, 1f, 1f);
        tarjeta.add(titu).padBottom(4f).row();
        Label subt = new Label(t("jugar.tipos"), skin);
        subt.setColor(0.80f, 0.92f, 1f, 1f);
        subt.setFontScale(Fuentes.escala(1.08f));
        tarjeta.add(subt).padBottom(16f).row();

        tarjeta.add(crearBoton(t("jugar.nueva"), this::nueva)).width(324f).height(64f).pad(6f).row();
        tarjeta.add(crearBoton(t("jugar.continuar"), () -> abrirLista(false))).width(324f).height(64f).pad(6f).row();
        tarjeta.add(crearBoton(t("jugar.eliminar"), () -> abrirLista(true))).width(324f).height(64f).pad(6f).row();

        lblMensaje = new Label("", skin);
        lblMensaje.setColor(1f, 0.95f, 0.70f, 1f);
        lblMensaje.setWrap(true);
        lblMensaje.setAlignment(Align.center);
        tarjeta.add(lblMensaje).width(324f).minHeight(50f).padTop(8f).row();

        btnEliminar = crearBoton(t("jugar.eliminar"), () -> abrirLista(true));
        btnEliminar.setVisible(false);
        tarjeta.add(btnEliminar).width(324f).height(52f).padTop(6f).row();

        tarjeta.add(crearBoton(t("nivel.regresar"), () -> juego.nav.regresar())).width(324f).height(54f).padTop(10f);

        tarSombra.add(tarjeta).width(392f);
        raiz.add(tarSombra).width(398f);
        stage.addActor(raiz);
    }

    private void nueva() {
        Partida p = GestorPartidas.crear();
        if (p == null) {
            boolean lleno = GestorPartidas.primerLibre() < 0;
            lblMensaje.setText(lleno ? t("jugar.lleno") : t("jugar.error"));
            if (btnEliminar != null) btnEliminar.setVisible(lleno);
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
