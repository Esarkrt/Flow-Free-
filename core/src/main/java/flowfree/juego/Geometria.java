package flowfree.juego;

public final class Geometria {

    public final int n;
    public final float x0, y0, cs;

    public Geometria(int n, float x0, float y0, float lado) {
        this.n = n;
        this.x0 = x0;
        this.y0 = y0;
        this.cs = lado / n;
    }

    public float lado() {
        return n * cs;
    }

    public float cx(int columna) {
        return x0 + (columna + 0.5f) * cs;
    }

    public float cy(int fila) {
        return y0 + (n - 1 - fila + 0.5f) * cs;
    }

    public int[] celdaDe(float x, float y) {
        int c = (int) Math.floor((x - x0) / cs);
        int r = n - 1 - (int) Math.floor((y - y0) / cs);
        return (c < 0 || c >= n || r < 0 || r >= n) ? null : new int[]{r, c};
    }

    public int[] celdaAjustada(float x, float y) {
        int c = (int) Math.floor((x - x0) / cs);
        int r = n - 1 - (int) Math.floor((y - y0) / cs);
        return new int[]{Math.max(0, Math.min(n - 1, r)), Math.max(0, Math.min(n - 1, c))};
    }
}
