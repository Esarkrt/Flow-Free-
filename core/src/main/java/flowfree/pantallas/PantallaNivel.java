package flowfree.pantallas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import flowfree.Main;
import flowfree.audio.Efecto;
import flowfree.audio.Pistas;
import flowfree.juego.ControladorNivel;
import flowfree.juego.Geometria;
import flowfree.juego.OyenteNivel;
import flowfree.juego.ResumenNivel;
import flowfree.modelo.Partida;
import flowfree.modelo.Preferencias;
import flowfree.modelo.Sesion;
import flowfree.niveles.NivelBase;
import flowfree.niveles.Niveles;
import flowfree.persistencia.GestorUsuarios;
import flowfree.util.Avatares;
import flowfree.util.Constantes;
import flowfree.util.Formato;
import flowfree.util.Fuentes;
import static flowfree.util.Idiomas.t;

// Pantalla de nivel: dibuja y envía eventos al controlador.
public class PantallaNivel extends PantallaBase {

    private final Partida partida;
    private final int numeroNivel;
    private final NivelBase nivel;
    private final ShapeRenderer sr = new ShapeRenderer();
    private final DibujanteShapes dibujante = new DibujanteShapes(sr);
    private final Geometria geometria;
    private final ControladorNivel controlador;

    private Label lblNivel, lblMovs, lblPct, lblTiempo, lblVidas, lblFallos, lblPuntaje, lblMensaje;
    private Table panel;                         // pausa o resultado, encima de todo
    private boolean trazando = false;
    private int ultimaF = -1, ultimaC = -1;      // ultima casilla enviada al hilo de logica
    private float destello = 0f;                 // flash rojo cuando se comete un fallo
    private volatile boolean liberada = false;
    private boolean usarTeclado = false;
    private int cursorF = 0, cursorC = 0;
    private boolean cursorEnTablero = false;

    private final OyenteNivel oyente = new OyenteNivel() {
        @Override
        public void alGanar(final ResumenNivel r) {
            Gdx.app.postRunnable(new Runnable() {
                @Override
                public void run() {
                    if (!liberada) {
                        mostrarVictoria(r);
                    }
                }
            });
        }

        @Override
        public void alPerder(final String claveMotivo) {
            Gdx.app.postRunnable(new Runnable() {
                @Override
                public void run() {
                    if (!liberada) {
                        mostrarDerrota(claveMotivo);
                    }
                }
            });
        }

        @Override
        public void alEfecto(final Efecto e) {
            juego.audio.efecto(e);
            if (e == Efecto.FALLO) {
                Gdx.app.postRunnable(new Runnable() {
                    @Override
                    public void run() {
                        if (!liberada) {
                            destello = 0.55f;
                        }
                    }
                });
            }
        }
    };

    public PantallaNivel(Main juego, Partida partida, int numeroNivel) {
        super(juego);
        this.partida = partida;
        this.numeroNivel = numeroNivel;
        this.nivel = Niveles.crear(numeroNivel);
        float lado = Constantes.ANCHO - 40f;
        this.geometria = new Geometria(nivel.getTamano(), (Constantes.ANCHO - lado) / 2f,
                (Constantes.ALTO - lado) / 2f - Constantes.ALTO * 0.06f, lado);
        this.controlador = new ControladorNivel(partida, nivel, juego.mensajes, oyente, ControladorNivel.AUTOGUARDADO_MS);
    }

    @Override
    protected String pistaMusica() {
        return Pistas.deNivel(numeroNivel);
    }

