package flowfree.pantallas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.CheckBox;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import flowfree.Main;
import flowfree.modelo.Sesion;
import flowfree.persistencia.GestorUsuarios;
import flowfree.persistencia.ResultadoLogin;
import flowfree.util.Idiomas;
import static flowfree.util.Idiomas.t;

/** Inicio de sesion: usuario, contrasena (con ver/ocultar), errores especificos y acceso al registro. */
public class PantallaLogin extends PantallaBase {
    private TextField tfUsuario, tfClave;
    private CheckBox cbVer;
    private Label lblError;

    // se conservan al reconstruir la pantalla (por ejemplo, al cambiar de idioma)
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

    @Override
    protected void construirUI() {
        Table raiz = new Table();
        raiz.setFillParent(true);
        raiz.pad(30);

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
        lblError.setColor(1f, 0.45f, 0.45f, 1f);
        lblError.setWrap(true);
        lblError.setAlignment(Align.center);

        raiz.add(crearTitulo(t("login.titulo"))).padBottom(30).row();
        raiz.add(tfUsuario).width(380).height(50).padBottom(10).row();
        raiz.add(tfClave).width(380).height(50).padBottom(10).row();
        raiz.add(cbVer).left().padBottom(10).row();
        raiz.add(lblError).width(380).minHeight(40).padBottom(10).row();
        raiz.add(crearBoton(t("login.ingresar"), this::ingresar)).width(380).height(56).pad(4).row();
        raiz.add(crearBoton(t("login.crear"), () -> juego.nav.avanzar(new PantallaRegistro(juego))))
                .width(380).height(56).pad(4).row();

        Table inferior = new Table();
        inferior.add(crearBoton(t("login.idioma"), () -> {
            Idiomas.cargar(Idiomas.getCodigo().equals("es") ? "en" : "es");
            reconstruir();
        })).width(185).height(50).pad(4);
        inferior.add(crearBoton(t("login.salir"), () -> Gdx.app.exit())).width(185).height(50).pad(4);
        raiz.add(inferior).padTop(16);

        stage.addActor(raiz);
    }

    private void ingresar() {
        ResultadoLogin r = GestorUsuarios.iniciarSesion(tfUsuario.getText().trim(), tfClave.getText());
        if (r == ResultadoLogin.OK) {
            Idiomas.cargar(Sesion.getPreferencias().getIdioma());      // idioma guardado en el perfil
            juego.nav.reiniciarCon(new PantallaMenu(juego));        // luego sera el menu principal
        } else {
            errorGuardado = t("login.error." + r.name());
            lblError.setText(errorGuardado);
        }
    }

    @Override
    protected String pistaMusica() { return pistaMenu(); }
}
