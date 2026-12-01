package flowfree.modelo;

import java.io.File;

/** Usuario que tiene la sesion abierta (datos ya cargados en memoria). */
public final class Sesion {
    private static Perfil perfil;
    private static Preferencias preferencias;
    private static Estadisticas estadisticas;
    private static File carpeta;

    private Sesion() {}

    public static void iniciar(Perfil p, Preferencias pr, Estadisticas e, File c) {
        perfil = p; preferencias = pr; estadisticas = e; carpeta = c;
    }

    public static void cerrar() { perfil = null; preferencias = null; estadisticas = null; carpeta = null; }
    public static boolean activa() { return perfil != null; }
    public static Perfil getPerfil() { return perfil; }
    public static Preferencias getPreferencias() { return preferencias; }
    public static Estadisticas getEstadisticas() { return estadisticas; }
    public static File getCarpeta() { return carpeta; }
    public static void setCarpeta(File c) { carpeta = c; }
}
