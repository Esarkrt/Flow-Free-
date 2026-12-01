package flowfree.util;

import java.text.SimpleDateFormat;
import java.util.Date;

/** Formato de tiempos y fechas para mostrar en pantalla. */
public final class Formato {
    private Formato() {}

    /** m:ss, o h:mm:ss si pasa de una hora. */
    public static String tiempo(long seg) {
        seg = Math.max(0, seg);
        long h = seg / 3600, m = (seg % 3600) / 60, s = seg % 60;
        return h > 0 ? String.format("%d:%02d:%02d", h, m, s) : String.format("%d:%02d", m, s);
    }

    public static String fecha(long ms) {
        return new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date(ms));
    }
}
