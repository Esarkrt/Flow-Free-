package flowfree.util;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

/** Convierte cualquier imagen (png, jpg, gif, bmp) en un avatar cuadrado de 128x128 guardado como PNG. */
public final class ImportadorImagen {
    public static final int LADO = 128;

    private ImportadorImagen() {}

    /** Recorta el centro en cuadrado, lo reduce a 128x128 y lo guarda en 'destino'. Devuelve false si no es una imagen valida. */
    public static boolean importar(File origen, File destino) {
        try {
            BufferedImage src = ImageIO.read(origen);
            if (src == null) return false;
            int lado = Math.min(src.getWidth(), src.getHeight());
            BufferedImage recorte = src.getSubimage((src.getWidth() - lado) / 2, (src.getHeight() - lado) / 2, lado, lado);
            BufferedImage out = new BufferedImage(LADO, LADO, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = out.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(recorte, 0, 0, LADO, LADO, null);
            g.dispose();
            File padre = destino.getParentFile();
            if (padre != null) padre.mkdirs();
            return ImageIO.write(out, "png", destino);
        } catch (IOException | RuntimeException e) {
            System.err.println("[Imagen] No se pudo importar " + origen + ": " + e);
            return false;
        }
    }
}
