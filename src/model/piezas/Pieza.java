package model.piezas;

import java.io.Serializable;
import model.Posicion;
import model.Tablero;

/**
 * Clase abstracta para la representación de las piezas del ajedrez. Fuerza a
 * las clases específicas de las piezas a tener el método puedeMoverse, un color
 * y una variable booleana para sabar si esta en su posicion inicial o ya se ha
 * movido.
 *
 * La clase es abstracta porque no tiene sentido la existencia de una pieza
 * genérica por si sola, pero si es bueno tener esta clase para que las demas
 * hereden de ella y poder manejarlas de forma conjunta en determinados puntos
 * del desarrollo.
 *
 * @author Rubén García Rodríguez
 * @version 1.0
 * @see model.Tablero
 * @see model.Posicion
 * @see model.piezas.ColorPieza
 */
public abstract class Pieza implements Serializable {

    private static final long serialVersionUID = 1L;

    protected ColorPieza color;
    protected boolean primerMovimiento;

    /**
     * Constructor para crear una nueva pieza. Inicializa la pieza con su color
     * y establece que aún no se ha movido.
     *
     * @param color Color de la pieza (BLANCO o AZUL)
     */
    public Pieza(ColorPieza color) {
        this.color = color;
        this.primerMovimiento = true;
    }

    /**
     * Determina si la pieza puede moverse desde una posición origen a una
     * posición destino. Este método debe ser implementado por cada tipo
     * específico de pieza según sus reglas de movimiento concretas.
     *
     * @param origen Posición actual de la pieza
     * @param destino Posición a la que se intenta mover
     * @param tablero Estado actual del tablero
     * @return true si el movimiento es válido, false en caso contrario
     */
    public abstract boolean puedeMoverse(Posicion origen, Posicion destino, Tablero tablero);

    /**
     * Registra que la pieza ha sido movida.
     */
    public void mover() {
        primerMovimiento = false;
    }

    /**
     * Obtiene el color de la pieza.
     *
     * @return Color de la pieza (BLANCO o AZUL)
     */
    public ColorPieza getColor() {
        return color;
    }

    /**
     * Verifica si la pieza aún no se ha movido..
     *
     * @return true si la pieza no se ha movido aún, false en caso contrario
     */
    public boolean esPrimerMovimiento() {
        return primerMovimiento;
    }
}
