package flowfree.pantallas;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.CheckBox;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.Align;
import flowfree.Main;
import flowfree.audio.Pistas;
import flowfree.modelo.Estadisticas;
import flowfree.modelo.Perfil;
import flowfree.modelo.Preferencias;
import flowfree.modelo.RegistroPartida;
import flowfree.modelo.Sesion;
import flowfree.persistencia.GestorUsuarios;
import flowfree.persistencia.ResultadoClave;
import flowfree.persistencia.Seguridad;
import flowfree.util.Avatares;
import flowfree.util.Formato;
import flowfree.util.Idiomas;
import flowfree.util.ImportadorImagen;
import flowfree.util.SelectorArchivos;
import java.io.File;
import java.util.List;
import static flowfree.util.Idiomas.t;

/** Configuracion: datos personales (perfil y contrasena), avatar, audio, idioma y log de partidas. Todo se guarda y se aplica al instante. */
public class PantallaConfig extends PantallaBase {
    private enum Seccion { PERFIL, CLAVE, IMAGEN, AUDIO, IDIOMA, CONTROLES, LOG }

    private static final String[] REQ = {
        "registro.req.longitud", "registro.req.mayuscula", "registro.req.minuscula", "registro.req.numero", "registro.req.simbolo"
    };

    private Seccion seccion = Seccion.PERFIL;
    private String mensaje = "";
    private boolean mensajeOk = true;
    private int confirmaEliminar = 0;
    private String avatarSel;

    // nickname
    private TextField tfNick;
    private final CheckBox[] reqNick = new CheckBox[2];
    private String nickMsg = "";
    private boolean nickMsgOk = true;

    // campos seccion Contrasena
    private TextField tfActual, tfNueva, tfConf;
    private CheckBox cbVer;
    private final CheckBox[] req = new CheckBox[5];

    public PantallaConfig(Main juego) {
        super(juego);
        avatarSel = Sesion.getPerfil().getAvatar();
    }

    @Override
    protected String pistaMusica() { return pistaMenu(); }

    private void aviso(boolean ok, String texto) {
        mensajeOk = ok;
        mensaje = texto;
    }

    private void guardar() { GestorUsuarios.guardarSesion(); }

    private Label texto(String s) {
        Label l = new Label(s, skin);
        l.setWrap(true);
        return l;
    }

    // ---------------------------------------------------------------- estructura
    @Override
    protected void construirUI() {
        Table raiz = new Table();
        raiz.setFillParent(true);
        raiz.top().pad(14);

        if (confirmaEliminar > 0) {                       // doble confirmacion para eliminar la cuenta
            Table tarjeta = crearTarjeta(new Color(0.13f, 0.15f, 0.38f, 0.97f), 22f);
            Label pregunta = texto(t(confirmaEliminar == 1 ? "config.eliminar1" : "config.eliminar2"));
            pregunta.setAlignment(Align.center);
            tarjeta.add(pregunta).width(340).padBottom(24).row();
            tarjeta.add(crearBoton(t("config.eliminar_si"), this::avanzarEliminacion)).width(320).height(56).pad(5).row();
            tarjeta.add(crearBoton(t("config.eliminar_no"), () -> { confirmaEliminar = 0; reconstruir(); })).width(320).height(56).pad(5);
            raiz.add(tarjeta).width(400).expandY().center();
            stage.addActor(raiz);
            return;
        }

        raiz.add(crearTitulo(t("config.titulo"))).colspan(3).padBottom(2).row();
        raiz.add(crearPuntos(12f)).colspan(3).padBottom(8).row();

        Table tarSombra = new Table();
        tarSombra.setBackground(juego.sombra());
        tarSombra.pad(3f);
        Table tarjeta = crearTarjeta(new Color(0.13f, 0.15f, 0.38f, 0.97f), 12f);

        Table tabs = new Table();
        Seccion[] todas = Seccion.values();
        String[] claves = { "config.tab.perfil", "config.tab.clave", "config.tab.imagen", "config.tab.audio", "config.tab.idioma", "config.tab.controles", "config.tab.log" };
        for (int i = 0; i < todas.length; i++) {
            final Seccion s = todas[i];
            tabs.add(crearBoton((seccion == s ? "> " : "") + t(claves[i]), () -> { seccion = s; mensaje = ""; reconstruir(); }))
                    .width(140).height(42).pad(2);
            if (i % 3 == 2) tabs.row();
        }
        tarjeta.add(tabs).colspan(3).padBottom(8).row();

        Table cuerpo = new Table();
        cuerpo.top();
        switch (seccion) {
            case PERFIL: perfil(cuerpo); break;
            case CLAVE: clave(cuerpo); break;
            case IMAGEN: imagen(cuerpo); break;
            case AUDIO: audio(cuerpo); break;
            case IDIOMA: idioma(cuerpo); break;
            case CONTROLES: controles(cuerpo); break;
            default: log(cuerpo); break;
        }
        tarjeta.add(cuerpo).colspan(3).padTop(4).expandY().top().row();

        Label lbl = texto(mensaje);
        lbl.setAlignment(Align.center);
        lbl.setColor(mensajeOk ? 0.55f : 1f, mensajeOk ? 0.95f : 0.45f, mensajeOk ? 0.55f : 0.45f, 1f);
        tarjeta.add(lbl).colspan(3).width(400).minHeight(30).row();

        tarSombra.add(tarjeta).width(456f).expandY().top();
        raiz.add(tarSombra).colspan(3).expandY().top().padBottom(6).row();
        raiz.add(crearBoton(t("nivel.regresar"), () -> juego.nav.regresar())).colspan(3).width(320).height(50);
        stage.addActor(raiz);
    }

