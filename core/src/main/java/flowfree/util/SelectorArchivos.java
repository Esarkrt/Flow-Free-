package flowfree.util;

import com.badlogic.gdx.Gdx;
import java.io.File;
import java.util.function.Consumer;
import javax.swing.JFileChooser;
import javax.swing.UIManager;
import javax.swing.filechooser.FileNameExtensionFilter;

/** Dialogo del sistema para elegir una imagen (libGDX no trae uno). Se abre en su propio hilo para no congelar el juego. */
public final class SelectorArchivos {
    private SelectorArchivos() {}

    /** Al elegir un archivo, 'alElegir' se ejecuta en el hilo grafico del juego. Si se cancela, no pasa nada. */
    public static void elegirImagen(final Consumer<File> alElegir) {
        Thread t = new Thread(new Runnable() {
            @Override
            public void run() {
                File elegido = null;
                try {
                    try {
                        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                    } catch (Exception ignorar) { }
                    JFileChooser fc = new JFileChooser();
                    fc.setFileFilter(new FileNameExtensionFilter("Im\u00e1genes (png, jpg, gif, bmp)", "png", "jpg", "jpeg", "gif", "bmp"));
                    if (fc.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) elegido = fc.getSelectedFile();
                } catch (Throwable e) {
                    System.err.println("[Selector] No se pudo abrir el dialogo: " + e);
                }
                final File f = elegido;
                if (f != null) {
                    Gdx.app.postRunnable(new Runnable() {
                        @Override
                        public void run() { alElegir.accept(f); }
                    });
                }
            }
        }, "FF-selector");
        t.setDaemon(true);
        t.start();
    }
}
