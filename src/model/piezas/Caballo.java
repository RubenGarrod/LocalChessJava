package model.piezas;

import model.Posicion;
import model.Tablero;

/**
 * Representa una pieza de Caballo en un juego de ajedrez. Se mueve en forma de
 * L, 2 casillas en una dirección y 1 casilla perpendicular a esa dirección.
 *
 * @author Rubén García Rodríguez
 * @version 1.0
 * @see model.Tablero
 * @see model.Posicion
 * @see model.piezas.ColorPieza
 */
public class Caballo extends Pieza {

    /**
     * Constructor del Caballo.
     *
     * @param color Color de la pieza (BLANCO o AZUL)
     */
    public Caballo(ColorPieza color) {
        super(color);
    }

    /**
     * Determina si el Caballo puede moverse desde la posición de origen a la
     * posición de destino. Comprobando si el movimiento es en forma de L o si
     * el estino está vacío o contiene una pieza del oponente.
     *
     * @param origen posición inicial del Caballo
     * @param destino posición objetivo del Caballo
     * @param tablero estado actual del tablero de ajedrez
     * @return true si el movimiento es válido, false en caso contrario
     */
    @Override
    public boolean puedeMoverse(Posicion origen, Posicion destino, Tablero tablero) {
        if (!destino.esValida()) {
            return false;
        }

        // el desplazamiento debe ser 2 en una variable y 1 en la otra 
        int desplazamientoFila = Math.abs(destino.getFila() - origen.getFila());
        int desplazamientoCol = Math.abs(destino.getColumna() - origen.getColumna());

        if (!((desplazamientoFila == 2 && desplazamientoCol == 1) || (desplazamientoFila == 1 && desplazamientoCol == 2))) {
            return false;
        }

        //como puede saltar otras piezas solo se comprueba el destino
        Pieza piezaDestino = tablero.getCasilla(destino);
        return piezaDestino == null || piezaDestino.getColor() != this.color;
    }
}