    // ---------------------------------------------------------------- perfil
    private void perfil(Table c) {
        final Perfil p = Sesion.getPerfil();
        c.add(texto(t("config.registro_fecha", Formato.fecha(p.getFechaRegistro())))).width(420).left().row();
        c.add(texto(t("config.ultima_sesion", Formato.fecha(p.getUltimaSesion())))).width(420).left().padBottom(10).row();

        c.add(texto(t("config.usuario"))).width(420).left().row();
        Label usuario = new Label("@" + p.getUsuario(), skin);
        c.add(usuario).width(420).left().padBottom(10).row();

        c.add(crearTitulo(t("config.nickname.titulo"))).left().padTop(6).padBottom(4).row();
        c.add(texto(t("config.nickname.info"))).width(420).left().padBottom(6).row();
        tfNick = new TextField("", skin);
        tfNick.setMessageText(t("config.nickname.nuevo"));
        tfNick.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) { actualizarNick(); }
        });
        c.add(tfNick).width(420).height(46).padBottom(6).row();
        // reglas visuales
        reqNick[0] = new CheckBox(" " + t("registro.usuario.invalido"), skin);
        reqNick[0].setTouchable(Touchable.disabled);
        reqNick[0].setProgrammaticChangeEvents(false);
        reqNick[1] = new CheckBox(" " + t("config.nickname.info"), skin);
        reqNick[1].setTouchable(Touchable.disabled);
        reqNick[1].setProgrammaticChangeEvents(false);
        c.add(reqNick[0]).left().row();
        c.add(reqNick[1]).left().padBottom(6).row();
        actualizarNick();
        c.add(crearBoton(t("config.nickname.cambiar"), () -> {
            flowfree.persistencia.ResultadoRegistro r = GestorUsuarios.cambiarNombreUsuario(tfNick.getText());
            if (r == flowfree.persistencia.ResultadoRegistro.OK) {
                aviso(true, t("config.nickname.ok"));
                tfNick.setText("");
            } else {
                aviso(false, t("config.nickname.error." + r.name()));
            }
            reconstruir();
        })).width(420).height(46).padTop(8).padBottom(10).row();

        c.add(crearBoton(t("config.eliminar_cuenta"), () -> { confirmaEliminar = 1; reconstruir(); }))
                .width(420).height(46).padTop(16);
    }

    private void actualizarNick() {
        String u = tfNick == null ? "" : tfNick.getText().trim();
        boolean formato = flowfree.persistencia.GestorUsuarios.usuarioValido(u);
        boolean libre = formato && !flowfree.persistencia.GestorUsuarios.existeUsuario(u);
        if (reqNick[0] != null) {
            reqNick[0].setChecked(formato);
            reqNick[0].getLabel().setColor(formato ? 0.55f : 0.95f, formato ? 0.95f : 0.55f, formato ? 0.55f : 0.55f, 1f);
        }
        if (reqNick[1] != null) {
            reqNick[1].setChecked(libre);
            reqNick[1].getLabel().setColor(libre ? 0.55f : 0.95f, libre ? 0.95f : 0.55f, libre ? 0.55f : 0.55f, 1f);
        }
    }

    private void avanzarEliminacion() {
        if (confirmaEliminar == 1) {
            confirmaEliminar = 2;
            reconstruir();
        } else {
            GestorUsuarios.eliminarCuenta();               // borra la carpeta completa del usuario (recursivo)
            juego.nav.reiniciarCon(new PantallaLogin(juego));
        }
    }

    // ---------------------------------------------------------------- contrasena
    private TextField campoClave(String mensajeVacio) {
        TextField tf = new TextField("", skin);
        tf.setMessageText(mensajeVacio);
        tf.setPasswordCharacter('*');
        tf.setPasswordMode(true);
        return tf;
    }

    private void clave(Table c) {
        tfActual = campoClave(t("config.clave.actual"));
        tfNueva = campoClave(t("config.clave.nueva"));
        tfConf = campoClave(t("config.clave.confirmar"));
        ChangeListener alCambiar = new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) { actualizarRequisitos(); }
        };
        tfNueva.addListener(alCambiar);

        cbVer = new CheckBox(" " + t("login.ver"), skin);
        cbVer.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                boolean oculto = !cbVer.isChecked();
                tfActual.setPasswordMode(oculto);
                tfNueva.setPasswordMode(oculto);
                tfConf.setPasswordMode(oculto);
            }
        });

        c.add(tfActual).width(400).height(44).padBottom(6).row();
        c.add(tfNueva).width(400).height(44).padBottom(6).row();
        c.add(tfConf).width(400).height(44).padBottom(6).row();
        c.add(cbVer).left().padBottom(6).row();
        for (int i = 0; i < REQ.length; i++) {
            req[i] = new CheckBox(" " + t(REQ[i]), skin);
            req[i].setTouchable(Touchable.disabled);        // se marcan solos, en tiempo real
            req[i].setProgrammaticChangeEvents(false);
            c.add(req[i]).left().row();
        }
        c.add(crearBoton(t("config.clave.cambiar"), () -> {
            ResultadoClave r = GestorUsuarios.cambiarClave(tfActual.getText(), tfNueva.getText(), tfConf.getText());
            if (r == ResultadoClave.OK) aviso(true, t("config.clave.ok")); else aviso(false, t("config.clave.error." + r.name()));
            reconstruir();
        })).width(400).height(46).padTop(10);
        actualizarRequisitos();
    }

    private void actualizarRequisitos() {
        boolean[] ok = Seguridad.requisitos(tfNueva.getText());
        for (int i = 0; i < req.length; i++) {
            req[i].setChecked(ok[i]);
            req[i].getLabel().setColor(ok[i] ? 0.55f : 0.85f, ok[i] ? 0.95f : 0.85f, ok[i] ? 0.55f : 0.85f, 1f);
        }
    }

    // ---------------------------------------------------------------- imagen (avatar)
    private void imagen(Table c) {
        c.add(texto(t("config.imagen.elegir"))).colspan(4).width(400).padBottom(8).row();

        List<String> ids = new java.util.ArrayList<>(java.util.Arrays.asList(Avatares.PREDETERMINADOS));
        if (Avatares.hayPersonalizado()) ids.add(Avatares.PERSONALIZADO);
        Table galeria = new Table();
        for (int i = 0; i < ids.size(); i++) {
            final String id = ids.get(i);
            Table celda = new Table();
            celda.setBackground(juego.redondeado(id.equals(avatarSel) ? new Color(0.35f, 0.85f, 0.45f, 1f) : new Color(0.16f, 0.18f, 0.26f, 1f), 16));   // el elegido se resalta
            Actor av = Avatares.crear(juego, id, Sesion.getPerfil().getUsuario());
            av.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    avatarSel = id;
                    mensaje = "";
                    reconstruir();
                }
            });
            celda.add(av).size(76).pad(4);
            galeria.add(celda).pad(3);
            if (i % 4 == 3) galeria.row();
        }
        c.add(galeria).colspan(4).padBottom(10).row();

        c.add(texto(t("config.imagen.vista"))).colspan(4).width(400).row();
        c.add(Avatares.crear(juego, avatarSel, Sesion.getPerfil().getUsuario())).size(110).colspan(4).padBottom(10).row();

        c.add(crearBoton(t("config.imagen.subir"), () ->
                SelectorArchivos.elegirImagen(archivo -> {
                    File destino = Avatares.archivoPersonalizado();
                    if (destino != null && ImportadorImagen.importar(archivo, destino)) {
                        Avatares.invalidarPersonalizado();
                        avatarSel = Avatares.PERSONALIZADO;
                        aviso(true, "");
                    } else {
                        aviso(false, t("config.imagen.error"));
                    }
                    reconstruir();
                }))).colspan(4).width(400).height(46).padBottom(6).row();
        c.add(crearBoton(t("config.imagen.confirmar"), () -> {
            if (GestorUsuarios.cambiarAvatar(avatarSel)) aviso(true, t("config.imagen.ok")); else aviso(false, t("config.imagen.error"));
            reconstruir();
        })).colspan(4).width(400).height(46);
    }

    // ---------------------------------------------------------------- audio
    private static float redondear(float v) { return Math.round(Math.max(0f, Math.min(1f, v)) * 10f) / 10f; }

    private void filaVolumen(Table c, String clave, float valor, final Runnable menos, final Runnable mas) {
        c.add(texto(t(clave, Math.round(valor * 100)))).width(400).left().row();
        Table f = new Table();
        f.add(crearBoton("-", menos)).width(120).height(46).pad(4);
        f.add(crearBoton("+", mas)).width(120).height(46).pad(4);
        c.add(f).left().padBottom(8).row();
    }

    private void audio(Table c) {
        final Preferencias pr = Sesion.getPreferencias();
        filaVolumen(c, "config.audio.musica", pr.getVolumenMusica(),
                () -> { pr.setVolumenMusica(redondear(pr.getVolumenMusica() - 0.1f)); guardar(); reconstruir(); },
                () -> { pr.setVolumenMusica(redondear(pr.getVolumenMusica() + 0.1f)); guardar(); reconstruir(); });
        filaVolumen(c, "config.audio.efectos", pr.getVolumenEfectos(),
                () -> { pr.setVolumenEfectos(redondear(pr.getVolumenEfectos() - 0.1f)); guardar(); reconstruir(); },
                () -> { pr.setVolumenEfectos(redondear(pr.getVolumenEfectos() + 0.1f)); guardar(); reconstruir(); });

        final CheckBox cbSil = new CheckBox(" " + t("config.audio.silencio"), skin);
        cbSil.setChecked(pr.isSilencio());
        cbSil.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) { pr.setSilencio(cbSil.isChecked()); guardar(); }
        });
        final CheckBox cbMus = new CheckBox(" " + t("config.audio.musica_activa"), skin);
        cbMus.setChecked(pr.isMusicaActiva());
        cbMus.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) { pr.setMusicaActiva(cbMus.isChecked()); guardar(); }
        });
        c.add(cbSil).left().padBottom(4).row();
        c.add(cbMus).left().padBottom(12).row();

        selectorPista(c, "config.audio.pista_menu", pr.getPistaMenu(), true);
        selectorPista(c, "config.audio.pista_mapa", pr.getPistaMapa(), false);
    }

    /** Lista de pistas: anterior / siguiente / escuchar. El cambio se aplica de inmediato (con fundido suave). */
    private void selectorPista(Table c, String clave, final String actual, final boolean menu) {
        c.add(texto(t(clave, t(Pistas.claveNombre(actual))))).width(400).left().row();
        final Preferencias pr = Sesion.getPreferencias();
        Table f = new Table();
        f.add(crearBoton("<", () -> cambiarPista(pr, menu, -1))).width(80).height(46).pad(3);
        f.add(crearBoton(">", () -> cambiarPista(pr, menu, 1))).width(80).height(46).pad(3);
        f.add(crearBoton(t("config.audio.guardar"), () -> {
            if (menu) pr.setPistaMenu(actual); else pr.setPistaMapa(actual);
            guardar();
            juego.audio.musica(actual);
            reconstruir();
        })).width(200).height(46).pad(3);
        c.add(f).left().padBottom(8).row();
    }

    private void cambiarPista(Preferencias pr, boolean menu, int delta) {
        String[] elegibles = Pistas.ELEGIBLES;
        String actual = menu ? pr.getPistaMenu() : pr.getPistaMapa();
        int i = 0;
        for (int j = 0; j < elegibles.length; j++) {
            if (elegibles[j].equals(actual)) { i = j; break; }
        }
        int next = (i + delta) % elegibles.length;
        if (next < 0) next += elegibles.length;
        String nueva = elegibles[next];
        if (menu) pr.setPistaMenu(nueva); else pr.setPistaMapa(nueva);
        guardar();
        juego.audio.musica(nueva);
        reconstruir();
    }

    // ---------------------------------------------------------------- idioma
    private void idioma(Table c) {
        c.add(texto(t("config.idioma.actual", t(Idiomas.getCodigo().equals("es") ? "config.idioma.es" : "config.idioma.en")))).width(400).padBottom(14).row();
        c.add(crearBoton(t("config.idioma.es"), () -> cambiarIdioma("es"))).width(300).height(54).pad(5).row();
        c.add(crearBoton(t("config.idioma.en"), () -> cambiarIdioma("en"))).width(300).height(54).pad(5);
    }

    private void cambiarIdioma(String codigo) {
        Idiomas.cargar(codigo);
        Sesion.getPreferencias().setIdioma(codigo);
        Sesion.getPerfil().setIdioma(codigo);                // requisito 4.5.d: se guarda en el perfil
        guardar();
        aviso(true, "");
        reconstruir();
    }

    // ---------------------------------------------------------------- controles
    private void controles(Table c) {
        final Preferencias pr = Sesion.getPreferencias();
        String actual = t("config.controles." + pr.getControles());
        c.add(texto(t("config.controles.actual", actual))).width(400).padBottom(12).row();
        c.add(crearBoton(t("config.controles.tactil"), () -> {
            pr.setControles("tactil"); guardar(); aviso(true, t("config.guardado")); reconstruir();
        })).width(300).height(52).pad(5).row();
        c.add(crearBoton(t("config.controles.teclado"), () -> {
            pr.setControles("teclado"); guardar(); aviso(true, t("config.guardado")); reconstruir();
        })).width(300).height(52).pad(5);
    }

    // ---------------------------------------------------------------- log de partidas
    private void log(Table c) {
        c.add(crearTitulo(t("config.log.titulo"))).padBottom(8).row();
        Estadisticas e = Sesion.getEstadisticas();
        List<RegistroPartida> h = e.getHistorial();
        if (h.isEmpty()) c.add(texto(t("config.log.vacio"))).width(400).left().row();
        for (int i = h.size() - 1, n = 0; i >= 0 && n < 12; i--, n++) {
            RegistroPartida r = h.get(i);
            String f = Formato.fecha(r.fecha);
            c.add(texto(r.victoria ? t("stats.historial.gano", r.nivel, r.puntaje, f) : t("stats.historial.perdio", r.nivel, f)))
                    .width(400).left().row();
        }
    }
}
