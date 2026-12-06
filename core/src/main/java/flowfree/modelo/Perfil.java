package flowfree.modelo;

import java.io.Serializable;

/**
 * Datos de la cuenta. La contrasena NUNCA se guarda: solo su hash con sal.
 */
public class Perfil implements Serializable {

    private static final long serialVersionUID = 1L;

    private String usuario;
    private String nombreCompleto;
    private String sal;
    private String hashClave;
    private long fechaRegistro;
    private long ultimaSesion;
    private String avatar;
    private String idioma = "es";                 // idioma elegido (se guarda en el perfil, requisito 4.5.d)

    public Perfil(String usuario, String nombreCompleto, String sal, String hashClave, String avatar) {
        this.usuario = usuario;
        this.nombreCompleto = nombreCompleto;
        this.sal = sal;
        this.hashClave = hashClave;
        this.avatar = avatar;
        this.fechaRegistro = System.currentTimeMillis();
        this.ultimaSesion = this.fechaRegistro;
    }

    public synchronized String getUsuario() {
        return usuario;
    }

    public synchronized void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    // Nombre visible del jugador (el usuario de la cuenta no se puede cambiar).
    public synchronized String getNombreCompleto() {
        return nombreCompleto == null || nombreCompleto.trim().isEmpty() ? usuario : nombreCompleto;
    }

    public synchronized void setNombreCompleto(String nombre) {
        if (nombre != null && !nombre.trim().isEmpty()) {
            nombreCompleto = nombre.trim();
        }
    }

    public synchronized String getSal() {
        return sal;
    }

    public synchronized String getHashClave() {
        return hashClave;
    }

    public synchronized void setClave(String sal, String hash) {
        this.sal = sal;
        this.hashClave = hash;
    }

    public synchronized long getFechaRegistro() {
        return fechaRegistro;
    }

    public synchronized long getUltimaSesion() {
        return ultimaSesion;
    }

    public synchronized void setUltimaSesion(long t) {
        this.ultimaSesion = t;
    }

    public synchronized String getAvatar() {
        return avatar;
    }

    public synchronized void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public synchronized String getIdioma() {
        return idioma == null ? "es" : idioma;
    }

    public synchronized void setIdioma(String i) {
        idioma = "en".equals(i) ? "en" : "es";
    }
}
