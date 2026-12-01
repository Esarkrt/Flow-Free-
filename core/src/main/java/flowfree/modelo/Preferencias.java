package flowfree.modelo;

import java.io.Serializable;

/** Preferencias del usuario: audio, idioma y pistas elegidas. */
public class Preferencias implements Serializable {
    private static final long serialVersionUID = 1L;

    private float volumenMusica = 0.7f;
    private float volumenEfectos = 0.8f;
    private boolean silencio = false;
    private boolean musicaActiva = true;
    private String pistaMenu = "pista_1";
    private String pistaMapa = "pista_2";
    private String idioma = "es";

    public float getVolumenMusica() { return volumenMusica; }
    public void setVolumenMusica(float v) { volumenMusica = Math.max(0f, Math.min(1f, v)); }
    public float getVolumenEfectos() { return volumenEfectos; }
    public void setVolumenEfectos(float v) { volumenEfectos = Math.max(0f, Math.min(1f, v)); }
    public boolean isSilencio() { return silencio; }
    public void setSilencio(boolean s) { silencio = s; }
    public boolean isMusicaActiva() { return musicaActiva; }
    public void setMusicaActiva(boolean m) { musicaActiva = m; }
    public String getPistaMenu() { return pistaMenu; }
    public void setPistaMenu(String p) { pistaMenu = p; }
    public String getPistaMapa() { return pistaMapa; }
    public void setPistaMapa(String p) { pistaMapa = p; }
    public String getIdioma() { return idioma; }
    public void setIdioma(String i) { idioma = "en".equals(i) ? "en" : "es"; }
}
