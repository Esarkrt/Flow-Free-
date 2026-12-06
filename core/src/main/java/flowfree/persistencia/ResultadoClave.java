package flowfree.persistencia;

public enum ResultadoClave {

    OK(true, false, false),
    CAMPOS_VACIOS(false, true, false),
    ACTUAL_INCORRECTA(false, true, false),
    CLAVE_DEBIL(false, true, false),
    CLAVES_DISTINTAS(false, true, false),
    ERROR_ARCHIVO(false, false, true);

    private final boolean exitoso;
    private final boolean errorUsuario;
    private final boolean errorPersistencia;

    private ResultadoClave(boolean exitoso,
            boolean errorUsuario,
            boolean errorPersistencia) {

        this.exitoso = exitoso;
        this.errorUsuario = errorUsuario;
        this.errorPersistencia = errorPersistencia;
    }

    public boolean esExitoso() {
        return exitoso;
    }

    public boolean esError() {
        return !exitoso;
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

    public String getClaveMensaje() {

        if (esExitoso()) {
            return "config.clave.ok";
        }

        return "config.clave.error." + name();
    }
}
