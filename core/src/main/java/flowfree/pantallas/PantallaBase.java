package flowfree.pantallas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import flowfree.Main;
import flowfree.audio.Efecto;
import flowfree.modelo.Sesion;
import flowfree.util.Constantes;

/**
 * Clase base ABSTRACTA de todas las pantallas (herencia): comportamiento comun de mostrar, ocultar y liberar recursos,
 * helpers de interfaz, sonido de clic en los botones y musica de fondo de cada pantalla.
 */
public abstract class PantallaBase implements Screen {
    protected final Main juego;
    protected final Skin skin;
    protected final Stage stage;

    protected PantallaBase(Main juego) {
        this.juego = juego;
        this.skin = juego.skin;
        this.stage = new Stage(new FitViewport(Constantes.ANCHO, Constantes.ALTO));
    }

    /** Cada pantalla arma aqui sus widgets (usando Idiomas.t para los textos). */
    protected abstract void construirUI();

    /** Pista de musica de la pantalla (null = no cambia la que suena). */
    protected String pistaMusica() { return null; }

    /** Pista elegida por el usuario para el menu (o la primera si aun no hay sesion). */
    protected String pistaMenu() { return Sesion.activa() ? Sesion.getPreferencias().getPistaMenu() : "pista_1"; }

    /** Pista elegida por el usuario para el mapa. */
    protected String pistaMapa() { return Sesion.activa() ? Sesion.getPreferencias().getPistaMapa() : "pista_2"; }

    /** Reconstruye la pantalla con los textos actuales (al cambiar de idioma, por ejemplo). */
    protected void reconstruir() {
        stage.clear();
        construirUI();
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
        reconstruir();
        String pista = pistaMusica();
        if (pista != null) juego.audio.musica(pista);                  // cambio suave de musica
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(Constantes.COLOR_FONDO);
        stage.act(delta);
        stage.draw();
    }

    @Override public void resize(int w, int h) { stage.getViewport().update(w, h, true); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() { stage.dispose(); }

    // ---------- helpers ----------
    protected Label crearTitulo(String texto) {
        Label l = new Label(texto, skin);
        l.setFontScale(1.6f);
        return l;
    }

    protected TextButton crearBoton(String texto, final Runnable accion) {
        TextButton b = new TextButton(texto, skin);
        b.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                juego.audio.efecto(Efecto.CLIC);
                accion.run();
            }
        });
        return b;
    }
}
