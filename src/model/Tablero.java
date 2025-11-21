package model;

import model.piezas.Pieza;
import java.io.Serializable;

/**
 * Clase que representa el tablero de ajedrez y gestiona la disposición de las
 * piezas. Mantiene una matriz de 8x8 que almacena las piezas en sus posiciones
 * actuales y proporciona métodos para acceder y modificar el estado del
 * tablero.
 *
 * @author Rubén García Rodríguez
 * @version 1.0
 * @see model.Posicion
 * @see model.piezas.Pieza
 */
public class Tablero implements Serializable {

    private static final long serialVersionUID = 1L;

    private Pieza[][] casillas;

    /**
     * Constructor que inicializa un tablero vacío. Crea una matriz de 8x8 con
     * todas las casillas en null.
     */
    public Tablero() {
        casillas = new Pieza[8][8];
    }

    /**
     * Obtiene la pieza ubicada en una posición específica del tablero.
     *
     * @param pos Posición de la casilla a consultar
     * @return Pieza en la posición indicada, o null si la posición está vacía o
     * es inválida
     */
    public Pieza getCasilla(Posicion pos) {
        if (!pos.esValida()) {
            return null;
        }
        return casillas[pos.getFila()][pos.getColumna()];
    }

    /**
     * Coloca una pieza en una posición específica del tablero. Si la posición
     * no es válida, la operación se ignora.
     *
     * @param pos Posición donde colocar la pieza
     * @param pieza Pieza a colocar (puede ser null para vaciar la casilla)
     */
    public void setCasilla(Posicion pos, Pieza pieza) {
        if (pos.esValida()) {
            casillas[pos.getFila()][pos.getColumna()] = pieza;
        }
    }
    /*
    public boolean hayPiezasEntre(Posicion origen, Posicion destino) {
        // Implementar verificación de piezas en el camino
        // Útil para torres, alfiles y reina
        return false; // TODO: Implementar
    }*/
}
