package flowfree.pantallas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import flowfree.Main;
import flowfree.modelo.Partida;
import flowfree.util.Constantes;
import static flowfree.util.Idiomas.t;

/** Mapa de niveles: 5 nodos unidos por un camino. Bloqueado, disponible (late) o completado (con estrellas). */
public class PantallaMapa extends PantallaBase {
    // posicion de cada nivel como fraccion del area del mapa (x, y)
    private static final float[][] POS = { {0.28f, 0.06f}, {0.72f, 0.27f}, {0.28f, 0.48f}, {0.72f, 0.69f}, {0.50f, 0.90f} };
    private static final float RADIO = 40f;

    private final Partida partida;
    private final ShapeRenderer sr = new ShapeRenderer();
    private final float areaY0 = 150f;
    private final float areaH = Constantes.ALTO - 150f - 180f;
    private float reloj = 0f;
    private Label lblMensaje;
    private long bloqueadoHasta = 0;

    public PantallaMapa(Main juego, Partida partida) {
        super(juego);
        this.partida = partida;
    }

    private float nx(int i) { return Constantes.ANCHO * POS[i][0]; }
    private float ny(int i) { return areaY0 + areaH * POS[i][1]; }

    @Override
    protected void construirUI() {
        Table raiz = new Table();
        raiz.setFillParent(true);
        raiz.top().pad(16);
        raiz.add(crearTitulo(t("mapa.titulo"))).padBottom(4).row();
        raiz.add(new Label(t("mapa.partida", partida.getSlot(), partida.getPuntaje()), skin)).padBottom(4).row();
        lblMensaje = new Label("", skin);
        lblMensaje.setColor(1f, 0.85f, 0.4f, 1f);
        lblMensaje.setAlignment(Align.center);
        raiz.add(lblMensaje).row();
        raiz.add().expandY().row();
        raiz.add(crearBoton(t("nivel.regresar"), () -> juego.nav.regresar())).width(320).height(52).padBottom(10);
        stage.addActor(raiz);

        // numero de cada nivel sobre su nodo
        for (int i = 0; i < Partida.TOTAL_NIVELES; i++) {
            Label l = new Label(String.valueOf(i + 1), skin);
            l.setFontScale(1.6f);
            l.pack();
            l.setPosition(nx(i) - l.getWidth() / 2f, ny(i) - l.getHeight() / 2f);
            l.setTouchable(Touchable.disabled);
            stage.addActor(l);
        }
    }

    @Override
    public void show() {
        super.show();
        Gdx.input.setInputProcessor(new InputMultiplexer(stage, entrada));
    }

    private final InputAdapter entrada = new InputAdapter() {
        @Override
        public boolean touchDown(int sx, int sy, int pointer, int button) {
            Vector2 v = stage.getViewport().unproject(new Vector2(sx, sy));
            for (int i = 0; i < Partida.TOTAL_NIVELES; i++) {
                float dx = v.x - nx(i), dy = v.y - ny(i);
                if (dx * dx + dy * dy <= (RADIO + 10) * (RADIO + 10)) {
                    if (partida.estaDesbloqueado(i + 1)) {
                        juego.nav.avanzar(new PantallaNivel(juego, partida, i + 1));
                    } else {
                        lblMensaje.setText(t("mapa.bloqueado"));
                        bloqueadoHasta = System.currentTimeMillis() + 2000;
                    }
                    return true;
                }
            }
            return false;
        }
    };

    @Override
    public void render(float delta) {
        reloj += delta;
        long ahora = System.currentTimeMillis();
        String m = juego.mensajes.actualizar(ahora);          // cola de mensajes: "nivel desbloqueado", "nuevo record"...
        if (m != null) lblMensaje.setText(t(m));
        else if (ahora > bloqueadoHasta) lblMensaje.setText("");
        ScreenUtils.clear(Constantes.COLOR_FONDO);
        stage.getViewport().apply();
        dibujarMapa();
        stage.act(delta);
        stage.draw();
    }

    private void dibujarMapa() {
        sr.setProjectionMatrix(stage.getCamera().combined);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        sr.begin(ShapeRenderer.ShapeType.Filled);

        // caminos: se iluminan cuando el nivel siguiente ya esta desbloqueado
        for (int i = 0; i < Partida.TOTAL_NIVELES - 1; i++) {
            boolean encendido = partida.estaDesbloqueado(i + 2);
            float x1 = nx(i), y1 = ny(i), x2 = nx(i + 1), y2 = ny(i + 1);
            if (encendido) {
                sr.setColor(0.67f, 0.94f, 0.59f, 1f);
                sr.rectLine(x1, y1, x2, y2, 7f);
            } else {
                sr.setColor(0.25f, 0.30f, 0.36f, 1f);
                float len = (float) Math.hypot(x2 - x1, y2 - y1);
                int puntos = (int) (len / 24f);
                for (int k = 1; k < puntos; k++) {
                    float f = k / (float) puntos;
                    sr.circle(x1 + (x2 - x1) * f, y1 + (y2 - y1) * f, 4f, 8);
                }
            }
        }

        // nodos
        for (int i = 0; i < Partida.TOTAL_NIVELES; i++) {
            int nivel = i + 1;
            float cx = nx(i), cy = ny(i);
            boolean completado = partida.estaCompletado(nivel);
            boolean disponible = partida.estaDesbloqueado(nivel) && !completado;
            float r = RADIO;
            if (disponible) r *= 1f + 0.07f * (float) Math.sin(reloj * 4f);          // late para invitar a jugarlo
            Color base = completado ? new Color(0.18f, 0.80f, 0.44f, 1f)
                       : disponible ? new Color(0.95f, 0.70f, 0.20f, 1f)
                       : new Color(0.28f, 0.31f, 0.38f, 1f);
            sr.setColor(base);
            sr.circle(cx, cy, r, 32);
            sr.setColor(base.r * 0.55f, base.g * 0.55f, base.b * 0.55f, 1f);
            sr.circle(cx, cy, r * 0.78f, 32);
            if (completado) {
                for (int k = 0; k < 3; k++) {
                    estrella(cx + (k - 1) * 30f, cy - RADIO - 22f, 12f, k < partida.getEstrellas(nivel));
                }
            }
        }
        sr.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    /** Estrella de 5 puntas hecha con triangulos. */
    private void estrella(float cx, float cy, float R, boolean llena) {
        sr.setColor(llena ? new Color(1f, 0.85f, 0.2f, 1f) : new Color(0.25f, 0.27f, 0.32f, 1f));
        float r = R * 0.45f;
        for (int k = 0; k < 10; k++) {
            double a1 = Math.PI / 2 + k * Math.PI / 5, a2 = Math.PI / 2 + (k + 1) * Math.PI / 5;
            float r1 = (k % 2 == 0) ? R : r, r2 = ((k + 1) % 2 == 0) ? R : r;
            sr.triangle(cx, cy,
                    cx + (float) Math.cos(a1) * r1, cy + (float) Math.sin(a1) * r1,
                    cx + (float) Math.cos(a2) * r2, cy + (float) Math.sin(a2) * r2);
        }
    }

    @Override
    public void dispose() {
        sr.dispose();
        super.dispose();
    }

    @Override
    protected String pistaMusica() { return pistaMapa(); }
}
