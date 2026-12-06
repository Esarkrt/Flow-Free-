package flowfree;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.glutils.HdpiMode;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.ui.CheckBox;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import flowfree.audio.GestorAudio;
import flowfree.modelo.Preferencias;
import flowfree.modelo.Sesion;
import flowfree.pantallas.PantallaConfig;
import flowfree.persistencia.GestorUsuarios;
import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/** Prueba de integracion: los CheckBox de audio cambian el volumen real de la musica. */
public class ProbarSilencio extends ApplicationAdapter {

    private final File raiz = new File("C:/Users/Admin/AppData/Local/Temp/opencode/mute_test_data");
    private Main juego;
    private GestorAudio audio;
    private PantallaConfig config;
    private CheckBox cbSil, cbMus;
    private int frame = 0;
    private int fallos = 0;

    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration c = new Lwjgl3ApplicationConfiguration();
        c.setWindowedMode(480, 854);
        c.setInitialVisible(false);
        c.setHdpiMode(HdpiMode.Pixels);
        c.useVsync(false);
        new Lwjgl3Application(new ProbarSilencio(), c);
    }

    @Override
    public void create() {
        borrar(raiz);
        GestorUsuarios.setRaiz(raiz);
        GestorUsuarios.inicializar();
        System.out.println("registro: " + GestorUsuarios.registrar("mute", "Mute Test", "Abcdef1!", "Abcdef1!"));
        System.out.println("login: " + GestorUsuarios.iniciarSesion("mute", "Abcdef1!"));

        juego = new Main();
        try {
            Method m = Main.class.getDeclaredMethod("cargarSkin");
            m.setAccessible(true);
            juego.skin = (Skin) m.invoke(juego);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        audio = new GestorAudio();
        audio.setPrefsFallback(juego.prefsSinSesion);
        audio.iniciar();
        juego.audio = audio;

        config = new PantallaConfig(juego);
        try {
            Field f = PantallaConfig.class.getDeclaredField("seccion");
            f.setAccessible(true);
            Class<?> en = Class.forName("flowfree.pantallas.PantallaConfig$Seccion");
            Object audioEnum = null;
            for (Object o : en.getEnumConstants()) {
                if (o.toString().equals("AUDIO")) audioEnum = o;
            }
            f.set(config, audioEnum);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        config.show();
        audio.musica("mgs_1");

        com.badlogic.gdx.scenes.scene2d.Stage stage;
        try {
            Field f = Class.forName("flowfree.pantallas.PantallaBase").getDeclaredField("stage");
            f.setAccessible(true);
            stage = (com.badlogic.gdx.scenes.scene2d.Stage) f.get(config);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        cbSil = buscar(stage.getRoot(), "Silenciar");
        cbMus = buscar(stage.getRoot(), "M\u00fasica activada");
        System.out.println("checkbox silencio: " + (cbSil != null) + "  musica: " + (cbMus != null));
        if (cbSil == null || cbMus == null) {
            fallos++;
            Gdx.app.exit();
        }
    }

    private CheckBox buscar(Group g, String texto) {
        for (Actor a : g.getChildren()) {
            if (a instanceof CheckBox) {
                CheckBox cb = (CheckBox) a;
                if (cb.getLabel().getText().toString().contains(texto)) return cb;
            }
            if (a instanceof Group) {
                CheckBox cb = buscar((Group) a, texto);
                if (cb != null) return cb;
            }
        }
        return null;
    }

    private float volumenActual() {
        try {
            Field f = GestorAudio.class.getDeclaredField("actual");
            f.setAccessible(true);
            Music m = (Music) f.get(audio);
            return m == null ? -1f : m.getVolume();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void clic(CheckBox cb) {
        com.badlogic.gdx.math.Vector2 v = cb.localToStageCoordinates(
                new com.badlogic.gdx.math.Vector2(cb.getWidth() / 2f, cb.getHeight() / 2f));
        com.badlogic.gdx.scenes.scene2d.Stage stage;
        try {
            Field f = Class.forName("flowfree.pantallas.PantallaBase").getDeclaredField("stage");
            f.setAccessible(true);
            stage = (com.badlogic.gdx.scenes.scene2d.Stage) f.get(config);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        int sy = Gdx.graphics.getHeight() - (int) v.y;   // Stage espera coordenadas de pantalla (y abajo)
        System.out.println("clic en stage " + v + " -> pantalla " + (int) v.x + "," + sy);
        stage.touchDown((int) v.x, sy, 0, 0);
        stage.touchUp((int) v.x, sy, 0, 0);
    }

    private void capturar(String ruta) {
        com.badlogic.gdx.graphics.Pixmap p = com.badlogic.gdx.utils.ScreenUtils.getFrameBufferPixmap(
                0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
        com.badlogic.gdx.graphics.PixmapIO.writePNG(Gdx.files.absolute(ruta), p);
        p.dispose();
        System.out.println("captura: " + ruta);
    }

    private void comprobar(String paso, float v, boolean silencio, boolean musicaActiva) {
        Preferencias p = Sesion.getPreferencias();
        boolean ok = Math.abs(v - (silencio || !musicaActiva ? 0f : p.getVolumenMusica())) < 0.02f
                && p.isSilencio() == silencio && p.isMusicaActiva() == musicaActiva;
        System.out.println((ok ? "OK   " : "FALLO") + " " + paso + " -> volumen=" + v
                + " silencio=" + p.isSilencio() + " musicaActiva=" + p.isMusicaActiva());
        if (!ok) fallos++;
    }

    @Override
    public void render() {
        if (cbSil == null) return;
        config.render(Gdx.graphics.getDeltaTime());
        frame++;
        if (frame == 70) {
            comprobar("inicio", volumenActual(), false, true);
            capturar("C:/Users/Admin/AppData/Local/Temp/opencode/config_audio_off.png");
            System.out.println("pos silencio: " + cbSil.getX() + "," + cbSil.getY() + " " + cbSil.getWidth() + "x" + cbSil.getHeight());
            clic(cbSil);
        } else if (frame == 140) {
            System.out.println("tras clic real: checked=" + cbSil.isChecked());
            comprobar("silencio ON", volumenActual(), true, true);
            System.out.println("estado visual silencio=" + cbSil.isChecked());
            capturar("C:/Users/Admin/AppData/Local/Temp/opencode/config_audio_on.png");
            clic(cbSil);
        } else if (frame == 210) {
            comprobar("silencio OFF", volumenActual(), false, true);
            clic(cbMus);
        } else if (frame == 280) {
            comprobar("musica OFF", volumenActual(), false, false);
            clic(cbMus);
        } else if (frame == 350) {
            comprobar("musica ON", volumenActual(), false, true);
            System.out.println(fallos == 0 ? "SILENCIO OK" : "SILENCIO CON FALLOS: " + fallos);
            Gdx.app.exit();
        }
    }

    private static void borrar(File f) {
        if (f == null || !f.exists()) return;
        if (f.isDirectory()) {
            File[] hijos = f.listFiles();
            if (hijos != null) for (File h : hijos) borrar(h);
        }
        f.delete();
    }

    @Override
    public void dispose() {
        if (config != null) config.dispose();
        if (audio != null) audio.cerrar();
        if (juego != null && juego.skin != null) juego.skin.dispose();
        Sesion.cerrar();
        borrar(raiz);
    }
}
