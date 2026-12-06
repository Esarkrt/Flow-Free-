package flowfree.persistencia;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.RandomAccessFile;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.zip.CRC32;

// Lectura/escritura binaria con RandomAccessFile y serializacion de objetos.
public final class GestorArchivos {
    private GestorArchivos() {}

    // Cabecera del archivo: magia + version + largo de los datos + CRC32.
    private static final int MAGIA = 0x46464441;              // "FFDA"
    private static final int VERSION = 1;
    private static final int CABECERA = 4 + 4 + 8 + 8;

    private static void log(String msg, Exception e) {
        System.err.println("[Archivos] " + msg + " -> " + e);
    }

    /** Serializa el objeto y lo escribe con RandomAccessFile en un temporal; luego lo mueve. */
    public static boolean guardar(Serializable objeto, File destino) {
        File tmp = new File(destino.getPath() + ".tmp");
        try {
            byte[] datos = serializar(objeto);
            File padre = destino.getParentFile();
            if (padre != null) padre.mkdirs();
            try (RandomAccessFile raf = new RandomAccessFile(tmp, "rw")) {
                raf.setLength(0);                              // borra restos de un intento anterior
                raf.writeInt(MAGIA);
                raf.writeInt(VERSION);
                raf.writeLong(datos.length);
                raf.writeLong(crc(datos));
                raf.write(datos);
                raf.getFD().sync();                            // fuerza el contenido a disco antes de mover
            }
            Files.move(tmp.toPath(), destino.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (IOException | RuntimeException e) {
            log("No se pudo guardar " + destino, e);
            tmp.delete();                                      // no dejar temporales huerfanos
            return false;
        }
    }

    /** Lee el archivo con RandomAccessFile, valida la cabecera y deserializa el objeto. */
    public static <T> T cargar(File origen, Class<T> tipo) {
        if (!origen.isFile()) return null;
        try (RandomAccessFile raf = new RandomAccessFile(origen, "r")) {
            long largo = raf.length();
            if (largo <= 0 || largo > Integer.MAX_VALUE) throw new IOException("Tamano invalido: " + largo);
            byte[] archivo = new byte[(int) largo];
            raf.readFully(archivo);
            return tipo.cast(deserializar(extraerDatos(archivo)));
        } catch (IOException | ClassNotFoundException | RuntimeException e) {
            log("Archivo danado: " + origen, e);
            return null;
        }
    }

    /** RECURSIVA (archivos): borra un archivo o una carpeta completa. */
    public static void borrarRecursivo(File f) {
        if (f == null || !f.exists()) return;                  // condicion de parada
        if (f.isDirectory()) {
            File[] hijos = f.listFiles();
            if (hijos != null) {
                for (File h : hijos) borrarRecursivo(h);       // llamada recursiva
            }
        }
        f.delete();
    }

    // ------------------------------------------------------------ formato binario
    /** Convierte el objeto Serializable en bytes con ObjectOutputStream. */
    private static byte[] serializar(Serializable objeto) throws IOException {
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(buf)) {
            out.writeObject(objeto);
        }
        return buf.toByteArray();
    }

    /** Reconstruye el objeto a partir de los bytes con ObjectInputStream. */
    private static Object deserializar(byte[] datos) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(datos))) {
            return in.readObject();
        }
    }

    /** Devuelve los datos del objeto; acepta tambien .dat antiguos sin cabecera. */
    private static byte[] extraerDatos(byte[] archivo) throws IOException {
        if (archivo.length < CABECERA) return archivo;         // formato antiguo: serializacion directa
        DataInputStream in = new DataInputStream(new ByteArrayInputStream(archivo));
        if (in.readInt() != MAGIA) return archivo;             // sin magia: archivo de una version anterior
        int version = in.readInt();
        if (version != VERSION) throw new IOException("Version no soportada: " + version);
        long largo = in.readLong();
        long crcEsperado = in.readLong();
        if (largo < 0 || largo > archivo.length - CABECERA || CABECERA + largo != archivo.length) {
            throw new IOException("Largo invalido: " + largo);
        }
        byte[] datos = new byte[(int) largo];
        in.readFully(datos);
        if (crc(datos) != crcEsperado) throw new IOException("CRC incorrecto");
        return datos;
    }

    private static long crc(byte[] datos) {
        CRC32 crc = new CRC32();
        crc.update(datos, 0, datos.length);
        return crc.getValue();
    }
}
