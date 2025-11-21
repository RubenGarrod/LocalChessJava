package model;

import model.piezas.Torre;
import model.piezas.Pieza;
import model.piezas.Rey;
import model.piezas.ColorPieza;
import java.io.Serializable;
import model.usuarios.Usuario;

/**
 * Clase que guarda la información de una partida de ajedrez y maneja toda la
 * lógica del juego. Se encarga de gestionar los turnos, comprobar los
 * movimientos, detectar jaques, mates, tablas... En general, mantener el flujo
 * del juego ordenado y correcto.
 *
 * @author Rubén García Rodríguez
 * @version 1.0
 * @see model.Tablero
 * @see model.usuarios.Usuario
 */
public class Partida implements Serializable {

    private static final long serialVersionUID = 1L;

    private Tablero tablero;
    private ColorPieza turnoActual;
    private boolean enJaque;
    private boolean partidaTerminada;
    private Usuario jugadorBlanco;
    private Usuario jugadorAzul;
    private ColorPieza ganador;

    /**
     * Constructor de la clase Partida que inicializa una nueva partida. Se le
     * deben pasar como paramentros dos objetos Usuario.
     *
     * @param jugadorBlanco Usuario que jugará con blancas
     * @param jugadorAzul Usuario que jugará con azules
     */
    public Partida(Usuario jugadorBlanco, Usuario jugadorAzul) {
        tablero = new Tablero();
        turnoActual = ColorPieza.BLANCO;
        enJaque = false;
        partidaTerminada = false;
        this.jugadorBlanco = jugadorBlanco;
        this.jugadorAzul = jugadorAzul;
    }

    /**
     * Metodo que propone realizar un movimiento en el tablero, solo se realiza
     * si el metodo puedeMoverse devulve true. En caso afirmativo actualiza la
     * partida y verifica si existe jugada (jaques...).
     *
     * @param origen Posición de salida de la pieza
     * @param destino Posición a la que se intenta mover
     * @return true si el movimiento fue válido y se realizó con éxito, false en
     * caso contrario
     */
    public boolean moverPieza(Posicion origen, Posicion destino) {
        Pieza pieza = getTablero().getCasilla(origen);

        if (pieza == null || pieza.getColor() != getTurnoActual()) {
            return false;
        }

        if (!pieza.puedeMoverse(origen, destino, getTablero())) {
            return false;
        }

        if (!simulaMovimientoYEvitaJaque(origen, destino)) {
            return false;
        }

        //el movimiento efectivo
        Pieza piezaDestino = getTablero().getCasilla(destino);
        tablero.setCasilla(origen, null);
        tablero.setCasilla(destino, pieza);
        pieza.mover();

        //enroque si es el rey y la distancia absoluta entre el destino y el origen es 2
        if (pieza instanceof Rey && Math.abs(destino.getColumna() - origen.getColumna()) == 2) {
            realizarEnroque(origen, destino);
        }

        // control de turno
        ColorPieza turnoAnterior = getTurnoActual();
        setTurnoActual(turnoAnterior == ColorPieza.BLANCO ? ColorPieza.AZUL : ColorPieza.BLANCO);

        verificarJaqueYMate();

        // comprobacion de tablas tras cada movimiento
        if (!estaTerminada() && esTablas()) {
            //System.out.println("TABLAS!!!!!!!!!!"); 
            setPartidaTerminada(true);
            // sin ganador porque es empate
            finalizarPartida();
        }

        return true;
    }

