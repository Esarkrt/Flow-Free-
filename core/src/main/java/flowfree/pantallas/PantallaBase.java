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

/**
 * Clase base ABSTRACTA de todas las pantallas (herencia): comportamiento comun de mostrar, ocultar y liberar recursos,
 * helpers de interfaz, sonido de clic en los botones y musica de fondo de cada pantalla.
 *
 * El fondo animado (degradado, rejilla y halos de neon) es comun a todas las pantallas para que
 * los menus tengan el mismo estilo que el tablero de juego.
 */
public abstract class PantallaBase implements Screen {
    protected final Main juego;
    protected final Skin skin;
    protected final Stage stage;
    private final ShapeRenderer fondo = new ShapeRenderer();
    private float relojFondo = 0f;

    protected PantallaBase(Main juego) {
        this.juego = juego;
        this.skin = juego.skin;
        this.stage = new Stage(new FitViewport(Constantes.ANCHO, Constantes.ALTO));
    }

    /** Cada pantalla arma aqui sus widgets (usando Idiomas.t para los textos). */
    protected abstract void construirUI();

    /** Pista de musica de la pantalla (null = no cambia la que suena). */
    protected String pistaMusica() { return null; }

    /** Pista de menu segun preferencias (sesion o global). */
    protected String pistaMenu() {
        if (flowfree.modelo.Sesion.activa()) return flowfree.modelo.Sesion.getPreferencias().getPistaMenu();
        return juego.prefsSinSesion.getPistaMenu();
    }

    /** Pista de mapa segun preferencias (sesion o global). */
    protected String pistaMapa() {
        if (flowfree.modelo.Sesion.activa()) return flowfree.modelo.Sesion.getPreferencias().getPistaMapa();
        return juego.prefsSinSesion.getPistaMapa();
    }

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
        if (pista == null) pista = pistaMenu();
        juego.audio.musica(pista);
    }

    @Override
    public void render(float delta) {
        dibujarFondo(delta);
        stage.act(delta);
        stage.draw();
    }

    /** Fondo comun: degradado, rejilla tenue y halos de color que respiran. */
    protected void dibujarFondo(float delta) {
        relojFondo += delta;
        ScreenUtils.clear(0.03f, 0.04f, 0.10f, 1f);
        stage.getViewport().apply();
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        fondo.setProjectionMatrix(stage.getCamera().combined);
        fondo.begin(ShapeRenderer.ShapeType.Filled);

        // degradado vertical
        int bandas = 36;
        for (int i = 0; i < bandas; i++) {
            float t = i / (float) (bandas - 1);
            fondo.setColor(0.03f + 0.10f * t, 0.04f + 0.06f * t, 0.10f + 0.20f * t, 1f);
            fondo.rect(0, Constantes.ALTO * i / bandas, Constantes.ANCHO, Constantes.ALTO / bandas + 1f);
        }

        // rejilla tenue, como el tablero
        fondo.setColor(1f, 1f, 1f, 0.030f);
        for (float x = 0; x < Constantes.ANCHO; x += 40f) fondo.rect(x, 0, 1f, Constantes.ALTO);
        for (float y = 0; y < Constantes.ALTO; y += 40f) fondo.rect(0, y, Constantes.ANCHO, 1f);

        // halos de neon
        float pulso = 0.5f + 0.5f * (float) Math.sin(relojFondo * 0.8f);
        halo(Constantes.ANCHO * 0.16f, Constantes.ALTO * 0.88f, 180f, 0.30f, 0.18f, 0.85f, 0.10f + 0.05f * pulso);
        halo(Constantes.ANCHO * 0.88f, Constantes.ALTO * 0.60f, 150f, 0.10f, 0.65f, 0.85f, 0.08f + 0.04f * (1f - pulso));
        halo(Constantes.ANCHO * 0.20f, Constantes.ALTO * 0.12f, 170f, 0.85f, 0.20f, 0.55f, 0.07f + 0.04f * pulso);
        halo(Constantes.ANCHO * 0.75f, Constantes.ALTO * 0.20f, 140f, 0.20f, 0.85f, 0.55f, 0.06f + 0.03f * (1f - pulso));

        fondo.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    /** Halo radial: varias circunferencias concentricas con alfa decreciente. */
    private void halo(float cx, float cy, float radio, float r, float g, float b, float alfa) {
        int pasos = 10;
        for (int i = pasos; i >= 1; i--) {
            float rr = radio * i / pasos;
            fondo.setColor(r, g, b, alfa * (1f - i / (float) (pasos + 1)));
            fondo.circle(cx, cy, rr, 40);
        }
    }

    @Override public void resize(int w, int h) { stage.getViewport().update(w, h, true); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        fondo.dispose();
        stage.dispose();
    }

    // ---------- helpers ----------
    protected Label crearTitulo(String texto) {
        Label l = new Label(texto, skin);
        l.setFontScale(1.6f);
        return l;
    }

    protected Label crearSubtitulo(String texto) {
        Label l = new Label(texto, skin);
        l.setFontScale(1.05f);
        l.setColor(0.78f, 0.88f, 1f, 1f);
        return l;
    }

    /** Tarjeta redondeada con degradado; el contenido se agrega a la tabla devuelta. */
    protected Table crearTarjeta(Color color, float pad) {
        Table t = new Table();
        t.setBackground(juego.panel(color));
        t.pad(pad);
        return t;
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

    /** Boton secundario (sin fondo), para acciones como cambiar idioma o salir. */
    protected TextButton crearBotonSecundario(String texto, final Runnable accion) {
        TextButton b = new TextButton(texto, skin);
        TextButton.TextButtonStyle base = skin.get(TextButton.TextButtonStyle.class);
        if (base != null) {
            TextButton.TextButtonStyle plano = new TextButton.TextButtonStyle(base);
            plano.up = null;
            plano.over = null;
            plano.down = null;
            plano.disabled = null;
            plano.overFontColor = new com.badlogic.gdx.graphics.Color(0.65f, 0.85f, 1f, 1f);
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

    /** Fila de puntos de colores (detalle decorativo tomado del tablero). */
    protected Table crearPuntos(float tam) {
        Table fila = new Table();
        Color[] colores = {
            new Color(1f, 0.31f, 0.37f, 1f), new Color(0.27f, 0.67f, 1f, 1f),
            new Color(0.31f, 0.90f, 0.55f, 1f), new Color(1f, 0.65f, 0.27f, 1f),
            new Color(0.75f, 0.43f, 1f, 1f), new Color(0.35f, 0.92f, 0.96f, 1f)
        };
        for (Color c : colores) {
            fila.add(new com.badlogic.gdx.scenes.scene2d.ui.Image(juego.redondeado(c, 12)))
                    .size(tam).padLeft(3f).padRight(3f);
        }
        return fila;
    }
}
