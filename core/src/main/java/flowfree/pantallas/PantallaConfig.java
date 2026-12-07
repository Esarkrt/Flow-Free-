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
import java.util.function.BiConsumer;
import static flowfree.util.Idiomas.t;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;

public class PantallaConfig extends PantallaBase {

    private enum Seccion {

        PERFIL("config.tab.perfil", PantallaConfig::perfil),
        CLAVE("config.tab.clave", PantallaConfig::clave),
        IMAGEN("config.tab.imagen", PantallaConfig::imagen),
        AUDIO("config.tab.audio", PantallaConfig::audio),
        IDIOMA("config.tab.idioma", PantallaConfig::idioma),
        CONTROLES("config.tab.controles", PantallaConfig::controles),
        LOG("config.tab.log", PantallaConfig::log);

        private final String claveTraduccion;

        private final BiConsumer<PantallaConfig, Table> constructorUI;

        private Seccion(
                String claveTraduccion,
                BiConsumer<PantallaConfig, Table> constructorUI) {

            this.claveTraduccion = claveTraduccion;
            this.constructorUI = constructorUI;
        }

        public String getTitulo() {
            return t(claveTraduccion);
        }

        public boolean estaSeleccionada(Seccion actual) {
            return this == actual;
        }

        public String getTextoBoton(Seccion actual) {

            return (estaSeleccionada(actual) ? "> " : "")
                    + getTitulo();
        }

        public void construirContenido(
                PantallaConfig pantalla, Table contenedor) {

            if (pantalla == null || contenedor == null) {

                throw new IllegalArgumentException(
                        "La pantalla y el contenedor son obligatorios");
            }

            constructorUI.accept(pantalla, contenedor);
        }
    }

    private static final String[] REQ = {
        "registro.req.longitud", "registro.req.mayuscula", "registro.req.minuscula", "registro.req.numero", "registro.req.simbolo"
    };

    private Seccion seccion = Seccion.PERFIL;
    private String mensaje = "";
    private boolean mensajeOk = true;
    private int confirmaEliminar = 0;
    private String avatarSel;

    private TextField tfActual, tfNueva, tfConf;
    private CheckBox cbVer;
    private final CheckBox[] req = new CheckBox[5];
    private String pistaMenuTemporal;
    private String pistaMapaTemporal;

    public PantallaConfig(Main juego) {
        super(juego);

        avatarSel = Sesion.getPerfil().getAvatar();

        Preferencias pr = Sesion.getPreferencias();

        pistaMenuTemporal = pr.getPistaMenu();
        pistaMapaTemporal = pr.getPistaMapa();
    }

    @Override
    protected String pistaMusica() {
        return pistaMenu();
    }

    private void aviso(boolean ok, String texto) {
        mensajeOk = ok;
        mensaje = texto;
    }

    private void guardar() {
        GestorUsuarios.guardarSesion();
    }

    private Label texto(String s) {
        Label l = new Label(s, skin);
        l.setWrap(true);
        return l;
    }

