package flowfree.modelo;

import java.io.Serializable;

/** Datos de la cuenta. La contrasena NUNCA se guarda: solo su hash con sal. */
public class Perfil implements Serializable {
    private static final long serialVersionUID = 1L;

    private String usuario;
    private String nombreCompleto;
    private String sal;
    private String hashClave;
    private long fechaRegistro;
    private long ultimaSesion;
    private String avatar;

    public Perfil(String usuario, String nombreCompleto, String sal, String hashClave, String avatar) {
        this.usuario = usuario;
        this.nombreCompleto = nombreCompleto;
        this.sal = sal;
        this.hashClave = hashClave;
        this.avatar = avatar;
        this.fechaRegistro = System.currentTimeMillis();
        this.ultimaSesion = this.fechaRegistro;
    }

    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }
    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String n) { this.nombreCompleto = n; }
    public String getSal() { return sal; }
    public String getHashClave() { return hashClave; }
    public void setClave(String sal, String hash) { this.sal = sal; this.hashClave = hash; }
    public long getFechaRegistro() { return fechaRegistro; }
    public long getUltimaSesion() { return ultimaSesion; }
    public void setUltimaSesion(long t) { this.ultimaSesion = t; }
    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }
}
