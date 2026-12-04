package flowfree.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import flowfree.hilos.HiloAudio;
import flowfree.modelo.Preferencias;
import flowfree.modelo.Sesion;
import java.util.EnumMap;
import java.util.Map;

/**
 * Audio del juego. Las ordenes (efectos y musica) se ENCOLAN y las ejecuta el
 * HILO DE AUDIO, que ademas avanza los fundidos entre pistas. Todas las
 * llamadas a libGDX se hacen en el hilo grafico (postRunnable), asi no hay
 * problemas de concurrencia con OpenAL. Respeta siempre las preferencias del
 * usuario (volumen, silencio).
 */
public class GestorAudio implements ProcesadorAudio {

    private static final long FUNDIDO_MS = 800;

    private final ColaAudio cola = new ColaAudio();
    private final Map<Efecto, Sound> sonidos = new EnumMap<>(Efecto.class);
    private HiloAudio hilo;
    private volatile boolean cerrado = false;   // evita ejecutar postRunnable pendientes tras dispose()
    private Preferencias prefsFallback;

    // los usa solo el hilo de audio
    private String pistaDeseada;
    private float fase = 1f;
    private boolean fundiendo = false;
    private long acumulado = 0;

    // los usa solo el hilo grafico (dentro de postRunnable)
    private Music actual, saliente;

    public void setPrefsFallback(Preferencias p) {
        this.prefsFallback = p;
    }

    /**
     * Carga los efectos y arranca el hilo de audio. Se llama una vez desde
     * Main.create().
     */
    public void iniciar() {
        cerrado = false;
        for (Efecto e : Efecto.values()) {
            try {
                sonidos.put(e, Gdx.audio.newSound(Gdx.files.internal("audio/efectos/" + e.name().toLowerCase() + ".wav")));
            } catch (RuntimeException ex) {
                System.err.println("[Audio] No se pudo cargar el efecto " + e + ": " + ex);
            }
        }
        hilo = new HiloAudio(cola, this);
        hilo.start();
    }

    public void efecto(Efecto e) {
        cola.encolar(ComandoAudio.efecto(e));
    }

    public void musica(String pista) {
        cola.encolar(ComandoAudio.musica(pista));
    }

    public void detenerMusica() {
        cola.encolar(ComandoAudio.detenerMusica());
    }

    /**
     * Detiene el hilo y libera los recursos. Se llama al cerrar el juego (hilo
     * grafico).
     */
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

    
    private float volumenMusica() {
        Preferencias p = Sesion.getPreferencias();
        if (p == null) p = prefsFallback;
        if (p == null) {
            return 0.7f;
        }
        float v = (p.isSilencio() || !p.isMusicaActiva()) ? 0f : p.getVolumenMusica();
        if (pistaDeseada != null && pistaDeseada.startsWith("nivel_")) {
            v *= 0.55f; // musica de fondo mas suave en niveles
        }
        return v;
    }

    private float volumenEfectos() {
        Preferencias p = Sesion.getPreferencias();
        if (p == null) p = prefsFallback;
        if (p == null) {
            return 0.8f;
        }
        return p.isSilencio() ? 0f : p.getVolumenEfectos();
    }

    // ---------------------------------------------------------------- hilo de audio
    @Override
    public void ejecutar(ComandoAudio c) {
        switch (c.tipo) {
            case EFECTO: {
                final Sound s = sonidos.get(c.efecto);
                if (s == null) {
                    break;
                }
                Gdx.app.postRunnable(new Runnable() {
                    @Override
                    public void run() {
                        if (cerrado) {
                            return;
                        }
                        float v = volumenEfectos();
                        if (v > 0f) {
                            s.play(v);
                        }
                    }
                });
                break;
            }
            case MUSICA: {
                if (c.pista.equals(pistaDeseada) && actual != null) {
                    break; // ya suena esta pista, no reiniciar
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

    /**
     * Avanza el fundido (sale la pista anterior mientras entra la nueva, sin
     * cortes bruscos) y mantiene el volumen al dia.
     */
    @Override
    public void tick(long dtMs) {
        if (fundiendo) {
            fase = Math.min(1f, fase + dtMs / (float) FUNDIDO_MS);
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
            if (acumulado >= 200) {                                     // por si el usuario cambia el volumen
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

    // ---------------------------------------------------------------- hilo grafico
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
                com.badlogic.gdx.files.FileHandle fh = Gdx.files.internal("audio/musica/" + pista + ".mp3");
                if (!fh.exists()) fh = Gdx.files.internal("audio/musica/" + pista + ".wav");
                Music m = Gdx.audio.newMusic(fh);
                if ("pista_7".equals(pista)) {
                    m.setLooping(false);
                    m.setOnCompletionListener(new Music.OnCompletionListener() {
                        @Override
                        public void onCompletion(Music music) {
                            if (!cerrado && "pista_7".equals(pistaDeseada)) {
                                cola.encolar(ComandoAudio.musica("pista_7"));
                            }
                        }
                    });
                } else {
                    m.setLooping(true);
                }
                m.setVolume(0f);
                m.play();
                actual = m;
            } catch (RuntimeException e) {
                System.err.println("[Audio] No se pudo reproducir " + pista + ": " + e);
            }
        }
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
