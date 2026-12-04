package flowfree.juego;

import flowfree.audio.Efecto;
import flowfree.eventos.ColaEventos;
import flowfree.eventos.ColaMensajes;
import flowfree.eventos.EventoJuego;
import flowfree.eventos.ManejadorEventos;
import flowfree.hilos.HiloGuardado;
import flowfree.hilos.HiloLogica;
import flowfree.hilos.HiloTemporizador;
import flowfree.hilos.OyenteTiempo;
import flowfree.modelo.Partida;
import flowfree.niveles.NivelBase;
import flowfree.persistencia.GestorPartidas;
import flowfree.persistencia.GestorUsuarios;

/**
 * Coordina un nivel con TRES hilos: logica y eventos, temporizador y guardado
 * automatico.
 *
 * El hilo grafico (pantalla) solo ENCOLA eventos (trazoInicio, trazoMover...) y
 * lee el estado para dibujar. El hilo de logica los procesa en orden. Todo lo
 * compartido (tablero, partida, estadisticas) esta sincronizado.
 */
public class ControladorNivel implements ManejadorEventos, OyenteTiempo {

    public static final long AUTOGUARDADO_MS = 30_000;

    private final Partida partida;
    private final NivelBase nivel;
    private final FlowFreeJuego juego;
    private final Tablero tablero;
    private final ColaMensajes mensajes;
    private final OyenteNivel oyente;

    private final ColaEventos cola = new ColaEventos();
    private final HiloLogica hiloLogica;
    private final HiloTemporizador hiloTiempo;
    private final HiloGuardado hiloGuardado;

    private volatile boolean terminado, pausado, iniciado, detenido, avisoTiempo, avisoVidas;
    private volatile int vidasBase;                                   // vidas con las que empezo este intento
    private int ultimaF = -1, ultimaC = -1, fallosAvisados = 0;      // solo los toca el hilo de logica

    public ControladorNivel(Partida partida, NivelBase nivel, ColaMensajes mensajes, OyenteNivel oyente, long autoguardadoMs) {
        this.partida = partida;
        this.nivel = nivel;
        this.mensajes = mensajes;
        this.oyente = oyente;
        this.juego = new FlowFreeJuego(nivel);
        this.tablero = juego.getTablero();
        this.hiloLogica = new HiloLogica(cola, this);
        this.hiloTiempo = new HiloTemporizador(nivel.tieneTiempoLimite() ? nivel.getTiempoLimite() * 1000L : 0L, this);
        this.hiloGuardado = new HiloGuardado(autoguardadoMs, new Runnable() {
            @Override
            public void run() {
                guardarAhora();
            }
        });
        int guardadas = partida.getVidas();
        int maximas = Reglas.vidasDe(nivel);
        // Se recuperan las vidas del intento anterior; si la partida las agoto, se le da una nueva oportunidad.
        this.vidasBase = (guardadas > 0 && guardadas <= maximas) ? guardadas : maximas;
    }

    // ------------------------------------------------------------ ciclo de vida de los hilos
    public void iniciar() {
        if (iniciado) {
            return;
        }
        iniciado = true;
        mensajes.limpiar();                                       // sin mensajes viejos de otra pantalla
        juego.iniciar();
        if (partida.hayTablero(nivel.getNumero())) {              // continuar un intento guardado
            tablero.cargarTrazos(partida.getTrazosEnCurso(), partida.getFallosEnCurso(), partida.getMovimientosEnCurso());
            vidasBase = Math.max(1, partida.getVidasInicio());
        }
        fallosAvisados = tablero.getFallos();
        hiloLogica.start();
        hiloTiempo.start();
        hiloGuardado.start();
    }

    public void pausar() {
        if (terminado || pausado) {
            return;
        }
        pausado = true;
        cola.limpiar();                                   // descarta los trazos pendientes antes de detener la logica
        synchronized (tablero) {
            tablero.cancelarTrazoActual();
        }
        hiloTiempo.pausar();
        hiloGuardado.pausar();
        hiloLogica.pausar();
    }

