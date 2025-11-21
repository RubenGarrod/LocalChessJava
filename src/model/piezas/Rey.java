package model.piezas;

import model.Posicion;
import model.Tablero;

/**
 * Representa la pieza del Rey en un juego de ajedrez. Es la pieza más
 * importante del juego, puede moverse una casilla en cualquier dirección, no
 * puede moverse a casillas en las que sería comido el siguiente turno, y puede
 * realizar enroque con la torre.
 *
 * @author Rubén García Rodríguez
 * @version 1.0
 * @see model.Tablero
 * @see model.Posicion
 * @see model.piezas.ColorPieza
 */
public class Rey extends Pieza {

    /**
     * Constructor del Rey que establece su color.
     *
     * @param color Color de la pieza (blanco o negro)
     */
    public Rey(ColorPieza color) {
        super(color);
    }

    /**
     * Método que verifica si un movimiento del Rey es válido según las
     * condiciones del juego. Comprueba que en la casilla de destino no haya una
     * pieza del mismo color, que el destino no este amenazado y tambien las
     * condiciones de enroque si es el caso.
     *
     * @param origen Posición inicial del Rey
     * @param destino Posición a la que se intenta mover el Rey
     * @param tablero Tablero de ajedrez actual
     * @return true si el movimiento es válido, false en caso contrario
     */
    @Override
    public boolean puedeMoverse(Posicion origen, Posicion destino, Tablero tablero) {
        if (!destino.esValida()) {
            //System.out.println("Rey: NO SE PUEDE");
            return false;
        }

        int desplazamientoFila = Math.abs(destino.getFila() - origen.getFila());
        int desplazamientoCol = Math.abs(destino.getColumna() - origen.getColumna());

        // primero si es enroque (y primer movimiento)
        if (desplazamientoFila == 0 && desplazamientoCol == 2 && primerMovimiento) {
            return puedeEnrocar(origen, destino, tablero);
        }

        // maximo 1 posicion de desplazamiento, la direccion no importa, si hay una del color en el destino false
        if (desplazamientoFila <= 1 && desplazamientoCol <= 1) {
            Pieza piezaDestino = tablero.getCasilla(destino);
            if (piezaDestino != null && piezaDestino.getColor() == this.color) {
                return false;
            }

            // simulamos el movimiento con el metodo de amenaza para ver si quedaria en jaque
            Pieza piezaOriginal = tablero.getCasilla(destino);
            tablero.setCasilla(destino, this);
            tablero.setCasilla(origen, null);
            boolean casillaSegura = !esCasillaAmenazada(destino, tablero);

            // y lo deshacemos
            tablero.setCasilla(origen, this);
            tablero.setCasilla(destino, piezaOriginal);

            return casillaSegura;
        }
        return false;
    }

    /**
     * Método que verifica si una casilla está amenazada por piezas enemigas. Es
     * decir, comprueba si alguna pieza del color opuesto puede moverse a la
     * casilla especificada. Simula intentos de movimiento de todas las piezas
     * rivales hasta el destino, si alguna es true, es casilla amenazada.
     *
     * @param pos Posición a comprobar
     * @param tablero Tablero de ajedrez actual
     * @return true si la casilla está amenazada, false en caso contrario
     */
    private boolean esCasillaAmenazada(Posicion pos, Tablero tablero) {
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                Posicion origen = new Posicion(i, j);
                Pieza pieza = tablero.getCasilla(origen);
                if (pieza != null && pieza.getColor() != this.color) {
                    if (pieza.puedeMoverse(origen, pos, tablero)) {
                        //System.out.println("Casilla " + pos.getFila() + "," + pos.getColumna() + " amenazada por pieza en " + i + "," + j);
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * Método que determina si el Rey está en jaque. Para ello comprueba la
     * casilla actual del Rey con el metodo esCasillaAmenazada().
     *
     * @param tablero Tablero de ajedrez actual
     * @return true si el Rey está en jaque, false en caso contrario
     */
    public boolean estaEnJaque(Tablero tablero) {
        //se busca la posicion del rey y se comprueba con el metodo
        Posicion posRey = null;
        for (int i = 0; i < 8 && posRey == null; i++) {
            for (int j = 0; j < 8; j++) {
                Posicion pos = new Posicion(i, j);
                Pieza pieza = tablero.getCasilla(pos);
                if (pieza == this) {
                    posRey = pos;
                    break;
                }
            }
        }

        return posRey != null && esCasillaAmenazada(posRey, tablero);
    }

    /**
     * Método que verifica si el Rey puede realizar un enroque. Condiciones que
     * comprueba: el Rey no puede estar en jaque, la torre no se ha movido, que
     * no haya piezas entre el Rey y la Torre y que el Rey no pase por casillas
     * amenazadas por piezas rivales.
     *
     * @param origen Posición inicial del Rey
     * @param destino Posición de destino del Rey
     * @param tablero Tablero de ajedrez actual
     * @return true si el enroque es válido, false en caso contrario
     */
    private boolean puedeEnrocar(Posicion origen, Posicion destino, Tablero tablero) {
        if (estaEnJaque(tablero)) {
            //System.out.println("Rey:EN JAQUE NO SE PUEDE ENROQUE");
            return false;
        }
        //priemro cer si es corto o largo
        boolean enroqueLargo = destino.getColumna() < origen.getColumna();
        int columnaInicial;

        if (enroqueLargo) {
            columnaInicial = 0;
            //System.out.println("ENROQUE LARGO");
        } else {
            columnaInicial = 7;
            //System.out.println("ENROQUE CORTO");
        }
        //System.out.println("Col torre: " + columnaInicial);

        // comprobamos que la torre no se haya movido
        Posicion posTorre = new Posicion(origen.getFila(), columnaInicial);
        Pieza torre = tablero.getCasilla(posTorre);
        if (torre != null) {
            //System.out.println("Es primer movimiento de torre? " + torre.esPrimerMovimiento());
        }
        if (!(torre instanceof Torre) || !torre.esPrimerMovimiento()) {
            //System.out.println("Torre NO PUEDE ENROCAR");
            return false;
        }
        // comprobar casillas entre el rey y la torre
        int inicio = Math.min(origen.getColumna(), columnaInicial) + 1;
        int fin = Math.max(origen.getColumna(), columnaInicial);

        for (int col = inicio; col < fin; col++) {
            //si encontramos una pieza return false
            if (tablero.getCasilla(new Posicion(origen.getFila(), col)) != null) {
                //System.out.println("NO HAY ENROQUE pieza en columna " + col);
                return false;
            }
        }
        //cogemos la direccion del movimiento para comprobar amenazas
        int direccion;

        if (enroqueLargo) {
            direccion = -1;
        } else {
            direccion = 1;
        }
        // el rey no puede pasar por casillas amenazadas, comprobamos
        for (int col = origen.getColumna(); Math.abs(col - origen.getColumna()) <= 2; col += direccion) {
            if (col != origen.getColumna() && col != destino.getColumna()) {
                Posicion pos = new Posicion(origen.getFila(), col);
                if (esCasillaAmenazada(pos, tablero)) {
                    //System.out.println("NO HAY ENROQUE amenaza en columna " + col);
                    return false;
                }
            }
        }
        //System.out.println("ENROQUE!!!");
        return true;
    }

}
