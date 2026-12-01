package flowfree.util;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.utils.Align;
import flowfree.Main;
import flowfree.modelo.Sesion;
import java.io.File;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/** Avatares: 8 imagenes incluidas en el proyecto (assets/avatares) y la foto propia del usuario (avatar.png en su carpeta). */
public final class Avatares {
    public static final String PERSONALIZADO = "personalizado";
    public static final String[] PREDETERMINADOS = { "avatar_1", "avatar_2", "avatar_3", "avatar_4", "avatar_5", "avatar_6", "avatar_7", "avatar_8" };

    private static final Map<String, Texture> cache = new HashMap<>();
    private static final Color[] PALETA = {
        new Color(0.91f, 0.30f, 0.24f, 1f), new Color(0.20f, 0.60f, 0.86f, 1f), new Color(0.18f, 0.80f, 0.44f, 1f),
        new Color(0.61f, 0.35f, 0.71f, 1f), new Color(0.90f, 0.49f, 0.13f, 1f), new Color(0.10f, 0.74f, 0.77f, 1f)
    };

    private Avatares() {}

    public static File archivoPersonalizado() {
        return Sesion.activa() ? new File(Sesion.getCarpeta(), "avatar.png") : null;
    }

    public static boolean hayPersonalizado() {
        File f = archivoPersonalizado();
        return f != null && f.isFile();
    }

    private static Texture textura(String id) {
        boolean propio = PERSONALIZADO.equals(id);
        File f = propio ? archivoPersonalizado() : null;
        if (propio && (f == null || !f.isFile())) return null;
        String clave = propio ? PERSONALIZADO + ":" + f.getPath() : id;
        Texture t = cache.get(clave);
        if (t == null) {
            try {
                FileHandle fh = propio ? Gdx.files.absolute(f.getPath()) : Gdx.files.internal("avatares/" + id + ".png");
                t = new Texture(fh);
                t.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
                cache.put(clave, t);
            } catch (RuntimeException e) {
                System.err.println("[Avatares] No se pudo cargar " + id + ": " + e);
                return null;
            }
        }
        return t;
    }

    /** Un actor con el avatar. Si la imagen no se puede cargar, un cuadro de color con la inicial. */
    public static Actor crear(Main juego, String id, String nombre) {
        Texture t = textura(id);
        if (t != null) return new Image(t);
        int h = id == null ? 0 : Math.abs(id.hashCode() % PALETA.length);
        Image fondo = new Image(juego.fondo(PALETA[h]));
        String ini = (nombre == null || nombre.trim().isEmpty()) ? "?" : nombre.trim().substring(0, 1).toUpperCase();
        Label letra = new Label(ini, juego.skin);
        letra.setAlignment(Align.center);
        Stack s = new Stack();
        s.add(fondo);
        s.add(letra);
        return s;
    }

    /** Hay que llamarlo cuando cambia la foto propia, para que se vuelva a leer del disco. */
    public static void invalidarPersonalizado() {
        Iterator<Map.Entry<String, Texture>> it = cache.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Texture> e = it.next();
            if (e.getKey().startsWith(PERSONALIZADO)) {
                e.getValue().dispose();
                it.remove();
            }
        }
    }

    public static void liberar() {
        for (Texture t : cache.values()) t.dispose();
        cache.clear();
    }
}
