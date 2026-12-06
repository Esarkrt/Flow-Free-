package flowfree.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.files.FileHandle;
import flowfree.hilos.HiloAudio;
import flowfree.modelo.Preferencias;
import flowfree.modelo.Sesion;
import java.util.EnumMap;
import java.util.Map;

public class GestorAudio implements ProcesadorAudio {

    private static final long FUNDIDO_MS = 800;

    private final ColaAudio cola = new ColaAudio();

    private final Map<Efecto, Sound> sonidos
            = new EnumMap<>(Efecto.class);

    private HiloAudio hilo;
    private volatile boolean cerrado = false;
    private Preferencias prefsFallback;

    private String pistaDeseada;
    private float fase = 1f;
    private boolean fundiendo = false;
    private long acumulado = 0;

    private Music actual, saliente;

    public void setPrefsFallback(Preferencias p) {
        this.prefsFallback = p;
    }

    public void iniciar() {

        cerrado = false;

        for (Efecto e : Efecto.values()) {

            try {

                sonidos.put(
                        e,
                        Gdx.audio.newSound(
                                Gdx.files.internal(e.getRuta())));

            } catch (RuntimeException ex) {

                System.err.println(
                        "[Audio] No se pudo cargar el efecto "
                        + e + ": " + ex);
            }
        }

        hilo = new HiloAudio(cola, this);
        hilo.start();
    }

    public void efecto(Efecto e) {

        if (e != null && !cerrado) {
            cola.encolar(ComandoAudio.efecto(e));
        }
    }

    public void musica(String pista) {
        cola.encolar(ComandoAudio.musica(pista));
    }

    public void detenerMusica() {
        cola.encolar(ComandoAudio.detenerMusica());
    }

    public void cerrar() {

        cerrado = true;

        if (hilo != null) {
            hilo.detener();
        }

        if (actual != null) {
            actual.dispose();
            actual = null;
        }

        if (saliente != null) {
            saliente.dispose();
            saliente = null;
        }

        for (Sound s : sonidos.values()) {
            s.dispose();
        }

        sonidos.clear();
    }

    private Preferencias preferenciasActuales() {

        Preferencias p = Sesion.getPreferencias();

        return p != null ? p : prefsFallback;
    }

    private float volumenMusica() {

        Preferencias p = preferenciasActuales();

        if (p == null) {
            return 0.7f;
        }

        if (p.isSilenciarTodo() || p.isSilenciarMusica()) {
            return 0f;
        }

        float v = p.getVolumenMusica();

        if (pistaDeseada != null
                && pistaDeseada.startsWith("nivel_")) {

            v *= 0.45f;
        }

        return v;
    }

    public void actualizarPreferencias() {

        Gdx.app.postRunnable(new Runnable() {

            @Override
            public void run() {

                if (cerrado) {
                    return;
                }

                Preferencias p = preferenciasActuales();

                if (p == null) {
                    return;
                }

                if (p.isSilenciarTodo()
                        || p.isSilenciarEfectos()) {

                    for (Sound s : sonidos.values()) {
                        s.stop();
                    }
                }

                aplicarVolumen(1f);
            }
        });
    }

    private float volumenEfectos() {

        Preferencias p = preferenciasActuales();

        if (p == null) {
            return 0.8f;
        }

        if (p.isSilenciarTodo()
                || p.isSilenciarEfectos()) {

            return 0f;
        }

        return p.getVolumenEfectos();
    }

    private void reproducirEfecto(final Efecto efecto) {

        if (efecto == null) {
            return;
        }

        final Sound sonido = sonidos.get(efecto);

        if (sonido == null) {
            return;
        }

        Gdx.app.postRunnable(new Runnable() {

            @Override
            public void run() {

                if (cerrado) {
                    return;
                }

                float volumenGeneral = volumenEfectos();

                if (!efecto.puedeReproducirse(volumenGeneral)) {
                    return;
                }

                float volumen
                        = efecto.calcularVolumen(volumenGeneral);

                if (efecto.esFinNivel()) {
                    detenerEfectosActivos();
                }

                sonido.play(volumen);
            }
        });
    }

