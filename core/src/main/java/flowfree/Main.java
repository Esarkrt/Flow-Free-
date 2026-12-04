package flowfree;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import flowfree.audio.GestorAudio;
import flowfree.eventos.ColaMensajes;
import flowfree.pantallas.Navegador;
import flowfree.pantallas.PantallaLogin;
import flowfree.persistencia.GestorUsuarios;
import flowfree.util.Avatares;
import flowfree.util.Constantes;
import flowfree.util.Estilos;
import flowfree.util.Idiomas;
import java.io.File;

public class Main extends Game {
    public Skin skin;
    public Navegador nav;
    public GestorAudio audio;
    /** Cola de mensajes en pantalla ("nivel desbloqueado", "nuevo record"...): se muestran uno tras otro. */
    public final ColaMensajes mensajes = new ColaMensajes(2500);
    /** Preferencias temporales antes de iniciar sesión (para volumen en Login/Registro). */
    public final flowfree.modelo.Preferencias prefsSinSesion = new flowfree.modelo.Preferencias();
    private Texture blanco;     // 1x1 blanco: sirve para pintar fondos de cualquier color

    @Override
    public void create() {
        skin = new Skin(Gdx.files.internal("ui/uiskin.json"));
        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        blanco = new Texture(pm);
        pm.dispose();
        estilizarSkin();

        GestorUsuarios.setRaiz(new File(Constantes.RAIZ_DATOS));
        GestorUsuarios.inicializar();                       // verifica que exista la carpeta de datos
        cargarPrefsGlobal();
        Idiomas.cargar("es");
        audio = new GestorAudio();
        audio.setPrefsFallback(prefsSinSesion);
        audio.iniciar();                                    // arranca el hilo de audio
        nav = new Navegador(this);
        nav.avanzar(new PantallaLogin(this));
    }

    private void cargarPrefsGlobal() {
        try {
            java.io.File f = new java.io.File(Constantes.RAIZ_DATOS, "prefs_global.dat");
            if (f.exists()) {
                flowfree.modelo.Preferencias p = flowfree.persistencia.GestorArchivos.cargar(f, flowfree.modelo.Preferencias.class);
                if (p != null) {
                    prefsSinSesion.setVolumenMusica(p.getVolumenMusica());
                    prefsSinSesion.setVolumenEfectos(p.getVolumenEfectos());
                    prefsSinSesion.setSilencio(p.isSilencio());
                    prefsSinSesion.setMusicaActiva(p.isMusicaActiva());
                    prefsSinSesion.setPistaMenu(p.getPistaMenu());
                    prefsSinSesion.setPistaMapa(p.getPistaMapa());
                }
            }
        } catch (Exception e) {
            System.err.println("[Main] No se pudieron cargar prefs globales: " + e);
        }
    }

    public void guardarPrefsGlobal() {
        try {
            java.io.File f = new java.io.File(Constantes.RAIZ_DATOS, "prefs_global.dat");
            flowfree.persistencia.GestorArchivos.guardar(prefsSinSesion, f);
        } catch (Exception e) {
            System.err.println("[Main] No se pudieron guardar prefs globales: " + e);
        }
    }

    /** Un rectangulo liso del color indicado (admite transparencia). */
    public Drawable fondo(Color c) {
        return new TextureRegionDrawable(new TextureRegion(blanco)).tint(c);
    }

    /** Tarjeta redondeada con degradado y borde, estilo "app movil". */
    public Drawable panel(Color c) { return Estilos.panel(c, 20); }

    /** Sombra redondeada para poner detras de una tarjeta. */
    public Drawable sombra() { return Estilos.sombra(24); }

    /** Boton redondeado (se usa tambien para las celdas de avatares y los paneles de pausa). */
    public Drawable redondeado(Color c, int radio) { return Estilos.redondeado(c, radio); }

    /** Aplica el estilo redondeado a los botones y campos de texto del skin. */
    private void estilizarSkin() {
        TextButton.TextButtonStyle bt = skin.get(TextButton.TextButtonStyle.class);
        if (bt != null) {
            bt.up = Estilos.redondeado(new Color(0.20f, 0.36f, 0.92f, 1f), 16);
            bt.over = Estilos.redondeado(new Color(0.34f, 0.54f, 0.99f, 1f), 16);
            bt.down = Estilos.redondeado(new Color(0.12f, 0.23f, 0.66f, 1f), 16);
            bt.disabled = Estilos.redondeado(new Color(0.27f, 0.29f, 0.40f, 1f), 16);
            bt.pressedOffsetY = -2f;
        }
        TextField.TextFieldStyle tf = skin.get(TextField.TextFieldStyle.class);
        if (tf != null) {
            tf.background = Estilos.redondeado(new Color(0.09f, 0.11f, 0.25f, 1f), 14);
            tf.focusedBackground = Estilos.redondeado(new Color(0.15f, 0.19f, 0.40f, 1f), 14);
            tf.disabledBackground = Estilos.redondeado(new Color(0.11f, 0.12f, 0.20f, 1f), 14);
            tf.messageFontColor = new Color(0.62f, 0.68f, 0.86f, 1f);
        }
    }

    @Override
    public void dispose() {
        nav.limpiar();                                      // primero se detienen los hilos de nivel y se guarda su partida
        GestorUsuarios.cerrarSesion();                      // luego se cierra la sesion con todos los datos guardados
        guardarPrefsGlobal();
        super.dispose();
        audio.cerrar();                                     // detiene el hilo de audio y libera la musica
        Avatares.liberar();
        Estilos.liberar();
        skin.dispose();
        blanco.dispose();
    }
}
