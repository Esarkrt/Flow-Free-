package flowfree.pantallas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import flowfree.Main;
import flowfree.modelo.Perfil;
import flowfree.modelo.Sesion;
import flowfree.persistencia.GestorUsuarios;
import flowfree.util.Avatares;
import flowfree.util.Idiomas;
import static flowfree.util.Idiomas.t;

/** Menu principal: nombre y avatar del usuario y las opciones del juego. */
public class PantallaMenu extends PantallaBase {
    private Label lblMensaje;

    public PantallaMenu(Main juego) {
        super(juego);
    }

    @Override
    protected void construirUI() {
        Perfil perfil = Sesion.getPerfil();
        Table raiz = new Table();
        raiz.setFillParent(true);

        Table cabecera = new Table();
        cabecera.add(Avatares.crear(juego, perfil.getAvatar(), perfil.getNombreCompleto())).size(64).padRight(14);
        cabecera.add(new Label(perfil.getNombreCompleto() + "\n@" + perfil.getUsuario(), skin)).left();
        raiz.add(cabecera).padBottom(24).row();

        raiz.add(crearTitulo(t("menu.titulo"))).padBottom(22).row();
        lblMensaje = new Label("", skin);
        lblMensaje.setColor(1f, 0.85f, 0.4f, 1f);

        raiz.add(crearBoton(t("menu.jugar"), () -> juego.nav.avanzar(new PantallaJugar(juego))))
                .width(320).height(58).pad(5).row();
        raiz.add(crearBoton(t("menu.config"), () -> juego.nav.avanzar(new PantallaConfig(juego))))
                .width(320).height(58).pad(5).row();
        raiz.add(crearBoton(t("menu.stats"), () -> juego.nav.avanzar(new PantallaEstadisticas(juego))))
                .width(320).height(58).pad(5).row();
        raiz.add(lblMensaje).padTop(6).row();

        Table abajo = new Table();
        abajo.add(crearBoton(t("login.idioma"), () -> {
            Idiomas.cargar(Idiomas.getCodigo().equals("es") ? "en" : "es");
            Sesion.getPreferencias().setIdioma(Idiomas.getCodigo());      // el idioma se guarda en el perfil
            GestorUsuarios.guardarSesion();
            reconstruir();
        })).width(155).height(50).pad(4);
        abajo.add(crearBoton(t("menu.cerrar"), () -> {
            GestorUsuarios.cerrarSesion();
            juego.nav.reiniciarCon(new PantallaLogin(juego));
        })).width(155).height(50).pad(4).row();
        abajo.add(crearBoton(t("menu.salir"), () -> Gdx.app.exit())).colspan(2).width(320).height(50).pad(4);
        raiz.add(abajo).padTop(16);

        stage.addActor(raiz);
    }

    @Override
    protected String pistaMusica() { return pistaMenu(); }
}
