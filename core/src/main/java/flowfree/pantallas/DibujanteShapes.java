package flowfree.pantallas;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import flowfree.juego.Dibujante;

/** Dibuja lo que pide el juego usando ShapeRenderer (libGDX). */
class DibujanteShapes implements Dibujante {
    private final ShapeRenderer sr;
    private final Color tmp = new Color();

    DibujanteShapes(ShapeRenderer sr) { this.sr = sr; }

    @Override
    public void circulo(float x, float y, float radio, int rgba) {
        Color.rgba8888ToColor(tmp, rgba);
        sr.setColor(tmp);
        sr.circle(x, y, radio, Math.max(10, Math.min(32, (int) (radio * 1.2f))));
    }

    @Override
    public void linea(float x1, float y1, float x2, float y2, float ancho, int rgba) {
        Color.rgba8888ToColor(tmp, rgba);
        sr.setColor(tmp);
        sr.rectLine(x1, y1, x2, y2, ancho);
    }

    @Override
    public void rect(float x, float y, float ancho, float alto, int rgba) {
        Color.rgba8888ToColor(tmp, rgba);
        sr.setColor(tmp);
        sr.rect(x, y, ancho, alto);
    }
}
