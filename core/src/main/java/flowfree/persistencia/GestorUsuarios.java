package flowfree.persistencia;

import flowfree.modelo.*;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Cuentas de usuario sobre archivos binarios.
 *
 * datos/usuarios/NOMBRE/perfil.dat, preferencias.dat, estadisticas.dat y la carpeta partidas/.
 */
public final class GestorUsuarios {
    public static final String AVATAR_POR_DEFECTO = "avatar_1";
    private static final Pattern USUARIO_VALIDO = Pattern.compile("^[A-Za-z0-9_]{3,20}$");

    private static File raiz = new File("datos");

    private GestorUsuarios() {}

    public static void setRaiz(File r) { raiz = r; }
    private static File dirUsuarios() { return new File(raiz, "usuarios"); }

    /** Verifica que exista la carpeta del sistema al iniciar. */
    public static void inicializar() { dirUsuarios().mkdirs(); }

    // ------------------------------------------------------------ utilidades
    /** Un nombre de usuario se usa como nombre de carpeta: solo letras, numeros y _ (evita rutas como "../"). */
    public static boolean usuarioValido(String u) { return u != null && USUARIO_VALIDO.matcher(u).matches(); }

    /** Carpeta real del usuario (sin distinguir mayusculas, como Windows) o null si no existe. */
    private static File carpetaDe(String usuario) {
        if (!usuarioValido(usuario)) return null;
        File[] hijos = dirUsuarios().listFiles();
        if (hijos == null) return null;
        for (File h : hijos) if (h.isDirectory() && h.getName().equalsIgnoreCase(usuario)) return h;
        return null;
    }

    public static boolean existeUsuario(String usuario) { return carpetaDe(usuario) != null; }
    public static File carpetaPartidas(File carpetaUsuario) { return new File(carpetaUsuario, "partidas"); }

    private static File fPerfil(File c) { return new File(c, "perfil.dat"); }
    private static File fPrefs(File c) { return new File(c, "preferencias.dat"); }
    private static File fStats(File c) { return new File(c, "estadisticas.dat"); }

    // ------------------------------------------------------------ registro
    public static ResultadoRegistro registrar(String usuario, String clave, String confirmacion) {
        if (usuario == null || usuario.isEmpty() || clave == null || clave.isEmpty()) return ResultadoRegistro.CAMPOS_VACIOS;
        if (!usuarioValido(usuario)) return ResultadoRegistro.USUARIO_INVALIDO;
        if (existeUsuario(usuario)) return ResultadoRegistro.USUARIO_EXISTE;
        if (!Seguridad.claveValida(clave)) return ResultadoRegistro.CLAVE_DEBIL;
        if (!clave.equals(confirmacion)) return ResultadoRegistro.CLAVES_DISTINTAS;

        File carpeta = new File(dirUsuarios(), usuario);
        String sal = Seguridad.nuevaSal();
        // No se pide nombre completo: el usuario es el nombre visible en el juego.
        Perfil perfil = new Perfil(usuario, usuario, sal, Seguridad.hash(clave, sal), AVATAR_POR_DEFECTO);
        boolean ok = carpetaPartidas(carpeta).mkdirs()
                && GestorArchivos.guardar(perfil, fPerfil(carpeta))
                && GestorArchivos.guardar(new Preferencias(), fPrefs(carpeta))
                && GestorArchivos.guardar(new Estadisticas(), fStats(carpeta));
        if (!ok) {
            GestorArchivos.borrarRecursivo(carpeta);          // no dejar una cuenta a medias
            return ResultadoRegistro.ERROR_ARCHIVO;
        }
        return ResultadoRegistro.OK;
    }

    // ------------------------------------------------------------ inicio de sesion
    public static ResultadoLogin iniciarSesion(String usuario, String clave) {
        if (usuario == null || usuario.isEmpty() || clave == null || clave.isEmpty()) return ResultadoLogin.CAMPOS_VACIOS;
        File carpeta = carpetaDe(usuario);
        if (carpeta == null) return ResultadoLogin.USUARIO_INEXISTENTE;

        Perfil perfil = GestorArchivos.cargar(fPerfil(carpeta), Perfil.class);
        if (perfil == null) return ResultadoLogin.ARCHIVO_DANADO;     // sin perfil no se puede verificar la clave
        if (!Seguridad.formatoValido(perfil.getSal(), perfil.getHashClave())) return ResultadoLogin.ARCHIVO_DANADO;
        if (!Seguridad.verificar(clave, perfil.getSal(), perfil.getHashClave())) return ResultadoLogin.CLAVE_INCORRECTA;

        // los demas archivos se recrean si faltan o estan danados
        Preferencias prefs = GestorArchivos.cargar(fPrefs(carpeta), Preferencias.class);
        if (prefs == null) { prefs = new Preferencias(); GestorArchivos.guardar(prefs, fPrefs(carpeta)); }
        Estadisticas stats = GestorArchivos.cargar(fStats(carpeta), Estadisticas.class);
        if (stats == null) { stats = new Estadisticas(); GestorArchivos.guardar(stats, fStats(carpeta)); }
        carpetaPartidas(carpeta).mkdirs();

        // El idioma se guarda en el perfil (requisito 4.5.d); se sincroniza con las preferencias.
        String idioma = "en".equals(perfil.getIdioma()) ? "en" : "es";
        perfil.setIdioma(idioma);
        prefs.setIdioma(idioma);

        perfil.setUltimaSesion(System.currentTimeMillis());
        GestorArchivos.guardar(perfil, fPerfil(carpeta));
        Sesion.iniciar(perfil, prefs, stats, carpeta);
        return ResultadoLogin.OK;
    }

