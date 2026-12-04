package flowfree.pantallas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.CheckBox;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import flowfree.Main;
import flowfree.modelo.Preferencias;
import flowfree.modelo.Sesion;
import flowfree.persistencia.GestorUsuarios;
import flowfree.persistencia.ResultadoLogin;
import flowfree.util.Idiomas;
import static flowfree.util.Idiomas.t;

/** Inicio de sesión: diseño moderno y claro. */
public class PantallaLogin extends PantallaBase {
    private TextField tfUsuario, tfClave;
    private CheckBox cbVer;
    private Label lblError;
    private Label lblVolMusica, lblVolEfectos;
    private float volMusica = 0.7f, volEfectos = 0.8f;

    private String usuarioGuardado = "", claveGuardada = "", errorGuardado = "";
    private boolean verClave = false;

    public PantallaLogin(Main juego) {
        super(juego);
    }

    @Override
    protected void reconstruir() {
        if (tfUsuario != null) {
            usuarioGuardado = tfUsuario.getText();
            claveGuardada = tfClave.getText();
            verClave = cbVer.isChecked();
            errorGuardado = "";
        }
        super.reconstruir();
    }

    private static float redondear(float v) { return Math.round(Math.max(0f, Math.min(1f, v)) * 10f) / 10f; }

    private void actualizarVols() {
        if (lblVolMusica != null) lblVolMusica.setText(t("config.audio.musica", Math.round(volMusica * 100)));
        if (lblVolEfectos != null) lblVolEfectos.setText(t("config.audio.efectos", Math.round(volEfectos * 100)));
    }

    private void setVolMusica(float v) {
        volMusica = redondear(v);
        if (Sesion.activa()) {
            Sesion.getPreferencias().setVolumenMusica(volMusica);
            GestorUsuarios.guardarSesion();
        } else {
            juego.prefsSinSesion.setVolumenMusica(volMusica);
            juego.guardarPrefsGlobal();
        }
        actualizarVols();
    }

    private void setVolEfectos(float v) {
        volEfectos = redondear(v);
        if (Sesion.activa()) {
            Sesion.getPreferencias().setVolumenEfectos(volEfectos);
            GestorUsuarios.guardarSesion();
        } else {
            juego.prefsSinSesion.setVolumenEfectos(volEfectos);
            juego.guardarPrefsGlobal();
        }
        actualizarVols();
    }