    public void reanudar() {
        if (!pausado) {
            return;
        }
        pausado = false;
        hiloLogica.reanudar();
        hiloGuardado.reanudar();
        if (!terminado) {
            hiloTiempo.reanudar();
        }
    }

    /**
     * Detiene todos los hilos de forma ordenada y guarda lo pendiente. Se puede
     * llamar varias veces.
     */
    public void detener() {
        if (detenido) {
            return;
        }
        detenido = true;
        cola.limpiar();                                   // no queden eventos de un nivel que ya se cierra
        synchronized (tablero) {
            tablero.cancelarTrazoActual();
        }
        hiloGuardado.detener();
        hiloTiempo.detener();
        hiloLogica.detener();
        if (iniciado) {
            guardarAhora();
        }
    }

    private void guardarAhora() {
        try {
            if (terminado) {
                partida.limpiarTablero();                         // el nivel ya no esta en curso
            } else {
                synchronized (tablero) {
                    partida.guardarTablero(nivel.getNumero(), tablero.getTrazos(), tablero.getFallos(),
                            tablero.getMovimientos(), vidasBase);
                }
            }
            GestorPartidas.guardar(partida);
            GestorUsuarios.guardarSesion();
        } catch (RuntimeException e) {                              // un fallo al guardar no debe tumbar el juego
            System.err.println("[Controlador] No se pudo guardar: " + e);
        }
    }

    // ------------------------------------------------------------ entrada (desde el hilo grafico)
    public void trazoInicio(int f, int c) {
        cola.encolar(EventoJuego.trazoInicio(f, c));
    }

    public void trazoMover(int f, int c) {
        cola.encolar(EventoJuego.trazoMover(f, c));
    }

    public void trazoFin() {
        cola.encolar(EventoJuego.trazoFin());
    }

    public void deshacer() {
        cola.encolar(EventoJuego.deshacer());
    }

    public void reiniciar() {
        cola.encolar(EventoJuego.reiniciar());
    }

    // ------------------------------------------------------------ hilo de logica
    @Override
    public void procesar(EventoJuego e) {
        switch (e.tipo) {
            case TRAZO_INICIO:
                if (terminado) {
                    break;
                }
                ultimaF = ultimaC = -1;
                if (tablero.iniciarTrazo(e.fila, e.columna)) {
                    ultimaF = e.fila;
                    ultimaC = e.columna;
                }
                break;
            case TRAZO_MOVER:
                if (terminado || ultimaF < 0) {
                    break;
                }
                avanzarHasta(e.fila, e.columna);
                break;
            case TRAZO_FIN:
                if (ultimaF < 0) {
                    break;
                }
                tablero.terminarTrazo();
                ultimaF = ultimaC = -1;
                comprobarFin();
                break;
            case DESHACER:
                if (!terminado) {
                    tablero.deshacer();
                }
                break;
            case REINICIAR:
                reiniciarInterno();
                break;
            case TIEMPO_AGOTADO:
                if (!terminado) {
                    perder("nivel.derrota.tiempo");
                }
                break;
            default:
                break;
        }
    }

    /**
     * Si el dedo salta varias casillas de golpe, avanza de una en una para no
     * saltarse paredes.
     */
    private void avanzarHasta(int rt, int ct) {
        int guardia = 0;
        while ((ultimaF != rt || ultimaC != ct) && guardia++ < 64) {
            int df = rt - ultimaF, dc = ct - ultimaC;
            int nf = ultimaF, nc = ultimaC;
            if (Math.abs(df) >= Math.abs(dc)) {
                nf += Integer.signum(df);
            } else {
                nc += Integer.signum(dc);
            }
            int res = tablero.moverA(nf, nc);
            if (res == Tablero.OBSTACULO) {
                ultimaF = ultimaC = -1;
                avisarFallo();
                return;
            }
            if (res == Tablero.INVALIDO) {
                avisarFallo();
                return;
            }
            if (res == Tablero.IGNORADO) {
                return;
            }
            ultimaF = nf;
            ultimaC = nc;
            if (res == Tablero.COMPLETO) {
                oyente.alEfecto(Efecto.ACIERTO);
                mensajes.encolar("msg.pareja");
            }
        }
    }