    @Override
    protected void construirUI() {
        Table raiz = new Table();
        raiz.setFillParent(true);
        raiz.top().pad(10);

        lblNivel = new Label(t("nivel.titulo", numeroNivel), skin);
        lblNivel.setFontScale(Fuentes.escala(1.3f));
        lblMovs = new Label("", skin);
        lblPct = new Label("", skin);
        lblTiempo = new Label("", skin);
        lblVidas = new Label("", skin);
        lblFallos = new Label("", skin);
        lblPuntaje = new Label("", skin);
        lblMensaje = new Label("", skin);
        lblMensaje.setColor(1f, 0.85f, 0.4f, 1f);
        lblMensaje.setAlignment(Align.center);

        Table cabecera = new Table();
        cabecera.add(Avatares.crear(juego, Sesion.getPerfil().getAvatar(), Sesion.getPerfil().getUsuario())).size(44).padRight(10);
        cabecera.add(new Label("@" + Sesion.getPerfil().getUsuario(), skin)).left().expandX();
        cabecera.add(crearBoton(t("hud.pausa"), this::pausar)).width(110).height(44);
        raiz.add(cabecera).fillX().colspan(3).padBottom(4).row();

        raiz.add(lblNivel).colspan(3).padBottom(2).row();
        raiz.add(lblMovs).expandX();
        raiz.add(lblPct).expandX();
        raiz.add(lblTiempo).expandX().row();
        raiz.add(lblVidas).expandX();
        raiz.add(lblFallos).expandX();
        raiz.add(lblPuntaje).expandX().row();
        raiz.add(lblMensaje).colspan(3).padTop(4).row();
        raiz.add().expandY().colspan(3).row();

        Table abajo = new Table();
        abajo.center();
        abajo.add(crearBoton(t("nivel.deshacer"), () -> controlador.deshacer())).width(150).height(54).pad(4);
        abajo.add(crearBoton(t("nivel.reiniciar"), this::reiniciarNivel)).width(150).height(54).pad(4);
        raiz.add(abajo).colspan(3).padBottom(8);

        stage.addActor(raiz);
        actualizarHud();
    }

    private void actualizarHud() {
        if (lblMovs == null) {
            return;
        }
        lblMovs.setText(t("nivel.movimientos", controlador.getTablero().getMovimientos()));
        lblPct.setText(t("nivel.completado", controlador.getTablero().porcentaje()));
        lblTiempo.setText(t("nivel.tiempo", Formato.tiempo(controlador.getSegundosMostrados())));
        lblVidas.setText(t("hud.vidas", controlador.getVidasRestantes()));
        lblFallos.setText(t("nivel.fallos", controlador.getTablero().getFallos()));
        int fallos = controlador.getTablero().getFallos();
        lblFallos.setColor(fallos > 0 ? 1f : 1f, fallos > 0 ? 0.55f : 1f, fallos > 0 ? 0.55f : 1f, 1f);
        lblPuntaje.setText(t("hud.puntaje", partida.getPuntaje()));
        String clave = controlador.getMensajes().actualizar(System.currentTimeMillis());    // cola de mensajes
        lblMensaje.setText(clave == null ? "" : t(clave));
    }

    // ---------------------------------------------------------------- pausa
    private Table nuevoPanel() {
        Table p = new Table();
        p.setFillParent(true);
        p.setBackground(juego.fondo(new Color(0f, 0f, 0f, 0.88f)));
        return p;
    }

    private void cerrarPanel() {
        if (panel != null) {
            panel.remove();
            panel = null;
        }
    }

    private void pausar() {
        if (controlador.isTerminado() || controlador.isPausado()) {
            return;
        }
        controlador.pausar();                             // pausa los 3 hilos: el tiempo y la logica se detienen
        mostrarPausa(false);
    }

