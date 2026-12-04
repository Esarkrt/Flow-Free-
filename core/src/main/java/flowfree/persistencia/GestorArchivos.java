package flowfree.persistencia;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

/** Lectura/escritura segura de archivos binarios (serializacion) y borrado recursivo. */
public final class GestorArchivos {
    private GestorArchivos() {}

    private static void log(String msg, Exception e) {
        System.err.println("[Archivos] " + msg + " -> " + e);
    }

    /** Guarda en un archivo temporal y luego lo mueve: si se corta a la mitad no queda un archivo danado. */
    public static boolean guardar(Serializable objeto, File destino) {
        File tmp = new File(destino.getPath() + ".tmp");
        try {
            File padre = destino.getParentFile();
            if (padre != null) padre.mkdirs();
            try (ObjectOutputStream out = new ObjectOutputStream(new BufferedOutputStream(new FileOutputStream(tmp)))) {
                out.writeObject(objeto);
            }
            Files.move(tmp.toPath(), destino.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (IOException | RuntimeException e) {
            log("No se pudo guardar " + destino, e);
            tmp.delete();                                  // no dejar temporales huerfanos
            return false;
        }
    }

    /** Devuelve null si el archivo no existe o esta danado (nunca lanza excepcion). */
    public static <T> T cargar(File origen, Class<T> tipo) {
        if (!origen.isFile()) return null;
        try (ObjectInputStream in = new ObjectInputStream(new BufferedInputStream(new FileInputStream(origen)))) {
            return tipo.cast(in.readObject());
        } catch (IOException | ClassNotFoundException | RuntimeException e) {
            log("Archivo danado: " + origen, e);
            return null;
        }
    }

    /** RECURSIVA (archivos): borra un archivo o una carpeta completa. */
    public static void borrarRecursivo(File f) {
        if (f == null || !f.exists()) return;               // condicion de parada
        if (f.isDirectory()) {
            File[] hijos = f.listFiles();
            if (hijos != null) {
                for (File h : hijos) borrarRecursivo(h);     // llamada recursiva
            }
        }
        f.delete();
    }
}
