package model.piezas;

import model.Posicion;
import model.Tablero;

/**
 * Representa un peón en el juego. Se mueve una casilla hacia adelante (o dos en
 * su primer movimiento) y come en diagonal.
 *
 * @author Rubén García Rodríguez
 * @version 1.0
 * @see model.Tablero
 * @see model.Posicion
 * @see model.piezas.ColorPieza
 */
public class Peon extends Pieza {

    /**
     * Constructor del peón.
     *
     * @param color Color de la pieza (BLANCO o AZUL)
     */
    public Peon(ColorPieza color) {
        super(color);
    }

    /**
     * Verifica si el movimiento del peón es válido según las reglas. Incluye
     * movimiento simple, movimiento de dos casillas inicial y comer en
     * diagonal.
     *
     * @param origen Posición actual del peón
     * @param destino Posición a la que se quiere mover
     * @param tablero Estado del tablero
     * @return true si el movimiento es válido, false en caso contrario
     */
    @Override
    public boolean puedeMoverse(Posicion origen, Posicion destino, Tablero tablero) {
        //piezas blancas (abajo) se mueven hacia arriba (-1) azules (hacia arriba +1)
        int direccion;
        if (color == ColorPieza.BLANCO) {
            direccion = -1;
        } else {
            direccion = 1;
        }
        //aqui si es positivo el movimiento es hacia abajo
        int desplazamientoFila = destino.getFila() - origen.getFila();
        //aqui con abs porque queremos el movimiento en si da igual la direccion
        int desplazamientoCol = Math.abs(destino.getColumna() - origen.getColumna());

        //System.out.println("Peon Color: " + color + ", Dir: " + direccion);
        //System.out.println("Des Fila: " + desplazamientoFila + ", D Columna: " + desplazamientoCol);
        //el movimiento normal
        if (desplazamientoCol == 0 && desplazamientoFila == direccion) {
            return tablero.getCasilla(destino) == null;
        }

        //si es el primero (puede avanzar 2)
        if (primerMovimiento && desplazamientoCol == 0 && desplazamientoFila == 2 * direccion) {
            return tablero.getCasilla(destino) == null && tablero.getCasilla(new Posicion(origen.getFila() + direccion, origen.getColumna())) == null;
        }

        //para comer
        if (desplazamientoCol == 1 && desplazamientoFila == direccion) {
            System.out.println("Intentando captura diagonal");
            Pieza piezaDestino = tablero.getCasilla(destino);
            return piezaDestino != null && piezaDestino.getColor() != this.color;
        }

        //System.out.println("[Peon] mov NO PERMITIDO");
        return false;
    }
}
