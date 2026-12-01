package flowfree.pantallas;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.CheckBox;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import flowfree.Main;
import flowfree.modelo.Sesion;
import flowfree.persistencia.GestorUsuarios;
import flowfree.persistencia.ResultadoRegistro;
import flowfree.persistencia.Seguridad;
import flowfree.util.Idiomas;
import static flowfree.util.Idiomas.t;

/** Registro: validacion del usuario y lista de requisitos de la contrasena en tiempo real. */
public class PantallaRegistro extends PantallaBase {
    private static final String[] CLAVES_REQ = {
        "registro.req.longitud", "registro.req.mayuscula", "registro.req.minuscula",
        "registro.req.numero", "registro.req.simbolo"
    };

    private TextField tfUsuario, tfNombre, tfClave, tfConf;
    private CheckBox cbVer;
    private final CheckBox[] req = new CheckBox[5];
    private Label lblUsuario, lblConf, lblError;

    public PantallaRegistro(Main juego) {
        super(juego);
    }

    @Override
    protected void construirUI() {
        Table raiz = new Table();
        raiz.setFillParent(true);
        raiz.top().pad(20);

        tfUsuario = campo(t("registro.usuario"), false);
        tfNombre = campo(t("registro.nombre"), false);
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
                tfClave.setPasswordMode(!cbVer.isChecked());
                tfConf.setPasswordMode(!cbVer.isChecked());
            }
        });

        lblUsuario = pista();
        lblConf = pista();
        lblError = pista();
        lblError.setColor(1f, 0.45f, 0.45f, 1f);

        raiz.add(crearTitulo(t("registro.titulo"))).padBottom(14).row();
        raiz.add(tfUsuario).width(380).height(46).row();
        raiz.add(lblUsuario).width(380).row();
        raiz.add(tfNombre).width(380).height(46).padBottom(8).row();
        raiz.add(tfClave).width(380).height(46).padBottom(8).row();
        raiz.add(tfConf).width(380).height(46).row();
        raiz.add(lblConf).width(380).row();
        raiz.add(cbVer).left().padBottom(6).row();

        for (int i = 0; i < req.length; i++) {
            req[i] = new CheckBox(" " + t(CLAVES_REQ[i]), skin);
            req[i].setTouchable(Touchable.disabled);              // solo se marcan solos
            req[i].setProgrammaticChangeEvents(false);
            raiz.add(req[i]).left().row();
        }

        raiz.add(lblError).width(380).minHeight(34).padTop(6).row();
        raiz.add(crearBoton(t("registro.crear"), this::crear)).width(380).height(52).pad(3).row();
        raiz.add(crearBoton(t("registro.volver"), () -> juego.nav.regresar())).width(380).height(52).pad(3);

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

    /** Se ejecuta cada vez que el usuario escribe: marca los requisitos que ya se cumplen. */
    private void actualizar() {
        boolean[] ok = Seguridad.requisitos(tfClave.getText());
        for (int i = 0; i < req.length; i++) {
            req[i].setChecked(ok[i]);
            req[i].getLabel().setColor(ok[i] ? 0.55f : 0.85f, ok[i] ? 0.95f : 0.85f, ok[i] ? 0.55f : 0.85f, 1f);
        }

        String u = tfUsuario.getText();
        if (u.isEmpty()) {
            lblUsuario.setText("");
        } else if (!GestorUsuarios.usuarioValido(u)) {
            lblUsuario.setColor(1f, 0.45f, 0.45f, 1f);
            lblUsuario.setText(t("registro.usuario.invalido"));
        } else if (GestorUsuarios.existeUsuario(u)) {
            lblUsuario.setColor(1f, 0.45f, 0.45f, 1f);
            lblUsuario.setText(t("registro.error.USUARIO_EXISTE"));
        } else {
            lblUsuario.setColor(0.55f, 0.95f, 0.55f, 1f);
            lblUsuario.setText(t("registro.usuario.libre"));
        }

        String c = tfConf.getText();
        if (!c.isEmpty() && !c.equals(tfClave.getText())) {
            lblConf.setColor(1f, 0.45f, 0.45f, 1f);
            lblConf.setText(t("registro.error.CLAVES_DISTINTAS"));
        } else {
            lblConf.setText("");
        }
    }

    private void crear() {
        String usuario = tfUsuario.getText().trim();
        String clave = tfClave.getText();
        ResultadoRegistro r = GestorUsuarios.registrar(usuario, tfNombre.getText(), clave, tfConf.getText());
        if (r != ResultadoRegistro.OK) {
            lblError.setText(t("registro.error." + r.name()));
            return;
        }
        // cuenta creada: se inicia la sesion y se conserva el idioma que se estaba usando
        GestorUsuarios.iniciarSesion(usuario, clave);
        Sesion.getPreferencias().setIdioma(Idiomas.getCodigo());
        GestorUsuarios.guardarSesion();
        juego.nav.reiniciarCon(new PantallaMenu(juego));
    }

    @Override
    protected String pistaMusica() { return pistaMenu(); }
}
