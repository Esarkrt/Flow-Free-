package flowfree.pantallas;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;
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
import flowfree.persistencia.ResultadoRegistro;
import flowfree.persistencia.Seguridad;
import flowfree.util.Idiomas;
import static flowfree.util.Idiomas.t;

/** Registro con diseño llamativo y validación en tiempo real. */
public class PantallaRegistro extends PantallaBase {
    private static final String[] CLAVES_REQ = {
        "registro.req.longitud", "registro.req.mayuscula", "registro.req.minuscula",
        "registro.req.numero", "registro.req.simbolo"
    };

    private TextField tfUsuario, tfClave, tfConf;
    private CheckBox cbVer;
    private final CheckBox[] req = new CheckBox[5];
    private Label lblUsuario, lblConf, lblError;
    private float volMusica = 0.7f, volEfectos = 0.8f;
    private Label lblVolMusica, lblVolEfectos;

    public PantallaRegistro(Main juego) {
        super(juego);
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
        raiz.top().padTop(16f);

        Label marca = new Label(t("app.titulo"), skin);
        marca.setFontScale(1.75f);
        marca.setColor(0.96f, 0.98f, 1f, 1f);
        raiz.add(marca).padBottom(2f).row();
        raiz.add(crearPuntos(11f)).padBottom(12f).row();

        Table tarSombra = new Table();
        tarSombra.setBackground(juego.sombra());
        tarSombra.pad(4f);
        Table tarjeta = crearTarjeta(new Color(0.13f, 0.15f, 0.38f, 0.97f), 20f);

        Label titulo = crearTitulo(t("registro.titulo"));
        titulo.setColor(1f, 0.99f, 0.90f, 1f);
        tarjeta.add(titulo).padBottom(10f).row();

        tfUsuario = campo(t("registro.usuario"), false);
        tfClave = campo(t("registro.clave"), true);
        tfConf = campo(t("registro.confirmar"), true);
        tfUsuario.setMaxLength(20);

        ChangeListener alCambiar = new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) { actualizar(); }
        };
        tfUsuario.addListener(alCambiar);
        tfClave.addListener(alCambiar);
        tfConf.addListener(alCambiar);

        cbVer = new CheckBox(" " + t("login.ver"), skin);
        cbVer.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                boolean oculto = !cbVer.isChecked();
                tfClave.setPasswordMode(oculto);
                tfConf.setPasswordMode(oculto);
            }
        });

        lblUsuario = pista();
        lblConf = pista();
        lblError = pista();
        lblError.setColor(1f, 0.60f, 0.60f, 1f);
        lblError.setAlignment(Align.center);
        lblError.setWrap(true);

        Table listaReq = new Table();
        for (int i = 0; i < req.length; i++) {
            req[i] = new CheckBox(" " + t(CLAVES_REQ[i]), skin);
            req[i].setTouchable(Touchable.disabled);
            req[i].setProgrammaticChangeEvents(false);
            listaReq.add(req[i]).left().row();
        }

        tarjeta.add(tfUsuario).width(360f).height(48f).padBottom(2f).row();
        tarjeta.add(lblUsuario).width(360f).padBottom(6f).row();
        tarjeta.add(tfClave).width(360f).height(48f).padBottom(6f).row();
        tarjeta.add(tfConf).width(360f).height(48f).padBottom(2f).row();
        tarjeta.add(lblConf).width(360f).padBottom(6f).row();
        tarjeta.add(cbVer).left().padBottom(8f).row();
        tarjeta.add(listaReq).left().padBottom(10f).row();
        lblVolMusica = new Label(t("config.audio.musica", Math.round(volMusica * 100)), skin);
        lblVolMusica.setWrap(true);
        lblVolMusica.setAlignment(Align.left);
        Table fm = new Table();
        fm.add(crearBoton("-", () -> setVolMusica(volMusica - 0.1f))).width(60f).height(40f).pad(2f);
        fm.add(crearBoton("+", () -> setVolMusica(volMusica + 0.1f))).width(60f).height(40f).pad(2f);
        tarjeta.add(lblVolMusica).width(360f).left().padTop(4f).row();
        tarjeta.add(fm).left().padBottom(4f).row();

        lblVolEfectos = new Label(t("config.audio.efectos", Math.round(volEfectos * 100)), skin);
        lblVolEfectos.setWrap(true);
        lblVolEfectos.setAlignment(Align.left);
        Table fe = new Table();
        fe.add(crearBoton("-", () -> setVolEfectos(volEfectos - 0.1f))).width(60f).height(40f).pad(2f);
        fe.add(crearBoton("+", () -> setVolEfectos(volEfectos + 0.1f))).width(60f).height(40f).pad(2f);
        tarjeta.add(lblVolEfectos).width(360f).left().padTop(4f).row();
        tarjeta.add(fe).left().padBottom(8f).row();

        tarjeta.add(lblError).width(360f).minHeight(36f).padTop(4f).row();
        tarjeta.add(crearBoton(t("registro.crear"), this::crear)).width(340f).height(60f).pad(6f).row();
        tarjeta.add(crearBoton(t("registro.volver"), () -> juego.nav.reiniciarCon(new PantallaLogin(juego)))).width(340f).height(54f).pad(6f);

        tarSombra.add(tarjeta).width(400f);
        raiz.add(tarSombra).width(408f);
        stage.addActor(raiz);
        actualizar();
    }

    private TextField campo(String mensaje, boolean clave) {
        TextField tf = new TextField("", skin);
        tf.setMessageText(mensaje);
        if (clave) {
            tf.setPasswordCharacter('*');
            tf.setPasswordMode(true);
        }
        return tf;
    }

    private Label pista() {
        Label l = new Label("", skin);
        l.setWrap(true);
        l.setAlignment(Align.left);
        return l;
    }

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

    private static float redondear(float v) { return Math.round(Math.max(0f, Math.min(1f, v)) * 10f) / 10f; }

    private void actualizar() {
        boolean[] ok = Seguridad.requisitos(tfClave.getText());
        for (int i = 0; i < req.length; i++) {
            req[i].setChecked(ok[i]);
            req[i].getLabel().setColor(ok[i] ? 0.60f : 0.92f, ok[i] ? 1f : 0.92f, ok[i] ? 0.65f : 0.92f, 1f);
        }

        String u = tfUsuario.getText();
        if (u.isEmpty()) {
            lblUsuario.setText("");
        } else if (!GestorUsuarios.usuarioValido(u)) {
            lblUsuario.setColor(1f, 0.65f, 0.65f, 1f);
            lblUsuario.setText(t("registro.usuario.invalido"));
        } else if (GestorUsuarios.existeUsuario(u)) {
            lblUsuario.setColor(1f, 0.65f, 0.65f, 1f);
            lblUsuario.setText(t("registro.error.USUARIO_EXISTE"));
        } else {
            lblUsuario.setColor(0.60f, 1f, 0.70f, 1f);
            lblUsuario.setText(t("registro.usuario.libre"));
        }

        String c = tfConf.getText();
        if (!c.isEmpty() && !c.equals(tfClave.getText())) {
            lblConf.setColor(1f, 0.65f, 0.65f, 1f);
            lblConf.setText(t("registro.error.CLAVES_DISTINTAS"));
        } else {
            lblConf.setText("");
        }
        actualizarVols();
    }

    private void crear() {
        String usuario = tfUsuario.getText().trim();
        String clave = tfClave.getText();
        ResultadoRegistro r = GestorUsuarios.registrar(usuario, clave, tfConf.getText());
        if (r != ResultadoRegistro.OK) {
            lblError.setText(t("registro.error." + r.name()));
            return;
        }
        GestorUsuarios.iniciarSesion(usuario, clave);
        Preferencias pr = Sesion.getPreferencias();
        pr.setIdioma(Idiomas.getCodigo());
        pr.setVolumenMusica(volMusica);
        pr.setVolumenEfectos(volEfectos);
        pr.setPistaMenu(juego.prefsSinSesion.getPistaMenu());
        pr.setPistaMapa(juego.prefsSinSesion.getPistaMapa());
        GestorUsuarios.guardarSesion();
        juego.nav.reiniciarCon(new PantallaMenu(juego));
    }

    @Override
    protected String pistaMusica() { return pistaMenu(); }
}
