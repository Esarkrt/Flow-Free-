package flowfree.juego;

/**
 * Lo minimo que necesita el juego para dibujar. En la pantalla lo implementa
 * ShapeRenderer (libGDX). Los colores son 0xRRGGBBAA.
 */
public interface Dibujante {

    void circulo(float x, float y, float radio, int rgba);

    void linea(float x1, float y1, float x2, float y2, float ancho, int rgba);

    void rect(float x, float y, float ancho, float alto, int rgba);
}
