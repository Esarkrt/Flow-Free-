package flowfree.util;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Fabrica de dibujables "modernos" (tarjetas y botones con esquinas redondeadas,
 * degradado sutil y bordes suaves). Las texturas se generan una vez y se cachean.
 */
public final class Estilos {
    private static final Map<String, Drawable> CACHE = new HashMap<>();
    private static final List<Texture> TEXTURAS = new ArrayList<>();

    private Estilos() {}

    /** Rectangulo redondeado con degradado vertical y borde luminoso. */
    public static Drawable redondeado(Color color, int radio) {
        return crear(color, radio, 1f, false);
    }

    /** Igual que {@link #redondeado(Color, int)} pero con un borde mas marcado. */
    public static Drawable panel(Color color, int radio) {
        return crear(color, radio, 1f, true);
    }

    /** Sombra suave (negro translucido) para colocar detras de una tarjeta. */
    public static Drawable sombra(int radio) {
        return crear(new Color(0f, 0f, 0f, 0.45f), radio, 1.6f, false);
    }

    private static Drawable crear(Color color, int radio, float escala, boolean borde) {
        int r = Math.max(2, radio);
        String clave = color.toIntBits() + "#" + r + "#" + escala + "#" + borde;
        Drawable cacheado = CACHE.get(clave);
        if (cacheado != null) return cacheado;

        int size = r * 2 + 4;
        Pixmap pm = new Pixmap(size, size, Pixmap.Format.RGBA8888);
        float centro = size / 2f;
        float mitad = size / 2f;

        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                float qx = Math.abs(x + 0.5f - centro) - (mitad - r);
                float qy = Math.abs(y + 0.5f - centro) - (mitad - r);
                float d = (float) (Math.hypot(Math.max(qx, 0f), Math.max(qy, 0f))
                        + Math.min(Math.max(qx, qy), 0f) - r);
                float cobertura = Math.max(0f, Math.min(1f, 0.5f - d * escala));
                if (cobertura <= 0f) { pm.drawPixel(x, y, 0); continue; }

                float t = 1f - y / (float) size;            // 1 arriba, 0 abajo
                float luz = 0.14f * t;                       // degradado tipo cristal
                float rr = color.r + (1f - color.r) * luz;
                float gg = color.g + (1f - color.g) * luz;
                float bb = color.b + (1f - color.b) * luz;
                if (borde && d > -1.6f) {                    // filo interior mas claro
                    rr = Math.min(1f, rr + 0.22f);
                    gg = Math.min(1f, gg + 0.22f);
                    bb = Math.min(1f, bb + 0.22f);
                }
                int a = Math.round(color.a * cobertura * 255f);
                pm.drawPixel(x, y,
                        (Math.round(rr * 255f) << 24) | (Math.round(gg * 255f) << 16)
                        | (Math.round(bb * 255f) << 8) | a);
            }
        }

        Texture tex = new Texture(pm);
        tex.setFilter(TextureFilter.Linear, TextureFilter.Linear);
        pm.dispose();
        TEXTURAS.add(tex);

        NinePatch patch = new NinePatch(new TextureRegion(tex), r, r, r, r);
        Drawable d = new NinePatchDrawable(patch);
        CACHE.put(clave, d);
        return d;
    }

    /** Libera todas las texturas generadas (al cerrar el juego). */
    public static void liberar() {
        for (Texture t : TEXTURAS) t.dispose();
        TEXTURAS.clear();
        CACHE.clear();
    }
}
