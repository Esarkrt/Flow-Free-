package flowfree.modelo;

import java.io.File;

/**
 * Usuario que tiene la sesion abierta (datos ya cargados en memoria).
 */
public final class Sesion {

    // volatile: el hilo de guardado y el de logica leen estos datos mientras la interfaz los escribe
    private static volatile Perfil perfil;
    private static volatile Preferencias preferencias;
    private static volatile Estadisticas estadisticas;
    private static volatile File carpeta;

    private Sesion() {
    }

    public static synchronized void iniciar(Perfil p, Preferencias pr, Estadisticas e, File c) {
        perfil = p;
        preferencias = pr;
        estadisticas = e;
        carpeta = c;
    }

    /**
     * Se sincroniza para que el guardado en segundo plano no escriba una sesion
     * a medias.
     */
    public static synchronized void cerrar() {
        perfil = null;
        preferencias = null;
        estadisticas = null;
        carpeta = null;
    }

    public static boolean activa() {
        return perfil != null;
    }

    public static Perfil getPerfil() {
        return perfil;
    }

    public static Preferencias getPreferencias() {
        return preferencias;
    }

    public static Estadisticas getEstadisticas() {
        return estadisticas;
    }

    public static File getCarpeta() {
        return carpeta;
    }

    public static synchronized void setCarpeta(File c) {
        carpeta = c;
    }
}