    @Override
    protected void construirUI() {
        if (Sesion.activa()) {
            Preferencias pr = Sesion.getPreferencias();
            volMusica = pr.getVolumenMusica();
            volEfectos = pr.getVolumenEfectos();
        } else {
            volMusica = juego.prefsSinSesion.getVolumenMusica();
            volEfectos = juego.prefsSinSesion.getVolumenEfectos();
        }
        Table raiz = new Table();
        raiz.setFillParent(true);
        raiz.top().padTop(26f);

        Label marca = new Label(t("app.titulo"), skin);
        marca.setFontScale(2.05f);
        marca.setColor(0.96f, 0.98f, 1f, 1f);
        raiz.add(marca).padBottom(2f).row();
        raiz.add(crearPuntos(13f)).padBottom(16f).row();

        Table tarSombra = new Table();
        tarSombra.setBackground(juego.sombra());
        tarSombra.pad(4f);
        Table tarjeta = crearTarjeta(new Color(0.13f, 0.15f, 0.38f, 0.97f), 20f);

        Label titulo = crearTitulo(t("login.titulo"));
        titulo.setColor(1f, 1f, 0.95f, 1f);
        tarjeta.add(titulo).padBottom(6f).row();
        Label subt = crearSubtitulo(t("app.tagline"));
        subt.setFontScale(0.86f);
        subt.setAlignment(Align.center);
        tarjeta.add(subt).width(360f).padBottom(16f).row();

        tfUsuario = new TextField(usuarioGuardado, skin);
        tfUsuario.setMessageText(t("login.usuario"));
        tfUsuario.setMaxLength(20);

        tfClave = new TextField(claveGuardada, skin);
        tfClave.setMessageText(t("login.clave"));
        tfClave.setPasswordCharacter('*');
        tfClave.setPasswordMode(!verClave);

        cbVer = new CheckBox(" " + t("login.ver"), skin);
        cbVer.setChecked(verClave);
        cbVer.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                tfClave.setPasswordMode(!cbVer.isChecked());
            }
        });

        lblError = new Label(errorGuardado, skin);
        lblError.setColor(1f, 0.65f, 0.65f, 1f);
        lblError.setWrap(true);
        lblError.setAlignment(Align.center);

        tarjeta.add(tfUsuario).width(360f).height(50f).padBottom(10f).row();
        tarjeta.add(tfClave).width(360f).height(50f).padBottom(10f).row();
        tarjeta.add(cbVer).left().padBottom(8f).row();

        lblVolMusica = new Label(t("config.audio.musica", Math.round(volMusica * 100)), skin);
        lblVolMusica.setWrap(true);
        lblVolMusica.setAlignment(Align.left);
        Table fm = new Table();
        fm.add(crearBoton("-", () -> setVolMusica(volMusica - 0.1f))).width(55f).height(36f).pad(2f);
        fm.add(crearBoton("+", () -> setVolMusica(volMusica + 0.1f))).width(55f).height(36f).pad(2f);
        tarjeta.add(lblVolMusica).width(360f).left().padTop(2f).row();
        tarjeta.add(fm).left().padBottom(2f).row();

        lblVolEfectos = new Label(t("config.audio.efectos", Math.round(volEfectos * 100)), skin);
        lblVolEfectos.setWrap(true);
        lblVolEfectos.setAlignment(Align.left);
        Table fe = new Table();
        fe.add(crearBoton("-", () -> setVolEfectos(volEfectos - 0.1f))).width(55f).height(36f).pad(2f);
        fe.add(crearBoton("+", () -> setVolEfectos(volEfectos + 0.1f))).width(55f).height(36f).pad(2f);
        tarjeta.add(lblVolEfectos).width(360f).left().padTop(2f).row();
        tarjeta.add(fe).left().padBottom(6f).row();

        tarjeta.add(lblError).width(360f).minHeight(30f).padBottom(8f).row();
        tarjeta.add(crearBoton(t("login.ingresar"), this::ingresar)).width(340f).height(60f).pad(6f).row();
        tarjeta.add(crearBoton(t("login.crear"), () -> juego.nav.avanzar(new PantallaRegistro(juego))))
                .width(340f).height(60f).pad(6f).row();

        Table inferior = new Table();
        inferior.add(crearBoton(t("login.idioma"), () -> {
            Idiomas.cargar(Idiomas.getCodigo().equals("es") ? "en" : "es");
            reconstruir();
        })).width(165f).height(50f).pad(4f);
        inferior.add(crearBoton(t("login.salir"), () -> Gdx.app.exit())).width(165f).height(50f).pad(4f);
        tarjeta.add(inferior).padTop(12f);

        tarSombra.add(tarjeta).width(400f);
        raiz.add(tarSombra).width(408f);
        stage.addActor(raiz);
    }

    private void ingresar() {
        ResultadoLogin r = GestorUsuarios.iniciarSesion(tfUsuario.getText().trim(), tfClave.getText());
        if (r == ResultadoLogin.OK) {
            Idiomas.cargar(Sesion.getPerfil().getIdioma());
            Preferencias pr = Sesion.getPreferencias();
            pr.setVolumenMusica(volMusica);
            pr.setVolumenEfectos(volEfectos);
            pr.setPistaMenu(juego.prefsSinSesion.getPistaMenu());
            pr.setPistaMapa(juego.prefsSinSesion.getPistaMapa());
            GestorUsuarios.guardarSesion();
            juego.nav.reiniciarCon(new PantallaMenu(juego));
        } else {
            errorGuardado = t("login.error." + r.name());
            lblError.setText(errorGuardado);
        }
    }

    @Override
    protected String pistaMusica() { return pistaMenu(); }
}