    private void mostrarPausa(boolean audio) {
        cerrarPanel();
        Table p = nuevoPanel();
        if (!audio) {
            p.add(crearTitulo(t("pausa.titulo"))).padBottom(24).row();
            p.add(crearBoton(t("pausa.reanudar"), this::reanudar)).width(320).height(56).pad(5).row();
            p.add(crearBoton(t("pausa.reiniciar"), () -> {
                reiniciarNivel();
                controlador.reanudar();
            })).width(320).height(56).pad(5).row();
            p.add(crearBoton(t("pausa.audio"), () -> mostrarPausa(true))).width(320).height(56).pad(5).row();
            p.add(crearBoton(t("pausa.guardar"), this::guardarYSalir)).width(320).height(56).pad(5);
        } else {
            final Preferencias pr = Sesion.getPreferencias();
            p.add(crearTitulo(t("pausa.audio"))).padBottom(20).row();
            p.add(new Label(t("config.audio.musica", Math.round(pr.getVolumenMusica() * 100)), skin)).row();
            Table fm = new Table();
            fm.add(crearBoton("-", () -> {
                pr.setVolumenMusica(redondear(
                        pr.getVolumenMusica() - 0.1f));

                GestorUsuarios.guardarSesion();
                juego.audio.actualizarPreferencias();
                mostrarPausa(true);

            })).width(100).height(50).pad(4);

            fm.add(crearBoton("+", () -> {
                pr.setVolumenMusica(redondear(
                        pr.getVolumenMusica() + 0.1f));

                GestorUsuarios.guardarSesion();
                juego.audio.actualizarPreferencias();
                mostrarPausa(true);

            })).width(100).height(50).pad(4);
            p.add(fm).padBottom(14).row();
            p.add(new Label(t("config.audio.efectos", Math.round(pr.getVolumenEfectos() * 100)), skin)).row();
            Table fe = new Table();
            fe.add(crearBoton("-", () -> {
                pr.setVolumenEfectos(redondear(pr.getVolumenEfectos() - 0.1f));
                GestorUsuarios.guardarSesion();
                mostrarPausa(true);
            })).width(100).height(50).pad(4);
            fe.add(crearBoton("+", () -> {
                pr.setVolumenEfectos(redondear(pr.getVolumenEfectos() + 0.1f));
                GestorUsuarios.guardarSesion();
                mostrarPausa(true);
            })).width(100).height(50).pad(4);
            p.add(fe).padBottom(14).row();

            p.add(crearBoton(t("config.audio.silenciar_efectos")
                    + (pr.isSilenciarEfectos() ? "  [X]" : "  [ ]"),
                    () -> {
                        pr.setSilenciarEfectos(!pr.isSilenciarEfectos());
                        GestorUsuarios.guardarSesion();
                        juego.audio.actualizarPreferencias();
                        mostrarPausa(true);
                    })).width(320).height(46).pad(4).row();

            p.add(crearBoton(t("config.audio.silenciar_musica")
                    + (pr.isSilenciarMusica() ? "  [X]" : "  [ ]"),
                    () -> {
                        pr.setSilenciarMusica(!pr.isSilenciarMusica());
                        GestorUsuarios.guardarSesion();
                        juego.audio.actualizarPreferencias();
                        mostrarPausa(true);
                    })).width(320).height(46).pad(4).row();

            p.add(crearBoton(t("config.audio.silenciar_todo")
                    + (pr.isSilenciarTodo() ? "  [X]" : "  [ ]"),
                    () -> {
                        pr.setSilenciarTodo(!pr.isSilenciarTodo());
                        GestorUsuarios.guardarSesion();
                        juego.audio.actualizarPreferencias();
                        mostrarPausa(true);
                    })).width(320).height(46).pad(4).row();

            p.add(crearBoton(t("nivel.regresar"), () -> mostrarPausa(false))).width(320).height(52).padTop(14);
        }
        panel = p;
        stage.addActor(p);
    }

    private static float redondear(float v) {
        return Math.round(Math.max(0f, Math.min(1f, v)) * 10f) / 10f;
    }

    private void reanudar() {
        cerrarPanel();
        controlador.reanudar();
    }

    private void reiniciarNivel() {
        cerrarPanel();
        controlador.reiniciar();
        lblMensaje.setText("");
        juego.audio.detenerMusica();
        juego.audio.musica(pistaMusica());
    }

    private void guardarYSalir() {
        controlador.detener();                            // detiene los hilos y guarda el progreso
        juego.nav.regresar();
    }

    private void volverAlMapa() {
        controlador.detener();
        juego.nav.regresar();
    }

    /**
     * Al terminar el juego: estadisticas y ranking ya actualizados, con regreso
     * directo al menu.
     */
    private void verEstadisticasFinales() {
        controlador.detener();
        Gdx.app.postRunnable(new Runnable() {
            @Override
            public void run() {
                juego.nav.reiniciarCon(new PantallaMenu(juego));
                juego.nav.avanzar(new PantallaEstadisticas(juego));
            }
        });
    }

    // ---------------------------------------------------------------- victoria y derrota (en el hilo grafico)
    private Label etiqueta(String texto, float r, float g, float b) {
        Label l = new Label(texto, skin);
        l.setColor(r, g, b, 1f);
        l.setWrap(true);
        l.setAlignment(Align.center);
        return l;
    }

