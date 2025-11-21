package model.piezas;

import model.Posicion;
import model.Tablero;

/**
 * Representa una Torre en un juego. Se mueve en línea recta horizontal o
 * vertical.
 *
 * @author Rubén García Rodríguez
 * @version 1.0
 * @see model.Tablero
 * @see model.Posicion
 * @see model.piezas.ColorPieza
 */
public class Torre extends Pieza {

    /**
     * Constructor del Torre.
     *
     * @param color Color de la pieza (BLANCO o AZUL)
     */
    public Torre(ColorPieza color) {
        super(color);
    }

    /**
     * Determina si la Torre puede moverse desde la posición de origen a la
     * posición de destino. Incluyec que el destino se valido, que el movimiento
     * sea en línea recta y que no haya piezas en el camino.
     *
     * @param origen posición inicial de la Torre
     * @param destino posición objetivo de la Torre
     * @param tablero estado actual del tablero de ajedrez
     * @return true si el movimiento es válido, false en caso contrario
     */
    @Override
    public boolean puedeMoverse(Posicion origen, Posicion destino, Tablero tablero) {
        if (!destino.esValida()) {
            //System.out.println("Torre: NO SE PUEDE");
            return false;
        }

        // primero hay que comprobar que sea la misma fila o columna el origen y ek destino
        boolean movimientoHorizontal = origen.getFila() == destino.getFila();
        boolean movimientoVertical = origen.getColumna() == destino.getColumna();

        //System.out.println("Torre Color: " + color);
        //System.out.println("ES Horizontal? " + movimientoHorizontal + ", ES Vertical? " + movimientoVertical);
        if (!movimientoHorizontal && !movimientoVertical) {
            return false;
        }

        //comprobamos el camino 
        int dirFila = Integer.compare(destino.getFila(), origen.getFila());
        int dirColumna = Integer.compare(destino.getColumna(), origen.getColumna());

        // primer la casilla despues del origen
        int currentFila = origen.getFila() + dirFila;
        int currentColumna = origen.getColumna() + dirColumna;

        // hasta una antes del destino
        while (currentFila != destino.getFila() || currentColumna != destino.getColumna()) {
            Posicion posicionIntermedia = new Posicion(currentFila, currentColumna);
            if (tablero.getCasilla(posicionIntermedia) != null) {
                //System.out.println("Torre: PIEZA EN MEDIO");
                return false;
            }
            currentFila += dirFila;
            currentColumna += dirColumna;
        }

        // por ultimo el destino
        Pieza piezaDestino = tablero.getCasilla(destino);
        boolean movimientoValido = piezaDestino == null || piezaDestino.getColor() != this.color;
        if (!movimientoValido) {
            //System.out.println("Torre: NO SE PUEDE MOVER");
        }
        return movimientoValido;
    }
}
