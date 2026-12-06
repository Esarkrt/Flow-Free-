package flowfree;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.IdentitySet;
import com.badlogic.gdx.utils.ObjectMap;
import flowfree.audio.GestorAudio;
import flowfree.eventos.ColaMensajes;
import flowfree.pantallas.Navegador;
import flowfree.pantallas.PantallaLogin;
import flowfree.persistencia.GestorUsuarios;
import flowfree.util.Avatares;
import flowfree.util.Constantes;
import flowfree.util.Estilos;
import flowfree.util.Fuentes;
import flowfree.util.Idiomas;
import java.io.File;

public class Main extends Game {
    public Skin skin;
    public Navegador nav;
    public GestorAudio audio;
    
    public final ColaMensajes mensajes = new ColaMensajes(2500);
    
    public final flowfree.modelo.Preferencias prefsSinSesion = new flowfree.modelo.Preferencias();
    private Texture blanco; 

    @Override
    public void create() {
        skin = cargarSkin();
        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        blanco = new Texture(pm);
        pm.dispose();
        estilizarSkin();

        GestorUsuarios.setRaiz(new File(Constantes.RAIZ_DATOS));
        GestorUsuarios.inicializar();                       
        cargarPrefsGlobal();
        Idiomas.cargar("es");
        audio = new GestorAudio();
        audio.setPrefsFallback(prefsSinSesion);
        audio.iniciar();                                    
        nav = new Navegador(this);
        nav.avanzar(new PantallaLogin(this));
    }

    
    private Skin cargarSkin() {
        Skin s = new Skin(new TextureAtlas(Gdx.files.internal("ui/uiskin.atlas")));
        for (String n : new String[] {"font-hd", "font-list-hd", "font-subtitle-hd", "font-window-hd"}) {
            Texture t = new Texture(Gdx.files.internal("ui/" + n + ".png"), true);
            t.setFilter(TextureFilter.MipMapLinearLinear, TextureFilter.Linear);
            s.add(n, t, Texture.class);
            s.add(n, new TextureRegion(t), TextureRegion.class);
        }
        s.load(Gdx.files.internal("ui/uiskin.json"));
        ajustarFuentes(s);
        return s;
    }

    
    private void ajustarFuentes(Skin s) {
        ObjectMap<String, BitmapFont> fuentes = s.getAll(BitmapFont.class);
        if (fuentes == null) return;
        IdentitySet<BitmapFont> vistas = new IdentitySet<>();
        for (BitmapFont f : fuentes.values()) {
            if (!vistas.add(f)) continue;
            f.getData().setScale(1f / Fuentes.ESCALA_HD);
            for (TextureRegion r : f.getRegions()) {
                r.getTexture().setFilter(TextureFilter.MipMapLinearLinear, TextureFilter.Linear);
            }
        }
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

    
    public Drawable fondo(Color c) {
        return new TextureRegionDrawable(new TextureRegion(blanco)).tint(c);
    }

    
    public Drawable panel(Color c) { return Estilos.panel(c, 20); }

    
    public Drawable sombra() { return Estilos.sombra(24); }

    
    public Drawable redondeado(Color c, int radio) { return Estilos.redondeado(c, radio); }

    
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
        nav.limpiar();                                      
        GestorUsuarios.cerrarSesion();                      
        guardarPrefsGlobal();
        super.dispose();
        audio.cerrar();                                     
        Avatares.liberar();
        Estilos.liberar();
        skin.dispose();
        blanco.dispose();
    }
}
