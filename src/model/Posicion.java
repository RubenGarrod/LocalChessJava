package model;

/**
 * Clase que representa una posición en el tablero mediante coordenadas
 * fila-columna. Las posiciones se utilizan para identificar las ubicaciones de
 * las piezas y validar movimientos en el tablero.
 *
 * @author Rubén García Rodríguez
 * @version 1.0
 */
public class Posicion {

    private int fila;
    private int columna;

    /**
     * Constructor que crea una nueva posición.
     *
     * @param fila Número de fila (0-7)
     * @param columna Número de columna (0-7)
     */
    public Posicion(int fila, int columna) {
        this.fila = fila;
        this.columna = columna;
    }

    /**
     * @return the fila
     */
    public int getFila() {
        return fila;
    }

    /**
     * @return the columna
     */
    public int getColumna() {
        return columna;
    }

    /**
     * Verifica si la posición está dentro de los límites del tablero.
     *
     * @return true si la posición es válida (dentro del tablero), false en caso
     * contrario
     */
    public boolean esValida() {
        return fila >= 0 && fila < 8 && columna >= 0 && columna < 8;
    }

}