    private void detenerEfectosActivos() {

        for (Sound sonido : sonidos.values()) {
            sonido.stop();
        }
    }

    @Override
    public void ejecutar(ComandoAudio c) {

        switch (c.tipo) {

            case EFECTO: {

                reproducirEfecto(c.efecto);

                break;
            }

            case MUSICA: {

                if (c.pista.equals(pistaDeseada)
                        && actual != null) {

                    break;
                }

                pistaDeseada = c.pista;
                fase = 0f;
                fundiendo = true;

                final String pista = c.pista;

                Gdx.app.postRunnable(new Runnable() {

                    @Override
                    public void run() {

                        if (!cerrado) {
                            cambiarPista(pista);
                        }
                    }
                });

                break;
            }

            case DETENER_MUSICA: {

                pistaDeseada = null;
                fase = 0f;
                fundiendo = true;

                Gdx.app.postRunnable(new Runnable() {

                    @Override
                    public void run() {

                        if (!cerrado) {
                            cambiarPista(null);
                        }
                    }
                });

                break;
            }

            default:
                break;
        }
    }

    @Override
    public void tick(long dtMs) {

        if (fundiendo) {

            fase = Math.min(
                    1f,
                    fase + dtMs / (float) FUNDIDO_MS);

            final float f = fase;

            Gdx.app.postRunnable(new Runnable() {

                @Override
                public void run() {

                    if (!cerrado) {
                        aplicarVolumen(f);
                    }
                }
            });

            if (fase >= 1f) {
                fundiendo = false;
            }

        } else {

            acumulado += dtMs;

            if (acumulado >= 200) {

                acumulado = 0;

                Gdx.app.postRunnable(new Runnable() {

                    @Override
                    public void run() {

                        if (!cerrado) {
                            aplicarVolumen(1f);
                        }
                    }
                });
            }
        }
    }

    private void cambiarPista(String pista) {

        if (saliente != null) {

            saliente.stop();
            saliente.dispose();
            saliente = null;
        }

        saliente = actual;
        actual = null;

        if (pista != null) {

            try {

                FileHandle fh = resolverArchivoMusica(pista);

                if (!fh.exists()) {

                    System.err.println(
                            "[Audio] No se encontro archivo "
                            + "para la pista: " + pista);

                    return;
                }

                Music m = Gdx.audio.newMusic(fh);

                m.setLooping(true);
                m.setVolume(0f);
                m.play();

                actual = m;

            } catch (RuntimeException e) {

                System.err.println(
                        "[Audio] No se pudo reproducir "
                        + pista + ": " + e);
            }
        }
    }

    private FileHandle resolverArchivoMusica(String pista) {

        String base = "audio/musica/";

        String[] candidatos = {
            base + pista + ".mp3",
            base + pista + ".wav",
            base + pista.replaceAll(
            "([A-Z])", " $1").trim() + ".mp3",
            base + pista.replaceAll(
            "([A-Z])", " $1").trim() + ".wav"
        };

        for (String ruta : candidatos) {

            FileHandle fh = Gdx.files.internal(ruta);

            if (fh.exists()) {
                return fh;
            }
        }

        if (pista.startsWith("nivel_")) {

            String sufijo
                    = pista.substring("nivel_".length()).trim();

            String[] niveles = {
                base + "Nivel " + sufijo + ".mp3",
                base + "Nivel " + sufijo + ".wav"
            };

            for (String ruta : niveles) {

                FileHandle fh = Gdx.files.internal(ruta);

                if (fh.exists()) {
                    return fh;
                }
            }
        }

        return Gdx.files.internal(base + pista + ".mp3");
    }

    private void aplicarVolumen(float f) {

        float v = volumenMusica();

        if (actual != null) {
            actual.setVolume(v * f);
        }

        if (saliente != null) {

            saliente.setVolume(v * (1f - f));

            if (f >= 1f) {

                saliente.stop();
                saliente.dispose();
                saliente = null;
            }
        }
    }
}
