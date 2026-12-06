
package flowfree.juego;

import flowfree.audio.Efecto;

public interface OyenteNivel {

    void alGanar(ResumenNivel resumen);

    void alPerder(String claveMotivo);

    void alEfecto(Efecto efecto);

    static boolean motivoValido(String claveMotivo) {

        return claveMotivo != null
                && !claveMotivo.trim().isEmpty();
    }

    default void notificarEfecto(Efecto efecto) {

        if (efecto == null) {
            throw new IllegalArgumentException(
                    "El efecto no puede ser nulo");
        }

        alEfecto(efecto);
    }

    default void notificarVictoria(ResumenNivel resumen) {

        if (resumen == null) {
            throw new IllegalArgumentException(
                    "El resumen no puede ser nulo");
        }

        notificarEfecto(Efecto.VICTORIA);

        alGanar(resumen);
    }

    default void notificarDerrota(String claveMotivo) {

        if (!motivoValido(claveMotivo)) {
            throw new IllegalArgumentException(
                    "El motivo de derrota no es valido");
        }

        notificarEfecto(Efecto.DERROTA);

        alPerder(claveMotivo);
    }

    default void notificarParejaConectada() {

        notificarEfecto(Efecto.ACIERTO);
    }

    default void notificarFallo() {

        notificarEfecto(Efecto.FALLO);
    }
}
