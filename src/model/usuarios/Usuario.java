package model.usuarios;

import java.io.Serializable;

/**
 * Clase que representa un usuario de la app, manteniendo sus datos personales
 * y estadísticas de juego.
 * 
 * @author Rubén García Rodríguez
 * @version 1.0
 * @see model.usuarios.GestorUsuarios
 */
public class Usuario implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String nombre;      
    private boolean iconoMasculino;     
    private int partidasJugadas;
    private int partidasGanadas;
    private int partidasPerdidas;
    private int partidasEmpatadas;
    private double porcentajeVictorias;

        /**
     * Constructor que crea un nuevo usuario con estadísticas iniciales en cero.
     * 
     * @param nombre Nombre del usuario (inmutable una vez establecido)
     * @param iconoMasculino true para usar icono masculino, false para femenino
     */
    public Usuario(String nombre, boolean iconoMasculino) {
        this.nombre = nombre;
        this.iconoMasculino = iconoMasculino;
        this.partidasJugadas = 0;
        this.partidasGanadas = 0;
        this.partidasPerdidas = 0;
        this.partidasEmpatadas = 0;
        this.porcentajeVictorias = 0.0;
    }

    /**
     *
     * @return nombre
     */
    public String getNombre() {
        return nombre;
    }

    /**
     *
     * @return iconoMasculino
     */
    public boolean isIconoMasculino() {
        return iconoMasculino;
    }

    /**
     *
     * @param iconoMasculino
     */
    public void setIconoMasculino(boolean iconoMasculino) {
        this.iconoMasculino = iconoMasculino;
    }

    /**
     *
     * @return partidasJugadas
     */
    public int getPartidasJugadas() {
        return partidasJugadas;
    }

    /**
     *
     * @return partidasGanadas
     */
    public int getPartidasGanadas() {
        return partidasGanadas;
    }

    /**
     *
     * @return partidasPerdidas
     */
    public int getPartidasPerdidas() {
        return partidasPerdidas;
    }

    /**
     *
     * @return porcentajeVictorias
     */
    public double getPorcentajeVictorias() {
        return porcentajeVictorias;
    }

    /**
     *
     * @return partidasEmpatadas
     */
    public int getPartidasEmpatadas() {
        return partidasEmpatadas;
    }
    
    /**
     * Registra una victoria para el usuario.
     * Incrementa el contador de partidas jugadas y ganadas,
     * y actualiza el porcentaje de victorias.
     */
    public void registrarVictoria() {
        partidasJugadas++;
        partidasGanadas++;
        actualizarPorcentaje();
        /*System.out.println("Victoria registrada para " + nombre + " [ANTES -> DESPUÉS]:"
                + " Ganadas: " + (partidasGanadas - 1) + "->" + partidasGanadas
                + " Perdidas: " + partidasPerdidas + "->" + partidasPerdidas
                + " Total: " + (partidasJugadas - 1) + "->" + partidasJugadas);*/
    }

        /**
     * Registra una derrota para el usuario.
     * Incrementa el contador de partidas jugadas y perdidas,
     * y actualiza el porcentaje de victorias.
     */
    public void registrarDerrota() {
        partidasJugadas++;
        partidasPerdidas++;
        actualizarPorcentaje();
        /*System.out.println("Derrota registrada para " + nombre + " [ANTES -> DESPUÉS]:"
                + " Ganadas: " + partidasGanadas + "->" + partidasGanadas
                + " Perdidas: " + (partidasPerdidas - 1) + "->" + partidasPerdidas
                + " Total: " + (partidasJugadas - 1) + "->" + partidasJugadas);*/
    }

    /**
     * Registra un empate para el usuario. Incrementa el contador de partidas
     * jugadas y empatadas, y actualiza el porcentaje de victorias.
     */
    public void registrarEmpate() {
        partidasJugadas++;
        partidasEmpatadas++;
        actualizarPorcentaje();
        /*System.out.println("Empate registrado JUGADOR:" + nombre
                + "STATS: G=" + partidasGanadas + ", P=" + partidasPerdidas
                + ", E=" + partidasEmpatadas + ", T=" + partidasJugadas);*/
    }

    /**
     * Metodo que actualiza el porcentaje de victorias del usuario. Los empates
     * se contabilizan como medio punto para el cálculo.
     */
    private void actualizarPorcentaje() {
        if (partidasJugadas > 0) {
            // Considerar empates como medio punto
            porcentajeVictorias = (double) (partidasGanadas + (partidasEmpatadas * 0.5)) / partidasJugadas * 100;
        }
    }

    /**
     * Compara este usuario con otro objeto para determinar si son iguales. La
     * comparación se basa únicamente en el nombre del usuario.
     *
     * @param obj Objeto a comparar con este usuario
     * @return true si los usuarios tienen el mismo nombre, false en caso
     * contrario
     */
    @Override
    public boolean equals(Object obj) {
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Usuario other = (Usuario) obj;
        return nombre.equals(other.nombre);
    }

    /**
     * Calcula el código hash. Se basa únicamente en el nombre del usuario para
     * mantener consistencia con el método equals.
     *
     * @return código hash basado en el nombre del usuario
     */
    @Override
    public int hashCode() {
        return nombre.hashCode();
    }

    /**
     * Devuelve una representación en cadena del usuario. Incluye el nombre y,
     * si ha jugado partidas, sus estadísticas completas.
     *
     * @return Cadena con el formato "nombre (porcentaje% - W:victorias
     * D:empates L:derrotas)"
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(nombre);

        if (partidasJugadas > 0) {
            sb.append(" (");
            sb.append(String.format("%.1f%%", porcentajeVictorias));
            sb.append(" - W:");
            sb.append(partidasGanadas);
            sb.append(" D:");  // D de Draw (empate)
            sb.append(partidasEmpatadas);
            sb.append(" L:");
            sb.append(partidasPerdidas);
            sb.append(")");
        }
        return sb.toString();
    }

}
