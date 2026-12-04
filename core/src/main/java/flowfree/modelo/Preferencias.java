package flowfree.modelo;

import java.io.Serializable;

/**
 * Preferencias del usuario: audio, idioma, controles y pistas elegidas.
 */
public class Preferencias implements Serializable {

    private static final long serialVersionUID = 1L;

    private float volumenMusica = 0.35f;
    private float volumenEfectos = 0.7f;
    private boolean silencio = false;
    private boolean musicaActiva = true;
    private String pistaMenu = "pista_7";
    private String pistaMapa = "pista_7";
    private String idioma = "es";
    private String controles = "tactil";                 // "tactil" (raton/dedo) o "teclado"

    public synchronized float getVolumenMusica() {
        return volumenMusica;
    }

    public synchronized void setVolumenMusica(float v) {
        volumenMusica = Math.max(0f, Math.min(1f, v));
    }

    public synchronized float getVolumenEfectos() {
        return volumenEfectos;
    }

    public synchronized void setVolumenEfectos(float v) {
        volumenEfectos = Math.max(0f, Math.min(1f, v));
    }

    public synchronized boolean isSilencio() {
        return silencio;
    }

    public synchronized void setSilencio(boolean s) {
        silencio = s;
    }

    public synchronized boolean isMusicaActiva() {
        return musicaActiva;
    }

    public synchronized void setMusicaActiva(boolean m) {
        musicaActiva = m;
    }

    public synchronized String getPistaMenu() {
        if (pistaMenu == null || !flowfree.audio.Pistas.esValida(pistaMenu)) return "pista_7";
        return pistaMenu;
    }

    public synchronized void setPistaMenu(String p) {
        if (p != null && flowfree.audio.Pistas.esValida(p)) {
            pistaMenu = p;
        }
    }

    public synchronized String getPistaMapa() {
        if (pistaMapa == null || !flowfree.audio.Pistas.esValida(pistaMapa)) return "pista_7";
        return pistaMapa;
    }

    public synchronized void setPistaMapa(String p) {
        if (p != null && flowfree.audio.Pistas.esValida(p)) {
            pistaMapa = p;
        }
    }

    public synchronized String getIdioma() {
        return idioma == null ? "es" : idioma;
    }

    public synchronized void setIdioma(String i) {
        idioma = "en".equals(i) ? "en" : "es";
    }

    public synchronized String getControles() {
        return "teclado".equals(controles) ? "teclado" : "tactil";
    }

    public synchronized void setControles(String c) {
        controles = "teclado".equals(c) ? "teclado" : "tactil";
    }
}
