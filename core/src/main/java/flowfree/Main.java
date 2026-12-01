package flowfree;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import flowfree.audio.GestorAudio;
import flowfree.eventos.ColaMensajes;
import flowfree.pantallas.Navegador;
import flowfree.pantallas.PantallaLogin;
import flowfree.persistencia.GestorUsuarios;
import flowfree.util.Avatares;
import flowfree.util.Constantes;
import flowfree.util.Idiomas;
import java.io.File;

public class Main extends Game {
    public Skin skin;
    public Navegador nav;
    public GestorAudio audio;
    /** Cola de mensajes en pantalla ("nivel desbloqueado", "nuevo record"...): se muestran uno tras otro. */
    public final ColaMensajes mensajes = new ColaMensajes(2500);
    private Texture blanco;     // 1x1 blanco: sirve para pintar fondos de cualquier color

    @Override
    public void create() {
        skin = new Skin(Gdx.files.internal("ui/uiskin.json"));
        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        blanco = new Texture(pm);
        pm.dispose();

        GestorUsuarios.setRaiz(new File(Constantes.RAIZ_DATOS));
        GestorUsuarios.inicializar();                       // verifica que exista la carpeta de datos
        Idiomas.cargar("es");
        audio = new GestorAudio();
        audio.iniciar();                                    // arranca el hilo de audio
        nav = new Navegador(this);
        nav.avanzar(new PantallaLogin(this));
    }

    /** Un rectangulo liso del color indicado (admite transparencia). */
    public Drawable fondo(Color c) {
        return new TextureRegionDrawable(new TextureRegion(blanco)).tint(c);
    }

    @Override
    public void dispose() {
        GestorUsuarios.cerrarSesion();                      // guarda lo pendiente al cerrar la ventana
        super.dispose();
        nav.limpiar();
        audio.cerrar();                                     // detiene el hilo de audio y libera la musica
        Avatares.liberar();
        skin.dispose();
        blanco.dispose();
    }
}
