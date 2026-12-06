
package flowfree.pantallas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import flowfree.Main;
import flowfree.audio.Efecto;
import flowfree.modelo.Sesion;
import flowfree.util.Constantes;
import flowfree.util.Fuentes;

/**
 * Clase base concreta de las pantallas.
 * Proporciona los comportamientos comunes de la interfaz.
 */
public class PantallaBase implements Screen {

    protected final Main juego;
    protected final Skin skin;
    protected final Stage stage;

    private final ShapeRenderer fondo = new ShapeRenderer();
    private float relojFondo = 0f;

    public PantallaBase(Main juego) {
        this.juego = juego;
        this.skin = juego.skin;
        this.stage = new Stage(
                new FitViewport(Constantes.ANCHO, Constantes.ALTO));
    }

    protected void construirUI() {
        // Las pantallas hijas sobrescriben este metodo
        // para construir su interfaz particular.
    }

    protected String pistaMusica() {
        return null;
    }

    protected String pistaMenu() {
        if (Sesion.activa()) {
            return Sesion.getPreferencias().getPistaMenu();
        }

        return juego.prefsSinSesion.getPistaMenu();
    }

    protected String pistaMapa() {
        if (Sesion.activa()) {
            return Sesion.getPreferencias().getPistaMapa();
        }

        return juego.prefsSinSesion.getPistaMapa();
    }

    protected void reconstruir() {
        stage.clear();
        construirUI();
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);

        reconstruir();

        String pista = pistaMusica();

        if (pista == null) {
            pista = pistaMenu();
        }

        juego.audio.musica(pista);
    }

    @Override
    public void render(float delta) {
        dibujarFondo(delta);
        stage.act(delta);
        stage.draw();
    }

    protected void dibujarFondo(float delta) {

        relojFondo += delta;

        ScreenUtils.clear(0.03f, 0.04f, 0.10f, 1f);

        stage.getViewport().apply();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(
                GL20.GL_SRC_ALPHA,
                GL20.GL_ONE_MINUS_SRC_ALPHA);

        fondo.setProjectionMatrix(
                stage.getCamera().combined);

        fondo.begin(ShapeRenderer.ShapeType.Filled);

        // Degradado vertical
        int bandas = 36;

        for (int i = 0; i < bandas; i++) {

            float t = i / (float) (bandas - 1);

            fondo.setColor(
                    0.03f + 0.10f * t,
                    0.04f + 0.06f * t,
                    0.10f + 0.20f * t,
                    1f);

            fondo.rect(
                    0,
                    Constantes.ALTO * i / bandas,
                    Constantes.ANCHO,
                    Constantes.ALTO / bandas + 1f);
        }

        // Rejilla del fondo
        fondo.setColor(1f, 1f, 1f, 0.030f);

        for (float x = 0; x < Constantes.ANCHO; x += 40f) {
            fondo.rect(x, 0, 1f, Constantes.ALTO);
        }

        for (float y = 0; y < Constantes.ALTO; y += 40f) {
            fondo.rect(0, y, Constantes.ANCHO, 1f);
        }

        // Halos de neon
        float pulso = 0.5f
                + 0.5f * (float) Math.sin(relojFondo * 0.8f);

        halo(
                Constantes.ANCHO * 0.16f,
                Constantes.ALTO * 0.88f,
                180f,
                0.30f, 0.18f, 0.85f,
                0.10f + 0.05f * pulso);

        halo(
                Constantes.ANCHO * 0.88f,
                Constantes.ALTO * 0.60f,
                150f,
                0.10f, 0.65f, 0.85f,
                0.08f + 0.04f * (1f - pulso));

        halo(
                Constantes.ANCHO * 0.20f,
                Constantes.ALTO * 0.12f,
                170f,
                0.85f, 0.20f, 0.55f,
                0.07f + 0.04f * pulso);

        halo(
                Constantes.ANCHO * 0.75f,
                Constantes.ALTO * 0.20f,
                140f,
                0.20f, 0.85f, 0.55f,
                0.06f + 0.03f * (1f - pulso));

        fondo.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    private void halo(float cx, float cy, float radio,
                      float r, float g, float b, float alfa) {

        int pasos = 10;

        for (int i = pasos; i >= 1; i--) {

            float rr = radio * i / pasos;

            fondo.setColor(
                    r, g, b,
                    alfa * (1f - i / (float) (pasos + 1)));

            fondo.circle(cx, cy, rr, 40);
        }
    }

    @Override
    public void resize(int w, int h) {
        stage.getViewport().update(w, h, true);
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
    }

    @Override
    public void dispose() {
        fondo.dispose();
        stage.dispose();
    }

    protected Label crearTitulo(String texto) {

        Label l = new Label(texto, skin);

        l.setFontScale(Fuentes.escala(1.6f));

        return l;
    }

    protected Label crearSubtitulo(String texto) {

        Label l = new Label(texto, skin);

        l.setFontScale(Fuentes.escala(1.05f));
        l.setColor(0.78f, 0.88f, 1f, 1f);

        return l;
    }

    protected Table crearTarjeta(Color color, float pad) {

        Table t = new Table();

        t.setBackground(juego.panel(color));
        t.pad(pad);

        return t;
    }

    protected TextButton crearBoton(
            String texto, final Runnable accion) {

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

    protected TextButton crearBotonSecundario(
            String texto, final Runnable accion) {

        TextButton b = new TextButton(texto, skin);

        TextButton.TextButtonStyle base =
                skin.get(TextButton.TextButtonStyle.class);

        if (base != null) {

            TextButton.TextButtonStyle plano =
                    new TextButton.TextButtonStyle(base);

            plano.up = null;
            plano.over = null;
            plano.down = null;
            plano.disabled = null;

            plano.overFontColor =
                    new Color(0.65f, 0.85f, 1f, 1f);

            b.setStyle(plano);
        }

        b.addListener(new ChangeListener() {

            @Override
            public void changed(ChangeEvent event, Actor actor) {

                juego.audio.efecto(Efecto.CLIC);
                accion.run();
            }
        });

        return b;
    }

    protected Table crearPuntos(float tam) {

        Table fila = new Table();

        Color[] colores = {
            new Color(1f, 0.31f, 0.37f, 1f),
            new Color(0.27f, 0.67f, 1f, 1f),
            new Color(0.31f, 0.90f, 0.55f, 1f),
            new Color(1f, 0.65f, 0.27f, 1f),
            new Color(0.75f, 0.43f, 1f, 1f),
            new Color(0.35f, 0.92f, 0.96f, 1f)
        };

        for (Color c : colores) {

            fila.add(
                    new com.badlogic.gdx.scenes.scene2d.ui.Image(
                            juego.redondeado(c, 12)))
                    .size(tam)
                    .padLeft(3f)
                    .padRight(3f);
        }

        return fila;
    }
}