    /**
     * Suena y avisa solo cuando de verdad sube el numero de fallos (un fallo
     * por casilla bloqueada distinta).
     */
    private void avisarFallo() {
        int f = tablero.getFallos();
        if (f > fallosAvisados) {
            fallosAvisados = f;
            oyente.alEfecto(Efecto.FALLO);
            mensajes.encolar("msg.fallo");
        }
        comprobarVidas();
    }

    private void comprobarVidas() {
        if (terminado) {
            return;
        }
        int restantes = vidasBase - tablero.getFallos();
        if (restantes <= 0) {
            perder("nivel.derrota.fallos");
        } else if (restantes <= 2 && !avisoVidas) {
            avisoVidas = true;
            mensajes.encolar("msg.pocas_vidas");
        }
    }

    private void comprobarFin() {
        if (terminado) {
            return;
        }
        if (tablero.victoria()) {
            ganar();
        } else {
            comprobarVidas();
        }
    }

    private void ganar() {
        terminado = true;
        hiloTiempo.pausar();                                        // el tiempo del intento ya no corre
        int seg = hiloTiempo.getSegundos(), mov = tablero.getMovimientos(), fal = tablero.getFallos();
        int punt = Reglas.puntaje(nivel, seg, mov, fal), est = Reglas.estrellas(nivel, seg, mov, fal);
        partida.limpiarTablero();
        GestorPartidas.ResultadoNivel r = GestorPartidas.alTerminarNivel(partida, nivel.getNumero(), punt, est, seg,
                vidasBase - fal);
        if (r.nuevoRecord) {
            mensajes.encolar("msg.record");
        }
        if (r.desbloqueoSiguiente) {
            mensajes.encolar("msg.desbloqueado");
        }
        oyente.alEfecto(Efecto.VICTORIA);
        oyente.alGanar(new ResumenNivel(seg, mov, Reglas.movimientosIdeales(nivel), fal, punt, est,
                r.nuevoRecord, r.juegoCompletado, r.desbloqueoSiguiente));
    }

    private void perder(String claveMotivo) {
        terminado = true;
        tablero.terminarTrazo();
        ultimaF = ultimaC = -1;
        hiloTiempo.pausar();
        partida.limpiarTablero();
        GestorPartidas.alPerderNivel(partida, nivel.getNumero(), hiloTiempo.getSegundos());
        oyente.alEfecto(Efecto.DERROTA);
        oyente.alPerder(claveMotivo);
    }

    private void reiniciarInterno() {
        tablero.reiniciar();
        partida.limpiarTablero();
        hiloTiempo.reiniciarCuenta();
        mensajes.limpiar();
        terminado = false;
        ultimaF = ultimaC = -1;
        fallosAvisados = 0;
        avisoTiempo = avisoVidas = false;
        if (!pausado) {
            hiloTiempo.reanudar();
        }
    }

    // ------------------------------------------------------------ hilo temporizador
    @Override
    public void alSegundo(int segundos) {
        partida.sumarTiempo(1);                                     // el tiempo jugado de la partida
        if (nivel.tieneTiempoLimite() && !avisoTiempo && nivel.getTiempoLimite() - segundos <= 10) {
            avisoTiempo = true;
            mensajes.encolar("msg.poco_tiempo");
        }
    }

    @Override
    public void alAgotarse() {
        cola.encolar(EventoJuego.tiempoAgotado());
    }

    // ------------------------------------------------------------ lectura para el HUD
    public FlowFreeJuego getJuego() {
        return juego;
    }

    public Tablero getTablero() {
        return tablero;
    }

    public NivelBase getNivel() {
        return nivel;
    }

    public ColaMensajes getMensajes() {
        return mensajes;
    }

    public boolean isTerminado() {
        return terminado;
    }

    public boolean isPausado() {
        return pausado;
    }

    public int getSegundos() {
        return hiloTiempo.getSegundos();
    }

    public int getVidasRestantes() {
        return Math.max(0, vidasBase - tablero.getFallos());
    }

    public int getSegundosMostrados() {
        return nivel.tieneTiempoLimite() ? Math.max(0, nivel.getTiempoLimite() - getSegundos()) : getSegundos();
    }
}
