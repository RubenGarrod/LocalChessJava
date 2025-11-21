package model.piezas;

import model.Posicion;
import model.Tablero;

/**
 * Representa la pieza de la Reina en un juego de ajedrez. Es la pieza más
 * poderosa del tablero, puede moverse en cualquier dirección, el numero de
 * casillas que quiera, tanto en línea recta, como vertical, horizontal o
 * diagonal. Comiendo de la misma forma las piezas rivales.
 *
 * @author Rubén García Rodríguez
 * @version 1.0
 * @see model.Tablero
 * @see model.Posicion
 * @see model.piezas.ColorPieza
 */
public class Reina extends Pieza {

    /**
     * Constructor de la Reina que establece su color.
     *
     * @param color Color de la pieza (blanco o negro)
     */
    public Reina(ColorPieza color) {
        super(color);
    }

    /**
     * Verifica si la Reina puede moverse desde una posición de origen a una
     * posición de destino. Basicamente comprueba que no haya obstaculos en el
     * camino o el destino.
     *
     * @param origen Posición inicial de la Reina
     * @param destino Posición a la que se intenta mover la Reina
     * @param tablero Tablero de ajedrez actual
     * @return true si el movimiento es válido, false en caso contrario
     */
    @Override
    public boolean puedeMoverse(Posicion origen, Posicion destino, Tablero tablero) {
        if (!destino.esValida()) {
            //System.out.println("Reina: NO SE PUEDE");
            return false;
        }
        //basicamente se combinan los movimientos de la torre y el alfil
        int desplazamientoFila = Math.abs(destino.getFila() - origen.getFila());
        int desplazamientoCol = Math.abs(destino.getColumna() - origen.getColumna());

        //System.out.println("Reina Color: " + color);
        //System.out.println("D Fila: " + desplazamientoFila + ", D Columna: " + desplazamientoCol);
        //si en un eje no se desplaza (como la torre)
        boolean movimientoRecto = desplazamientoFila == 0 || desplazamientoCol == 0;
        //si lo que se mueve en fila se mueve en columna es diagonal
        boolean movimientoDiagonal = desplazamientoFila == desplazamientoCol;

        if (!movimientoRecto && !movimientoDiagonal) {
            return false;
        }

        //comprobar el camino
        int dirFila = Integer.compare(destino.getFila(), origen.getFila());
        int dirColumna = Integer.compare(destino.getColumna(), origen.getColumna());
        //desde el origen como siempre
        int currentFila = origen.getFila() + dirFila;
        int currentColumna = origen.getColumna() + dirColumna;

        //hasta una antes del destino
        while (currentFila != destino.getFila() || currentColumna != destino.getColumna()) {
            Posicion posicionIntermedia = new Posicion(currentFila, currentColumna);
            if (tablero.getCasilla(posicionIntermedia) != null) {
                //System.out.println("Reina: Hay una PIEZA EN MEDIO");
                return false;
            }
            currentFila += dirFila;
            currentColumna += dirColumna;
        }

        //esto como todas
        Pieza piezaDestino = tablero.getCasilla(destino);
        boolean movimientoValido = piezaDestino == null || piezaDestino.getColor() != this.color;
        if (!movimientoValido) {
            //System.out.println("Reina: NO SE PUEDE MOVER");
        }

        return movimientoValido;
    }
}
