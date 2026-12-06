
package flowfree.persistencia;

public enum ResultadoLogin {

    OK(true, false, false),
    CAMPOS_VACIOS(false, true, false),
    USUARIO_INEXISTENTE(false, true, false),
    CLAVE_INCORRECTA(false, true, false),
    ARCHIVO_DANADO(false, false, true);

    private final boolean accesoPermitido;
    private final boolean errorUsuario;
    private final boolean errorPersistencia;

    private ResultadoLogin(boolean accesoPermitido,
                           boolean errorUsuario,
                           boolean errorPersistencia) {

        this.accesoPermitido = accesoPermitido;
        this.errorUsuario = errorUsuario;
        this.errorPersistencia = errorPersistencia;
    }

    public boolean esExitoso() {
        return accesoPermitido;
    }

    public boolean esError() {
        return !accesoPermitido;
    }

    public boolean esErrorUsuario() {
        return errorUsuario;
    }

    public boolean esErrorPersistencia() {
        return errorPersistencia;
    }

    public boolean puedeReintentar() {
        return esError() && esErrorUsuario();
    }

    public boolean requiereCorregirClave() {
        return this == CLAVE_INCORRECTA;
    }

    public String getClaveMensaje() {

        if (esExitoso()) {
            return "";
        }

        return "login.error." + name();
    }
}
