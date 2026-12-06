
package flowfree.persistencia;

public enum ResultadoRegistro {

    OK(true, false, false),
    CAMPOS_VACIOS(false, true, false),
    NOMBRE_INVALIDO(false, true, false),
    USUARIO_INVALIDO(false, true, false),
    USUARIO_EXISTE(false, true, false),
    CLAVE_DEBIL(false, true, false),
    CLAVES_DISTINTAS(false, true, false),
    ERROR_ARCHIVO(false, false, true);

    private final boolean cuentaCreada;
    private final boolean errorUsuario;
    private final boolean errorPersistencia;

    private ResultadoRegistro(boolean cuentaCreada,
                              boolean errorUsuario,
                              boolean errorPersistencia) {

        this.cuentaCreada = cuentaCreada;
        this.errorUsuario = errorUsuario;
        this.errorPersistencia = errorPersistencia;
    }

    public boolean esExitoso() {
        return cuentaCreada;
    }

    public boolean esError() {
        return !cuentaCreada;
    }

    public boolean esErrorUsuario() {
        return errorUsuario;
    }

    public boolean esErrorPersistencia() {
        return errorPersistencia;
    }

    public boolean puedeCorregirse() {
        return esError() && esErrorUsuario();
    }

    public boolean esErrorClave() {

        return this == CLAVE_DEBIL
                || this == CLAVES_DISTINTAS;
    }

    public boolean esErrorNombreUsuario() {

        return this == USUARIO_INVALIDO
                || this == USUARIO_EXISTE;
    }

    public String getClaveMensaje() {

        if (esExitoso()) {
            return "";
        }

        return "registro.error." + name();
    }
}