    /** Guarda en disco todo lo que hay en la sesion (perfil, preferencias y estadisticas). */
    public static synchronized boolean guardarSesion() {
        if (!Sesion.activa()) return false;
        File c = Sesion.getCarpeta();
        Estadisticas est = Sesion.getEstadisticas();
        Perfil per = Sesion.getPerfil();
        Preferencias pre = Sesion.getPreferencias();
        if (c == null || est == null || per == null || pre == null) return false;   // sesion cerrada mientras tanto
        // Los setters de Perfil/Preferencias usan synchronized sobre el propio objeto: se serializa con el mismo candado.
        boolean ok;
        synchronized (per) { ok = GestorArchivos.guardar(per, fPerfil(c)); }
        synchronized (pre) { ok &= GestorArchivos.guardar(pre, fPrefs(c)); }
        synchronized (est) {                       // otro hilo podria estar registrando una partida
            ok &= GestorArchivos.guardar(est, fStats(c));
        }
        return ok;
    }

    /** Mismo candado que guardarSesion(): el guardado en segundo plano nunca ve una sesion cerrada a medias. */
    public static synchronized void cerrarSesion() {
        guardarSesion();
        Sesion.cerrar();
    }

    // ------------------------------------------------------------ cambios en la cuenta
    public static boolean cambiarAvatar(String avatar) {
        if (!Sesion.activa() || avatar == null) return false;
        Sesion.getPerfil().setAvatar(avatar);
        return guardarSesion();
    }

    public static ResultadoClave cambiarClave(String actual, String nueva, String confirmacion) {
        if (!Sesion.activa() || actual == null || actual.isEmpty() || nueva == null || nueva.isEmpty()) return ResultadoClave.CAMPOS_VACIOS;
        Perfil p = Sesion.getPerfil();
        if (!Seguridad.verificar(actual, p.getSal(), p.getHashClave())) return ResultadoClave.ACTUAL_INCORRECTA;
        if (!Seguridad.claveValida(nueva)) return ResultadoClave.CLAVE_DEBIL;
        if (!nueva.equals(confirmacion)) return ResultadoClave.CLAVES_DISTINTAS;
        String sal = Seguridad.nuevaSal();
        p.setClave(sal, Seguridad.hash(nueva, sal));
        return guardarSesion() ? ResultadoClave.OK : ResultadoClave.ERROR_ARCHIVO;
    }

    /** Cambia el nombre de usuario (unico): renombra tambien la carpeta del usuario. */
    public static ResultadoRegistro cambiarNombreUsuario(String nuevo) {
        if (!Sesion.activa() || nuevo == null || nuevo.isEmpty()) return ResultadoRegistro.CAMPOS_VACIOS;
        if (!usuarioValido(nuevo)) return ResultadoRegistro.USUARIO_INVALIDO;
        Perfil p = Sesion.getPerfil();
        boolean soloMayusculas = nuevo.equalsIgnoreCase(p.getUsuario());
        if (!soloMayusculas && existeUsuario(nuevo)) return ResultadoRegistro.USUARIO_EXISTE;
        if (nuevo.equals(p.getUsuario())) return ResultadoRegistro.OK;

        File vieja = Sesion.getCarpeta();
        File nueva = new File(dirUsuarios(), nuevo);
        if (soloMayusculas) {                                  // en Windows hace falta un paso intermedio
            File tmp = new File(dirUsuarios(), nuevo + ".tmp_rename");
            if (!vieja.renameTo(tmp) || !tmp.renameTo(nueva)) return ResultadoRegistro.ERROR_ARCHIVO;
        } else if (!vieja.renameTo(nueva)) {
            return ResultadoRegistro.ERROR_ARCHIVO;
        }
        p.setUsuario(nuevo);
        Sesion.setCarpeta(nueva);
        return guardarSesion() ? ResultadoRegistro.OK : ResultadoRegistro.ERROR_ARCHIVO;
    }

    /** Elimina la cuenta completa (carpeta del usuario) y cierra la sesion. */
    public static synchronized boolean eliminarCuenta() {
        if (!Sesion.activa()) return false;
        File c = Sesion.getCarpeta();
        Sesion.cerrar();
        GestorArchivos.borrarRecursivo(c);
        return !c.exists();
    }

    // ------------------------------------------------------------ ranking (recursivo)
    /** Los mejores 'max' jugadores por puntaje, recorriendo todas las carpetas de usuario. */
    public static List<EntradaRanking> ranking(int max) {
        List<EntradaRanking> todos = new ArrayList<>();
        recolectar(dirUsuarios(), todos);
        Collections.sort(todos, new Comparator<EntradaRanking>() {
            @Override
            public int compare(EntradaRanking a, EntradaRanking b) {
                if (b.puntaje != a.puntaje) return Integer.compare(b.puntaje, a.puntaje);
                return a.usuario.compareToIgnoreCase(b.usuario);
            }
        });
        return todos.size() > max ? new ArrayList<>(todos.subList(0, max)) : todos;
    }

    /** RECURSIVA (archivos): baja por las carpetas y, al hallar estadisticas.dat, agrega una entrada. */
    private static void recolectar(File f, List<EntradaRanking> out) {
        if (f == null || !f.exists()) return;                 // condicion de parada
        if (f.isDirectory()) {
            File[] hijos = f.listFiles();
            if (hijos == null) return;
            for (File h : hijos) recolectar(h, out);           // llamada recursiva
        } else if (f.getName().equals("estadisticas.dat")) {
            Estadisticas e = GestorArchivos.cargar(f, Estadisticas.class);
            if (e != null) out.add(new EntradaRanking(f.getParentFile().getName(), e.getPuntajeGeneral(), e.getNivelesCompletados()));
        }
    }
}