    @Override
    protected void construirUI() {
        Table raiz = new Table();
        raiz.setFillParent(true);
        raiz.top().pad(10f);

        if (confirmaEliminar > 0) {
            Table tarjeta = crearTarjeta(
                    new Color(0.13f, 0.15f, 0.38f, 0.97f), 22f);

            Label pregunta = texto(t(
                    confirmaEliminar == 1 ? "config.eliminar1" : "config.eliminar2"));

            pregunta.setAlignment(Align.center);

            tarjeta.add(pregunta).width(340).padBottom(24).row();

            tarjeta.add(crearBoton(t("config.eliminar_si"),
                    this::avanzarEliminacion)).width(320).height(56).pad(5).row();

            tarjeta.add(crearBoton(t("config.eliminar_no"), () -> {
                confirmaEliminar = 0;
                reconstruir();
            })).width(320).height(56).pad(5);

            raiz.add(tarjeta).width(400).expandY().center();
            stage.addActor(raiz);
            return;
        }

        raiz.add(crearTitulo(t("config.titulo")))
                .colspan(3).padBottom(2).row();

        raiz.add(crearPuntos(12f))
                .colspan(3).padBottom(8).row();

        Table tarSombra = new Table();
        tarSombra.setBackground(juego.sombra());
        tarSombra.pad(3f);

        Table tarjeta = crearTarjeta(
                new Color(0.13f, 0.15f, 0.38f, 0.97f), 12f);

        Table tabs = new Table();

        Seccion[] todas = Seccion.values();

        for (int i = 0; i < todas.length; i++) {

            final Seccion s = todas[i];

            tabs.add(crearBoton(
                    s.getTextoBoton(seccion),
                    () -> {
                        seccion = s;
                        mensaje = "";
                        reconstruir();
                    }
            )).width(140).height(42).pad(2);

            if (i % 3 == 2) {
                tabs.row();
            }
        }

        tarjeta.add(tabs)
                .colspan(3).padBottom(8).row();

        Table cuerpo = new Table();
        cuerpo.top().left();

        seccion.construirContenido(this, cuerpo);

        tarjeta.add(cuerpo)
                .colspan(3).padTop(4).top().left().row();

        Label lbl = texto(mensaje);
        lbl.setAlignment(Align.center);

        lbl.setColor(
                mensajeOk ? 0.55f : 1f,
                mensajeOk ? 0.95f : 0.45f,
                mensajeOk ? 0.55f : 0.45f,
                1f
        );

        tarjeta.add(lbl)
                .colspan(3).width(400).minHeight(30).row();

        tarSombra.add(tarjeta).width(442f).top();

        ScrollPane desplazamiento = new ScrollPane(tarSombra, skin);

        desplazamiento.setScrollingDisabled(true, false);
        desplazamiento.setFadeScrollBars(false);
        desplazamiento.setSmoothScrolling(true);
        desplazamiento.setOverscroll(false, false);

        raiz.add(desplazamiento)
                .colspan(3)
                .width(448f)
                .expandY()
                .fillY()
                .top()
                .padBottom(6)
                .row();

        raiz.add(crearBoton(t("nivel.regresar"),
                () -> juego.nav.regresar()))
                .colspan(3)
                .width(320)
                .height(48)
                .padTop(2);

        stage.addActor(raiz);
    }

    private void perfil(Table c) {
        final Perfil p = Sesion.getPerfil();
        c.add(texto(t("config.registro_fecha", Formato.fecha(p.getFechaRegistro())))).width(420).left().row();
        c.add(texto(t("config.ultima_sesion", Formato.fecha(p.getUltimaSesion())))).width(420).left().padBottom(10).row();

        c.add(texto(t("config.usuario"))).width(420).left().row();
        Label usuario = new Label("@" + p.getUsuario(), skin);
        c.add(usuario).width(420).left().padBottom(10).row();
        final TextField tfUsuario = new TextField(p.getUsuario(), skin);
        tfUsuario.setMaxLength(20);
        c.add(tfUsuario).width(420).height(46).padBottom(6).row();
        c.add(crearBoton(t("config.usuario.cambiar"), () -> {
            String resultado = GestorUsuarios.cambiarUsuario(tfUsuario.getText().trim());
            boolean ok = "config.usuario.ok".equals(resultado);
            aviso(ok, t(resultado));
            reconstruir();
        })).width(420).height(46).padBottom(10).row();

        c.add(crearTitulo(t("config.nombre.titulo"))).left().padTop(6).padBottom(4).row();
        c.add(texto(t("config.nombre.actual", p.getNombreCompleto()))).width(420).left().padBottom(6).row();
        final TextField tfNombre = new TextField("", skin);
        tfNombre.setMessageText(t("config.nombre.nuevo"));
        tfNombre.setMaxLength(60);
        c.add(tfNombre).width(420).height(46).padBottom(6).row();
        c.add(crearBoton(t("config.nombre.cambiar"), () -> {
            if (GestorUsuarios.cambiarNombreCompleto(tfNombre.getText())) {
                aviso(true, t("config.nombre.ok"));
                tfNombre.setText("");
            } else {
                aviso(false, t("config.nombre.error"));
            }
            reconstruir();
        })).width(420).height(46).padTop(8).padBottom(10).row();

        c.add(crearBoton(t("config.eliminar_cuenta"), () -> {
            confirmaEliminar = 1;
            reconstruir();
        }))
                .width(420).height(46).padTop(16);
    }

