package model.piezas;

import model.Posicion;
import model.Tablero;

/**
 * Representa un alfil en el juego. Se mueve en diagonal en cualquier dirección
 * y cualquier numero de casillas, comiendo de la misma forma.
 *
 * @author Rubén García Rodríguez
 * @version 1.0
 * @see model.Tablero
 * @see model.Posicion
 * @see model.piezas.ColorPieza
 */
public class Alfil extends Pieza {

    /**
     * Constructor del Alfil.
     *
     * @param color Color de la pieza (BLANCO o AZUL)
     */
    public Alfil(ColorPieza color) {
        super(color);
    }

    /**
     * Verifica si el movimiento del alfil es válido según las reglas. Incluye
     * comprobación del camino (que no haya piezas de por medio ya que no puede
     * saltar), como del destino, para que coma si es del color contrario o no
     * pueda moverse si hay una pieza del mismo color.
     *
     * @param origen Posición actual del peón
     * @param destino Posición a la que se quiere mover
     * @param tablero Estado del tablero
     * @return true si el movimiento es válido, false en caso contrario
     */
    @Override
    public boolean puedeMoverse(Posicion origen, Posicion destino, Tablero tablero) {
        if (!destino.esValida()) {
            //System.out.println("Alfil: NO SE PUEDE");
            return false;
        }

        //con absolute porque da igual la direccion solo importa que sea diagonal 
        int desplazamientoFila = Math.abs(destino.getFila() - origen.getFila());
        int desplazamientoCol = Math.abs(destino.getColumna() - origen.getColumna());

        //System.out.println("Alfil Color: " + color);
        //System.out.println("D Fila: " + desplazamientoFila + ", D Columna: " + desplazamientoCol);
        if (desplazamientoFila != desplazamientoCol) {
            //System.out.println("Alfil: no diagonal");
            return false;
        }

        //cogemos la direccion para comprobar si hay piezas por le camino
        int dirFila;
        if (destino.getFila() < origen.getFila()) {
            dirFila = -1;
        } else {
            dirFila = 1;
        }

        int dirColumna;
        if (destino.getColumna() < origen.getColumna()) {
            dirColumna = -1;
        } else {
            dirColumna = 1;
        }

        //la primera casilla es la siguiente del origen +1 ó -1
        int filaActual = origen.getFila() + dirFila;
        int columnaActual = origen.getColumna() + dirColumna;

        //y comprobamos las casillas hasta la de destino
        while (filaActual != destino.getFila() && columnaActual != destino.getColumna()) {
            Posicion posicionIntermedia = new Posicion(filaActual, columnaActual);
            if (tablero.getCasilla(posicionIntermedia) != null) {
                //System.out.println("Alfil: Hay una PIEZA EN MEDIO ");
                return false;
            }
            filaActual += dirFila;
            columnaActual += dirColumna;
        }

        // si no hay una pieza en destino y es del color contrario se puede mover
        Pieza piezaDestino = tablero.getCasilla(destino);
        boolean movimientoValido = piezaDestino == null || piezaDestino.getColor() != this.color;
        if (!movimientoValido) {
            //System.out.println("Alfil: NO SE PUEDE MOVER");
        }
        return movimientoValido;
    }
}