    private void mostrarVictoria(ResumenNivel r) {
        cerrarPanel();
        Table p = nuevoPanel();
        p.add(crearTitulo(t("resultado.victoria.titulo"))).padBottom(18).row();
        p.add(new Label(t("resultado.tiempo", Formato.tiempo(r.segundos)), skin)).row();
        p.add(new Label(t("resultado.movimientos", r.movimientos, r.ideales), skin)).row();
        p.add(new Label(t("resultado.fallos", r.fallos), skin)).row();
        p.add(new Label(t("resultado.puntaje", r.puntaje), skin)).padTop(6).row();
        p.add(new Label(t("resultado.estrellas", r.estrellas), skin)).row();
        if (r.nuevoRecord) {
            p.add(etiqueta(t("resultado.record"), 1f, 0.85f, 0.2f)).width(360).padTop(8).row();
        }
        if (r.juegoCompletado) {
            p.add(etiqueta(t("resultado.completado"), 0.55f, 0.95f, 0.55f)).width(360).padTop(10).row();
            p.add(crearBoton(t("resultado.estadisticas"), this::verEstadisticasFinales)).width(320).height(56).padTop(10).row();
        }
        p.add(crearBoton(t("resultado.mapa"), this::volverAlMapa)).width(320).height(56).padTop(22).row();
        p.add(crearBoton(t("resultado.reintentar"), this::reiniciarNivel)).width(320).height(56).padTop(6);
        panel = p;
        stage.addActor(p);
    }

    private void mostrarDerrota(String claveMotivo) {
        cerrarPanel();
        Table p = nuevoPanel();
        p.add(crearTitulo(t("resultado.derrota.titulo"))).padBottom(14).row();
        p.add(etiqueta(t(claveMotivo), 1f, 0.45f, 0.45f)).width(360).padBottom(20).row();
        p.add(crearBoton(t("resultado.reintentar"), this::reiniciarNivel)).width(320).height(56).pad(5).row();
        p.add(crearBoton(t("resultado.mapa"), this::volverAlMapa)).width(320).height(56).pad(5);
        panel = p;
        stage.addActor(p);
    }

    // ---------------------------------------------------------------- ciclo de vida
    @Override
    public void show() {
        super.show();
        Gdx.input.setInputProcessor(new InputMultiplexer(stage, entrada));
        Preferencias pr = Sesion.getPreferencias();
        usarTeclado = pr != null && "teclado".equals(pr.getControles());
        cursorF = 0;
        cursorC = 0;
        cursorEnTablero = true;
        controlador.iniciar();
    }

    @Override
    public void hide() {
        controlador.detener();
    }