    /**
     * Método que comprueba si el jugador en turno tiene algún movimiento
     * disponible.
     *
     * @return true si el jugador puede realizar al menos un movimiento, false
     * en caso contrario
     */
    private boolean tieneMovimientosDisponibles() {
        //comprobar todas las piezas 
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                Posicion origen = new Posicion(i, j);
                Pieza pieza = tablero.getCasilla(origen);

                // cuando tenemos la pieza
                if (pieza != null && pieza.getColor() == getTurnoActual()) {
                    // comprobamos ¡ los posibles destinos
                    for (int di = 0; di < 8; di++) {
                        for (int dj = 0; dj < 8; dj++) {
                            Posicion destino = new Posicion(di, dj);
                            // si puede moverse return true
                            if (pieza.puedeMoverse(origen, destino, tablero)
                                    && simulaMovimientoYEvitaJaque(origen, destino)) {
                                return true;
                            }
                        }
                    }
                }
            }
        }
        //System.out.println(" NO HAY movimientos disponibles");
        return false;
    }

    /**
     * Método auxiliar que busca en el tablero y devuelve el objeto rey del
     * color especificado.
     *
     * @param color Color del rey a buscar
     * @return Rey encontrado o null si no se encuentra
     */
    private Rey encontrarRey(ColorPieza color) {
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                Pieza pieza = tablero.getCasilla(new Posicion(i, j));
                if (pieza instanceof Rey && pieza.getColor() == color) {
                    return (Rey) pieza;
                }
            }
        }
        return null;
    }

    /**
     * Método que comprueba si hay jaque mate verificando que que no haya
     * movimientos disponibles para evitarlo.
     *
     * @return true si hay jaque mate, false en caso contrario
     */
    public boolean hayJaqueMate() {
        Rey reyActual = encontrarRey(getTurnoActual());
        if (reyActual == null || !reyActual.estaEnJaque(tablero)) {
            return false;
        }

        // la posición del rey
        Posicion posReyActual = null;
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                Pieza pieza = tablero.getCasilla(new Posicion(i, j));
                if (pieza == reyActual) {
                    posReyActual = new Posicion(i, j);
                    break;
                }
            }
            if (posReyActual != null) {
                break;
            }
        }

        //movimientos del rey
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                if (i == 0 && j == 0) {
                    continue;
                }

                Posicion destino = new Posicion(
                        posReyActual.getFila() + i,
                        posReyActual.getColumna() + j
                );

                if (destino.esValida() && simulaMovimientoYEvitaJaque(posReyActual, destino)) {
                    //System.out.println("HAY MOVIMIENTOS DISPONIBLES DEL REY");
                    return false;
                }
            }
        }

        //otras piezas
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                Posicion origen = new Posicion(i, j);
                Pieza pieza = tablero.getCasilla(origen);

                if (pieza != null && pieza.getColor() == getTurnoActual() && !(pieza instanceof Rey)) {
                    for (int di = 0; di < 8; di++) {
                        for (int dj = 0; dj < 8; dj++) {
                            Posicion destino = new Posicion(di, dj);
                            if (pieza.puedeMoverse(origen, destino, tablero)
                                    && simulaMovimientoYEvitaJaque(origen, destino)) {
                                //System.out.println("Aguna pieza puede defender");
                                return false;
                            }
                        }
                    }
                }
            }
        }

        //System.out.println("No hay movimientos..JAQUE MATE!!!!");
        return true;
    }

    /**
     * Método auxilar que simula un movimiento para probar si se deja al rey al
     * descubierto (en jaque).
     *
     * @param origen Posición inicial de la pieza
     * @param destino Posición final de la pieza
     * @return true si el movimiento es seguro, false si deja al rey en jaque
     */
    private boolean simulaMovimientoYEvitaJaque(Posicion origen, Posicion destino) {
        Pieza piezaOrigen = tablero.getCasilla(origen);
        Pieza piezaDestino = tablero.getCasilla(destino);
        boolean movimientoSeguro = false;

        // simulacion de movimiento
        tablero.setCasilla(destino, piezaOrigen);
        tablero.setCasilla(origen, null);

        try {
            // encontrar rey 
            Rey reyPropio = null;
            Posicion posRey = null;

            for (int i = 0; i < 8 && reyPropio == null; i++) {
                for (int j = 0; j < 8; j++) {
                    Pieza pieza = tablero.getCasilla(new Posicion(i, j));
                    if (pieza instanceof Rey && pieza.getColor() == getTurnoActual()) {
                        reyPropio = (Rey) pieza;
                        posRey = new Posicion(i, j);
                        break;
                    }
                }
            }

            //comprobar si quedaría en jaque despues del movimiento
            if (reyPropio != null) {
                movimientoSeguro = !reyPropio.estaEnJaque(tablero);
            }
        } finally {
            //deshacer el mov simuladdo
            tablero.setCasilla(origen, piezaOrigen);
            tablero.setCasilla(destino, piezaDestino);
        }

        return movimientoSeguro;
    }

    /**
     * Método para comprobar si la partida en su estado actual es tablas.
     * Considerando rey ahogado o rey contra rey.
     *
     * @return true si la posición es tablas, false en caso contrario
     */
    public boolean esTablas() {
        // Si el jugador actual no tiene movimientos legales y no está en jaque, es rey ahogado
        if (!tieneMovimientosDisponibles() && !estaEnJaque()) {
            //System.out.println("REY AHOGADO!!!!!!!!!");
            return true;
        }
        int piezasBlancas = 0;
        int piezasAzules = 0;
        Rey reyBlanco = null;
        Rey reyAzul = null;

        //contar piezas y encontrar reyes
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                Pieza pieza = tablero.getCasilla(new Posicion(i, j));
                if (pieza != null) {
                    if (pieza.getColor() == ColorPieza.BLANCO) {
                        piezasBlancas++;
                        if (pieza instanceof Rey) {
                            reyBlanco = (Rey) pieza;
                        }
                    } else {
                        piezasAzules++;
                        if (pieza instanceof Rey) {
                            reyAzul = (Rey) pieza;
                        }
                    }
                }
            }
        }

        //ci solo quedan los reyes, es tablas
        if (piezasBlancas == 1 && piezasAzules == 1 && reyBlanco != null && reyAzul != null) {
            return true;
        }

        // es tablas si el rey no puede moverse y no hay piezas de su color
        if (getTurnoActual() == ColorPieza.BLANCO && piezasBlancas == 1 && reyBlanco != null) {
            return !reyTienePosiblesMovimientos(reyBlanco);
        } else if (getTurnoActual() == ColorPieza.AZUL && piezasAzules == 1 && reyAzul != null) {
            return !reyTienePosiblesMovimientos(reyAzul);
        }

        return false;
    }

    /**
     * Método auxiliar para comprobar los movimientos disponibles de un rey qeu
     * se pasa como parametro.
     *
     * @param rey Rey a verificar
     * @return true si el rey tiene al menos un movimiento legal, false en caso
     * contrario
     */
    private boolean reyTienePosiblesMovimientos(Rey rey) {
        //recorremos el tablero buscando al rey pasado como parametro y cogemos su posicion
        Posicion posRey = null;
        for (int i = 0; i < 8 && posRey == null; i++) {
            for (int j = 0; j < 8; j++) {
                if (tablero.getCasilla(new Posicion(i, j)) == rey) {
                    posRey = new Posicion(i, j);
                    break;
                }
            }
        }

        //por si acaso aunque no deberia de pasar no lo quiero borrar
        if (posRey == null) {
            return false;
        }

        // comprobamos las casillas adyacentes
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                if (i == 0 && j == 0) {
                    continue;
                }

                Posicion posDestino = new Posicion(
                        posRey.getFila() + i,
                        posRey.getColumna() + j
                );

                if (rey.puedeMoverse(posRey, posDestino, tablero)) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Metodo que controla el enroque, moviendo tanto el rey como la torre.
     *
     * @param origen Posición inicial del rey
     * @param destino Posición final del rey
     */
    private void realizarEnroque(Posicion origen, Posicion destino) {
        int filaRey = origen.getFila();
        boolean enroqueLargo = destino.getColumna() < origen.getColumna();

        // coger las columnas para la torre
        int colTorreOrigen;
        int colTorreDestino;

        if (enroqueLargo) {
            colTorreOrigen = 0;
            colTorreDestino = 3;
        } else {
            colTorreOrigen = 7;
            colTorreDestino = 5;
        }

        //y moverla
        Posicion posTorreOrigen = new Posicion(filaRey, colTorreOrigen);
        Posicion posTorreDestino = new Posicion(filaRey, colTorreDestino);

        //System.out.println("ENROQUE!!!");
        //System.out.println("origen: fila=" + filaRey + ", col=" + colTorreOrigen);
        //System.out.println("destino: fila=" + filaRey + ", col=" + colTorreDestino);
        Pieza torre = tablero.getCasilla(posTorreOrigen);

        if (torre instanceof Torre) {
            //importante limpiar la casilla origen antes de mover
            tablero.setCasilla(posTorreOrigen, null);
            //mover la torre a su destino
            tablero.setCasilla(posTorreDestino, torre);
            torre.mover();
            //System.out.println("ENROQUE EXISTOTOS");
        } else {
            //System.out.println("Error en el enroque");
        }
    }

    /**
     * Metodo que finaliza la partida y registra y actualiza las estadísticas.
     */
    public void finalizarPartida() {
        if (estaTerminada()) {
            if (ganador != null) {
                if (ganador == ColorPieza.BLANCO) {
                    //System.out.println("victoria registrada BLANCAS ----- " + jugadorBlanco.getNombre());
                    getJugadorBlanco().registrarVictoria();
                    getJugadorAzul().registrarDerrota();
                } else {
                    //System.out.println("victoria registrada AZULES ----- " + jugadorAzul.getNombre());
                    getJugadorAzul().registrarVictoria();
                    getJugadorBlanco().registrarDerrota();

                }
            } else {
                //System.out.println("EMPATE registrado");
                getJugadorBlanco().registrarEmpate();
                getJugadorAzul().registrarEmpate();
            }
        }
    }

    /**
     * Método que verifica si hay jaque y jaque mate después de cada movimiento
     * utilizando todos los metodos auxiliares. Finaliza la partida si es mate.
     */
    private void verificarJaqueYMate() {
        Rey reyActual = encontrarRey(getTurnoActual());
        if (reyActual == null) {
            return;
        }

        boolean estaEnJaque = reyActual.estaEnJaque(tablero);
        setEnJaque(estaEnJaque);

        if (estaEnJaque) {
            //System.out.println("JAQUE!!!! Verificando mate...");

            if (hayJaqueMate()) {
                //System.out.println("JAQUE MATE");
                setPartidaTerminada(true);
                ColorPieza ganador;
                //el ganador es el del turno anterior porque se cambia el turno al mover justo
                if (getTurnoActual() == ColorPieza.BLANCO) {
                    ganador = ColorPieza.AZUL;
                } else {
                    ganador = ColorPieza.BLANCO;
                }
                setGanador(ganador);
                finalizarPartida();
            } else {
                //System.out.println("NO es mate");
            }
        }
    }

    /**
     * @return the tablero
     */
    public Tablero getTablero() {
        return tablero;
    }

    /**
     * @param tablero the tablero to set
     */
    public void setTablero(Tablero tablero) {
        this.tablero = tablero;
    }

    /**
     * @param turnoActual the turnoActual to set
     */
    public void setTurnoActual(ColorPieza turnoActual) {
        this.turnoActual = turnoActual;
    }

    /**
     * @return the enJaque
     */
    public boolean estaEnJaque() {
        return enJaque;
    }

    /**
     * @param enJaque the enJaque to set
     */
    public void setEnJaque(boolean enJaque) {
        this.enJaque = enJaque;
    }

    /**
     * @return the partidaTerminada
     */
    public boolean estaTerminada() {
        return partidaTerminada;
    }

    /**
     * @param partidaTerminada the partidaTerminada to set
     */
    public void setPartidaTerminada(boolean partidaTerminada) {
        this.partidaTerminada = partidaTerminada;
    }

    /**
     * @return the turnoActual
     */
    public ColorPieza getTurnoActual() {
        return turnoActual;
    }

    /**
     * @return the jugadorBlanco
     */
    public Usuario getJugadorBlanco() {
        return jugadorBlanco;
    }

    /**
     * @return the jugadorAzul
     */
    public Usuario getJugadorAzul() {
        return jugadorAzul;
    }

    /**
     * @param ganador the ganador to set
     */
    public void setGanador(ColorPieza ganador) {
        this.ganador = ganador;
    }
    
}
