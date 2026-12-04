package flowfree.pantallas;

import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import flowfree.Main;
import flowfree.modelo.EntradaRanking;
import flowfree.modelo.Estadisticas;
import flowfree.modelo.RegistroPartida;
import flowfree.modelo.Sesion;
import flowfree.persistencia.GestorUsuarios;
import flowfree.util.Formato;
import java.util.List;
import static flowfree.util.Idiomas.t;

/** Estadisticas del jugador (con historial reciente) y ranking de los 10 mejores. */
public class PantallaEstadisticas extends PantallaBase {
    private boolean verRanking = false;

    public PantallaEstadisticas(Main juego) {
        super(juego);
    }

    private Label linea(String texto) {
        Label l = new Label(texto, skin);
        l.setWrap(true);
        return l;
    }

    @Override
    protected void construirUI() {
        Table raiz = new Table();
        raiz.setFillParent(true);
        raiz.top().pad(20);
        raiz.add(crearTitulo(t("stats.titulo"))).colspan(2).padBottom(2).row();
        raiz.add(crearPuntos(12f)).colspan(2).padBottom(12).row();

        raiz.add(crearBoton(t("stats.tab.mias"), () -> { verRanking = false; reconstruir(); })).width(185).height(48).pad(3);
        raiz.add(crearBoton(t("stats.tab.ranking"), () -> { verRanking = true; reconstruir(); })).width(185).height(48).pad(3).row();

        Table contenido = new Table();
        contenido.top().left();
        if (!verRanking) {
            Estadisticas e = Sesion.getEstadisticas();
            contenido.add(linea(t("stats.puntaje", e.getPuntajeGeneral()))).width(370).left().row();
            contenido.add(linea(t("stats.niveles", e.getNivelesCompletados()))).width(370).left().row();
            contenido.add(linea(t("stats.partidas", e.getPartidasJugadas()))).width(370).left().row();
            contenido.add(linea(t("stats.promedio", Formato.tiempo(e.getTiempoPromedioNivel())))).width(370).left().row();
            contenido.add(linea(t("stats.total", Formato.tiempo(e.getTiempoTotalSeg())))).width(370).left().row();
            contenido.add(crearTitulo(t("stats.historial"))).left().padTop(16).padBottom(4).row();
            List<RegistroPartida> h = e.getHistorial();
            if (h.isEmpty()) {
                contenido.add(linea(t("stats.sin_historial"))).width(370).left().row();
            }
            for (int i = h.size() - 1, mostrados = 0; i >= 0 && mostrados < 8; i--, mostrados++) {
                RegistroPartida r = h.get(i);
                String fecha = Formato.fecha(r.fecha);
                contenido.add(linea(r.victoria
                        ? t("stats.historial.gano", r.nivel, r.puntaje, fecha)
                        : t("stats.historial.perdio", r.nivel, fecha))).width(370).left().row();
            }
        } else {
            List<EntradaRanking> top = GestorUsuarios.ranking(10);
            if (top.isEmpty()) contenido.add(linea(t("ranking.vacio"))).width(370).left().row();
            String yo = Sesion.getPerfil().getUsuario();
            for (int i = 0; i < top.size(); i++) {
                EntradaRanking r = top.get(i);
                Label l = linea(t("ranking.fila", i + 1, r.usuario, r.puntaje));
                if (r.usuario.equalsIgnoreCase(yo)) l.setColor(0.55f, 0.95f, 0.55f, 1f);   // tu fila resaltada
                contenido.add(l).width(370).left().padBottom(2).row();
            }
        }
        Table tarSombra = new Table();
        tarSombra.setBackground(juego.sombra());
        tarSombra.pad(3f);
        Table tarjeta = crearTarjeta(new com.badlogic.gdx.graphics.Color(0.13f, 0.15f, 0.38f, 0.97f), 18f);
        tarjeta.add(contenido).pad(6).expandY().top();
        tarSombra.add(tarjeta).width(420f);
        raiz.add(tarSombra).colspan(2).padTop(14).expandY().top().row();
        raiz.add(crearBoton(t("nivel.regresar"), () -> juego.nav.regresar())).colspan(2).width(320).height(52).padTop(10);
        stage.addActor(raiz);
    }

    @Override
    protected String pistaMusica() { return pistaMenu(); }
}