    private final InputAdapter entrada = new InputAdapter() {
        @Override
        public boolean keyDown(int keycode) {
            if (controlador.isTerminado() || controlador.isPausado()) {
                return false;
            }
            if (!usarTeclado) {
                return false;
            }
            if (keycode == Input.Keys.ESCAPE) {
                pausar();
                return true;
            }
            int n = nivel.getTamano();
            boolean moved = false;
            if (keycode == Input.Keys.LEFT) {
                cursorC = Math.max(0, cursorC - 1);
                moved = true;
            } else if (keycode == Input.Keys.RIGHT) {
                cursorC = Math.min(n - 1, cursorC + 1);
                moved = true;
            } else if (keycode == Input.Keys.UP) {
                cursorF = Math.max(0, cursorF - 1);
                moved = true;
            } else if (keycode == Input.Keys.DOWN) {
                cursorF = Math.min(n - 1, cursorF + 1);
                moved = true;
            }
            if (moved) {
                cursorEnTablero = true;
                if (trazando) {
                    if (cursorF != ultimaF || cursorC != ultimaC) {
                        ultimaF = cursorF;
                        ultimaC = cursorC;
                        controlador.trazoMover(cursorF, cursorC);
                    }
                }
                return true;
            }
            if (keycode == Input.Keys.ENTER || keycode == Input.Keys.SPACE) {
                if (!trazando) {
                    trazando = true;
                    ultimaF = cursorF;
                    ultimaC = cursorC;
                    controlador.trazoInicio(cursorF, cursorC);
                } else {
                    trazando = false;
                    controlador.trazoFin();
                }
                return true;
            }
            return false;
        }

        @Override
        public boolean touchDown(int sx, int sy, int pointer, int button) {
            if (controlador.isTerminado() || controlador.isPausado()) {
                return false;
            }
            Vector2 v = stage.getViewport().unproject(new Vector2(sx, sy));
            int[] rc = geometria.celdaDe(v.x, v.y);
            if (rc == null) {
                return false;
            }
            cursorF = rc[0];
            cursorC = rc[1];
            cursorEnTablero = true;
            trazando = true;
            ultimaF = rc[0];
            ultimaC = rc[1];
            controlador.trazoInicio(rc[0], rc[1]);
            return true;
        }

        @Override
        public boolean touchDragged(int sx, int sy, int pointer) {
            if (!trazando) {
                return false;
            }
            Vector2 v = stage.getViewport().unproject(new Vector2(sx, sy));
            int[] rc = geometria.celdaAjustada(v.x, v.y);
            if (rc[0] != ultimaF || rc[1] != ultimaC) {
                ultimaF = rc[0];
                ultimaC = rc[1];
                cursorF = rc[0];
                cursorC = rc[1];
                controlador.trazoMover(rc[0], rc[1]);
            }
            return true;
        }

        @Override
        public boolean touchUp(int sx, int sy, int pointer, int button) {
            if (!trazando) {
                return false;
            }
            trazando = false;
            controlador.trazoFin();
            return true;
        }
    };

    @Override
    public void render(float delta) {
        ScreenUtils.clear(Constantes.COLOR_FONDO);
        stage.getViewport().apply();
        if (!controlador.isPausado() && !controlador.isTerminado()) {
            controlador.getJuego().actualizar(delta);
        }
        if (!controlador.isPausado()) {
            sr.setProjectionMatrix(stage.getCamera().combined);
            Gdx.gl.glEnable(GL20.GL_BLEND);
            Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
            // halo detrás del tablero (estilo móvil)
            float pad = 10f;
            float ladoTab = geometria.lado();
            sr.begin(ShapeRenderer.ShapeType.Filled);
            sr.setColor(0.10f, 0.12f, 0.28f, 0.55f);
            sr.rect(geometria.x0 - pad, geometria.y0 - pad, ladoTab + pad * 2f, ladoTab + pad * 2f);
            sr.end();
            sr.begin(ShapeRenderer.ShapeType.Filled);
            controlador.getJuego().dibujar(dibujante, geometria);
            sr.end();
            if (usarTeclado && cursorEnTablero) {
                sr.begin(ShapeRenderer.ShapeType.Line);
                Gdx.gl.glLineWidth(3f);
                float tam = geometria.cs;
                float px = geometria.x0 + cursorC * tam;
                float py = geometria.y0 + (nivel.getTamano() - 1 - cursorF) * tam;
                sr.setColor(1f, 1f, 0.2f, 1f);
                sr.rect(px + 2f, py + 2f, tam - 4f, tam - 4f);
                Gdx.gl.glLineWidth(1f);
                sr.end();
            }
            Gdx.gl.glDisable(GL20.GL_BLEND);
        }
        actualizarHud();
        stage.act(delta);
        stage.draw();

        // destello rojo al fallar: refuerza el aviso visual del contador
        if (destello > 0f) {
            destello = Math.max(0f, destello - delta * 1.8f);
            Gdx.gl.glEnable(GL20.GL_BLEND);
            Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
            sr.setProjectionMatrix(stage.getCamera().combined);
            sr.begin(ShapeRenderer.ShapeType.Filled);
            sr.setColor(1f, 0.16f, 0.22f, destello * 0.5f);
            sr.rect(0f, 0f, Constantes.ANCHO, Constantes.ALTO);
            sr.end();
            Gdx.gl.glDisable(GL20.GL_BLEND);
        }
    }

    @Override
    public void dispose() {
        liberada = true;
        controlador.detener();
        sr.dispose();
        super.dispose();
    }
}