    private void avanzarEliminacion() {
        if (confirmaEliminar == 1) {
            confirmaEliminar = 2;
            reconstruir();
        } else {
            GestorUsuarios.eliminarCuenta();
            juego.nav.reiniciarCon(new PantallaLogin(juego));
        }
    }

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
            public void changed(ChangeEvent event, Actor actor) {
                actualizarRequisitos();
            }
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
            req[i].setTouchable(Touchable.disabled);
            req[i].setProgrammaticChangeEvents(false);
            c.add(req[i]).left().row();
        }
        c.add(crearBoton(t("config.clave.cambiar"), () -> {
            ResultadoClave r = GestorUsuarios.cambiarClave(tfActual.getText(), tfNueva.getText(), tfConf.getText());
            aviso(r.esExitoso(), t(r.getClaveMensaje()));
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

    private void imagen(Table c) {
        c.add(texto(t("config.imagen.elegir"))).colspan(4).width(400).padBottom(8).row();

        List<String> ids = new java.util.ArrayList<>(java.util.Arrays.asList(Avatares.PREDETERMINADOS));
        if (Avatares.hayPersonalizado()) {
            ids.add(Avatares.PERSONALIZADO);
        }
        Table galeria = new Table();
        for (int i = 0; i < ids.size(); i++) {
            final String id = ids.get(i);
            Table celda = new Table();
            celda.setBackground(juego.redondeado(id.equals(avatarSel) ? new Color(0.35f, 0.85f, 0.45f, 1f) : new Color(0.16f, 0.18f, 0.26f, 1f), 16));
            Actor av = Avatares.crear(juego, id, Sesion.getPerfil().getUsuario());
            av.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    avatarSel = id;
                    mensaje = "";
                    reconstruir();
                }
            });
            celda.add(av).size(70).pad(4);
            galeria.add(celda).pad(3);
            if (i % 4 == 3) {
                galeria.row();
            }
        }
        c.add(galeria).colspan(4).padBottom(10).row();

        c.add(texto(t("config.imagen.vista"))).colspan(4).width(400).row();
        c.add(Avatares.crear(juego, avatarSel, Sesion.getPerfil().getUsuario())).size(96).colspan(4).padBottom(10).row();

        c.add(crearBoton(t("config.imagen.subir"), ()
                -> SelectorArchivos.elegirImagen(archivo -> {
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
            if (GestorUsuarios.cambiarAvatar(avatarSel)) {
                aviso(true, t("config.imagen.ok"));
            } else {
                aviso(false, t("config.imagen.error"));
            }
            reconstruir();
        })).colspan(4).width(400).height(46);
    }

    private static float redondear(float v) {
        return Math.round(Math.max(0f, Math.min(1f, v)) * 10f) / 10f;
    }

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
                () -> {
                    pr.setVolumenMusica(redondear(pr.getVolumenMusica() - 0.1f));
                    guardar();
                    juego.audio.actualizarPreferencias();
                    reconstruir();
                },
                () -> {
                    pr.setVolumenMusica(redondear(pr.getVolumenMusica() + 0.1f));
                    guardar();
                    juego.audio.actualizarPreferencias();
                    reconstruir();
                });

        filaVolumen(c, "config.audio.efectos", pr.getVolumenEfectos(),
                () -> {
                    pr.setVolumenEfectos(redondear(pr.getVolumenEfectos() - 0.1f));
                    guardar();
                    reconstruir();
                },
                () -> {
                    pr.setVolumenEfectos(redondear(pr.getVolumenEfectos() + 0.1f));
                    guardar();
                    reconstruir();
                });

        final CheckBox cbEfectos = new CheckBox(
                " " + t("config.audio.silenciar_efectos"), skin);

        cbEfectos.setChecked(pr.isSilenciarEfectos());

        cbEfectos.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                pr.setSilenciarEfectos(cbEfectos.isChecked());
                guardar();
                juego.audio.actualizarPreferencias();
            }
        });

        final CheckBox cbMusica = new CheckBox(
                " " + t("config.audio.silenciar_musica"), skin);

        cbMusica.setChecked(pr.isSilenciarMusica());

        cbMusica.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                pr.setSilenciarMusica(cbMusica.isChecked());
                guardar();
                juego.audio.actualizarPreferencias();
            }
        });

        final CheckBox cbTodo = new CheckBox(
                " " + t("config.audio.silenciar_todo"), skin);

        cbTodo.setChecked(pr.isSilenciarTodo());

        cbTodo.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                pr.setSilenciarTodo(cbTodo.isChecked());
                guardar();
                juego.audio.actualizarPreferencias();
            }
        });

        c.add(cbEfectos).left().padBottom(6).row();
        c.add(cbMusica).left().padBottom(6).row();
        c.add(cbTodo).left().padBottom(12).row();

        selectorPista(c, "config.audio.pista_menu",
                pistaMenuTemporal, true);

        selectorPista(c, "config.audio.pista_mapa",
                pistaMapaTemporal, false);
    }

    private String nombrePista(String id) {
        switch (id) {
            case "Menu1":
                return "Menu 1";
            case "Menu2":
                return "Menu 2";
            case "Menu3":
                return "Menu 3";
            case "Menu4":
                return "Menu 4";
            case "Menu5":
                return "Menu 5";
            case "Menu6":
                return "Menu 6";
            default:
                return id;
        }
    }

    private void selectorPista(Table c, String clave,
            final String actual, final boolean menu) {

        c.add(texto(t(clave, nombrePista(actual))))
                .width(400)
                .left()
                .row();

        Table f = new Table();

        f.add(crearBoton("<", () -> cambiarPista(menu, -1)))
                .width(80).height(46).pad(3);

        f.add(crearBoton(">", () -> cambiarPista(menu, 1)))
                .width(80).height(46).pad(3);

        f.add(crearBoton(t("config.audio.guardar"), () -> {

            Preferencias pr = Sesion.getPreferencias();

            if (menu) {
                pr.setPistaMenu(pistaMenuTemporal);
                juego.audio.musica(pistaMenuTemporal);
            } else {
                pr.setPistaMapa(pistaMapaTemporal);
                juego.audio.musica(pistaMapaTemporal);
            }

            guardar();
            reconstruir();

        })).width(200).height(46).pad(3);

        c.add(f).left().padBottom(8).row();
    }

    private void cambiarPista(boolean menu, int delta) {

        String[] elegibles = Pistas.ELEGIBLES;

        String actual = menu
                ? pistaMenuTemporal
                : pistaMapaTemporal;

        int i = 0;

        for (int j = 0; j < elegibles.length; j++) {
            if (elegibles[j].equals(actual)) {
                i = j;
                break;
            }
        }

        int next = (i + delta) % elegibles.length;

        if (next < 0) {
            next += elegibles.length;
        }

        String nueva = elegibles[next];

        if (menu) {
            pistaMenuTemporal = nueva;
        } else {
            pistaMapaTemporal = nueva;
        }

        juego.audio.musica(nueva);

        reconstruir();
    }

    private void idioma(Table c) {
        c.add(texto(t("config.idioma.actual", t(Idiomas.getCodigo().equals("es") ? "config.idioma.es" : "config.idioma.en")))).width(400).padBottom(14).row();
        c.add(crearBoton(t("config.idioma.es"), () -> cambiarIdioma("es"))).width(300).height(54).pad(5).row();
        c.add(crearBoton(t("config.idioma.en"), () -> cambiarIdioma("en"))).width(300).height(54).pad(5);
    }

    private void cambiarIdioma(String codigo) {
        Idiomas.cargar(codigo);
        Sesion.getPreferencias().setIdioma(codigo);
        Sesion.getPerfil().setIdioma(codigo);
        guardar();
        aviso(true, "");
        reconstruir();
    }

    private void controles(Table c) {
        final Preferencias pr = Sesion.getPreferencias();
        String actual = t("config.controles." + pr.getControles());
        c.add(texto(t("config.controles.actual", actual))).width(400).padBottom(12).row();
        c.add(crearBoton(t("config.controles.tactil"), () -> {
            pr.setControles("tactil");
            guardar();
            aviso(true, t("config.guardado"));
            reconstruir();
        })).width(300).height(52).pad(5).row();
        c.add(crearBoton(t("config.controles.teclado"), () -> {
            pr.setControles("teclado");
            guardar();
            aviso(true, t("config.guardado"));
            reconstruir();
        })).width(300).height(52).pad(5);
    }

    private void log(Table c) {
        c.add(crearTitulo(t("config.log.titulo"))).padBottom(8).row();
        Estadisticas e = Sesion.getEstadisticas();
        List<RegistroPartida> h = e.getHistorial();
        if (h.isEmpty()) {
            c.add(texto(t("config.log.vacio"))).width(400).left().row();
        }
        for (int i = h.size() - 1, n = 0; i >= 0 && n < 12; i--, n++) {
            RegistroPartida r = h.get(i);
            String f = Formato.fecha(r.fecha);
            c.add(texto(r.victoria ? t("stats.historial.gano", r.nivel, r.puntaje, f) : t("stats.historial.perdio", r.nivel, f)))
                    .width(400).left().row();
        }
    }
}
