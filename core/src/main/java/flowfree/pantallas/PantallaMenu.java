package flowfree.pantallas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import flowfree.Main;
import flowfree.modelo.Perfil;
import flowfree.modelo.Sesion;
import flowfree.persistencia.GestorUsuarios;
import flowfree.util.Avatares;
import flowfree.util.Fuentes;
import flowfree.util.Idiomas;
import static flowfree.util.Idiomas.t;

// Menú principal.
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
        raiz.top().padTop(18f);

        // cabecera con avatar y nombre
        Table cabSombra = new Table();
        cabSombra.setBackground(juego.sombra());
        cabSombra.pad(3f);
        Table cabecera = crearTarjeta(new Color(0.24f, 0.28f, 0.72f, 0.98f), 14f);
        cabecera.add(Avatares.crear(juego, perfil.getAvatar(), perfil.getNombreCompleto())).size(74f).padRight(14f);
        Table datos = new Table();
        Label nombre = new Label(perfil.getNombreCompleto(), skin);
        nombre.setFontScale(Fuentes.escala(1.28f));
        nombre.setColor(1f, 1f, 1f, 1f);
        Label saludo = new Label("@" + perfil.getUsuario(), skin);
        saludo.setFontScale(Fuentes.escala(0.85f));
        saludo.setColor(0.76f, 0.85f, 1f, 1f);
        datos.add(nombre).left().row();
        datos.add(saludo).left().padTop(3f);
        cabecera.add(datos).left().expandX();
        cabSombra.add(cabecera).width(400f);
        raiz.add(cabSombra).width(406f).padBottom(16f).row();

        // marca
        Label titulo = new Label(t("app.titulo"), skin);
        titulo.setFontScale(Fuentes.escala(2.15f));
        titulo.setColor(0.96f, 0.98f, 1f, 1f);
        raiz.add(titulo).padBottom(2f).row();
        raiz.add(crearPuntos(13f)).padBottom(16f).row();

        // tarjeta de opciones
        Table tarSombra = new Table();
        tarSombra.setBackground(juego.sombra());
        tarSombra.pad(4f);
        Table tarjeta = crearTarjeta(new Color(0.13f, 0.15f, 0.38f, 0.97f), 20f);

        tarjeta.add(crearBoton(t("menu.jugar"), () -> juego.nav.avanzar(new PantallaJugar(juego))))
                .width(336f).height(64f).pad(5f).row();
        tarjeta.add(crearBoton(t("menu.config"), () -> juego.nav.avanzar(new PantallaConfig(juego))))
                .width(336f).height(64f).pad(5f).row();
        tarjeta.add(crearBoton(t("menu.stats"), () -> juego.nav.avanzar(new PantallaEstadisticas(juego))))
                .width(336f).height(64f).pad(5f).row();

        lblMensaje = new Label("", skin);
        lblMensaje.setColor(1f, 0.98f, 0.75f, 1f);
        lblMensaje.setWrap(true);
        lblMensaje.setAlignment(Align.center);
        tarjeta.add(lblMensaje).width(330f).minHeight(30f).padTop(4f).row();

        tarSombra.add(tarjeta).width(400f);
        raiz.add(tarSombra).width(406f).padBottom(12f).row();

        // acciones secundarias
        Table abajo = new Table();
        abajo.add(crearBotonSecundario(t("login.idioma"), () -> {
            Idiomas.cargar(Idiomas.getCodigo().equals("es") ? "en" : "es");
            Sesion.getPreferencias().setIdioma(Idiomas.getCodigo());
            Sesion.getPerfil().setIdioma(Idiomas.getCodigo());   // requisito 4.5.d
            GestorUsuarios.guardarSesion();
            reconstruir();
        })).width(170f).height(46f).pad(3f);
        abajo.add(crearBotonSecundario(t("menu.cerrar"), () -> {
            GestorUsuarios.cerrarSesion();
            juego.nav.reiniciarCon(new PantallaLogin(juego));
        })).width(170f).height(46f).pad(3f).row();
        abajo.add(crearBotonSecundario(t("menu.salir"), () -> Gdx.app.exit()))
                .colspan(2).width(340f).height(42f).padTop(2f);
        raiz.add(abajo);

        stage.addActor(raiz);
    }

    @Override
    protected String pistaMusica() { return pistaMenu(); } // usa la pista de menu elegida en Configuracion
}
