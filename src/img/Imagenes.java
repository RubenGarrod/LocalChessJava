package img;

import javax.swing.ImageIcon;

/**
 * Esta clase maneja la carga y acceso a todas las imágenes necesarias para el
 * funcionamiento del juego.
 *
 * @author Rubén García Rodríguez
 * @version 1.0
 */
public class Imagenes {

    private ImageIcon peonBlanco, peonAzul;
    private ImageIcon alfilBlanco, alfilAzul;
    private ImageIcon caballoBlanco, caballoAzul;
    private ImageIcon torreBlanco, torreAzul;
    private ImageIcon reyBlanco, reyAzul;
    private ImageIcon reinaBlanco, reinaAzul;

    private ImageIcon aviso, aviso2;
    private ImageIcon info1, info2;
    private ImageIcon ajedrez, usuarios, estadisticas;
    private ImageIcon iconoHombre, iconoMujer;
    private ImageIcon iconoJaque, iconoMate, iconoVictoria, iconoEnroque, iconoTablas;

    /**
     * Constructor que inicializa todos los recursos gráficos. Invoca los
     * métodos de carga de piezas y miscelánea.
     */
    public Imagenes() {
        super();
        cargarPiezas();
        cargarMiscelanea();
    }

    /**
     * Carga las imágenes de todas las piezas del juego.
     */
    private void cargarPiezas() {
        peonAzul = cargarImagen("/img/peon.png");
        alfilAzul = cargarImagen("/img/alfil.png");
        caballoAzul = cargarImagen("/img/caballo.png");
        torreAzul = cargarImagen("/img/torre.png");
        reyAzul = cargarImagen("/img/rey.png");
        reinaAzul = cargarImagen("/img/reina.png");
        peonBlanco = cargarImagen("/img/peonb.png");
        alfilBlanco = cargarImagen("/img/alfilb.png");
        caballoBlanco = cargarImagen("/img/caballob.png");
        torreBlanco = cargarImagen("/img/torreb.png");
        reyBlanco = cargarImagen("/img/reyb.png");
        reinaBlanco = cargarImagen("/img/reinab.png");
    }

    /**
     * Carga las imágenes toda la app asi en general.
     */
    private void cargarMiscelanea() {
        aviso2 = cargarImagen("/img/aviso2.png");
        aviso = cargarImagen("/img/aviso1.png");
        info1 = cargarImagen("/img/info1.png");
        info2 = cargarImagen("/img/info2.png");
        ajedrez = cargarImagen("/img/ajedrez.png");
        usuarios = cargarImagen("/img/usuarios.png");
        iconoHombre = cargarImagen("/img/hombre.png");
        iconoMujer = cargarImagen("/img/mujer.png");
        iconoJaque = cargarImagen("/img/jaque.png");
        iconoMate = cargarImagen("/img/mate.png");
        iconoVictoria = cargarImagen("/img/victoria.png");
        iconoEnroque = cargarImagen("/img/enroque.png");
        iconoTablas = cargarImagen("/img/tablas.png");
        estadisticas = cargarImagen("/img/estadisticas.png");
    }

    /**
     * Método auxiliar para cargar una imagen desde su ruta.
     *
     * @param ruta Ruta de la imagen dentro del protecto
     * @return ImageIcon creado a partir de la imagen cargada
     */
    private ImageIcon cargarImagen(String ruta) {
        return new ImageIcon(getClass().getResource(ruta));
    }

    //getters para piezas blancas
    /**
     * @return Imagen del peón blanco
     */
    public ImageIcon getPeonBlanco() {
        return peonBlanco;
    }

    /**
     * @return Imagen del alfil blanco
     */
    public ImageIcon getAlfilBlanco() {
        return alfilBlanco;
    }

    /**
     * @return Imagen del caballo blanco
     */
    public ImageIcon getCaballoBlanco() {
        return caballoBlanco;
    }

    /**
     * @return Imagen de la torre blanca
     */
    public ImageIcon getTorreBlanco() {
        return torreBlanco;
    }

    /**
     * @return Imagen del rey blanco
     */
    public ImageIcon getReyBlanco() {
        return reyBlanco;
    }

    /**
     * @return Imagen de la reina blanca
     */
    public ImageIcon getReinaBlanco() {
        return reinaBlanco;
    }

    //getters para piezas azules
    /**
     * @return Imagen del peón azul
     */
    public ImageIcon getPeonAzul() {
        return peonAzul;
    }

    /**
     * @return Imagen del alfil azul
     */
    public ImageIcon getAlfilAzul() {
        return alfilAzul;
    }

    /**
     * @return Imagen del caballo azul
     */
    public ImageIcon getCaballoAzul() {
        return caballoAzul;
    }

    /**
     * @return Imagen de la torre azul
     */
    public ImageIcon getTorreAzul() {
        return torreAzul;
    }

    /**
     * @return Imagen del rey azul
     */
    public ImageIcon getReyAzul() {
        return reyAzul;
    }

    /**
     * @return Imagen de la reina azul
     */
    public ImageIcon getReinaAzul() {
        return reinaAzul;
    }

    //getters para iconos de sistema
    /**
     * @return Icono de aviso tipo 1
     */
    public ImageIcon getAviso() {
        return aviso;
    }

    /**
     * @return Icono de aviso tipo 2
     */
    public ImageIcon getAviso2() {
        return aviso2;
    }

    /**
     * @return Icono de información tipo 1
     */
    public ImageIcon getInfo1() {
        return info1;
    }

    /**
     * @return Icono de información tipo 2
     */
    public ImageIcon getInfo2() {
        return info2;
    }

    /**
     * @return Icono principal del juego de ajedrez
     */
    public ImageIcon getAjedrez() {
        return ajedrez;
    }

    /**
     * @return Icono para la gestión de usuarios
     */
    public ImageIcon getUsuarios() {
        return usuarios;
    }

    /**
     * @return Avatar masculino para usuarios
     */
    public ImageIcon getIconoHombre() {
        return iconoHombre;
    }

    /**
     * @return Avatar femenino para usuarios
     */
    public ImageIcon getIconoMujer() {
        return iconoMujer;
    }

    // Getters para estados del juego
    /**
     * @return Icono mostrado cuando hay jaque
     */
    public ImageIcon getIconoJaque() {
        return iconoJaque;
    }

    /**
     * @return Icono mostrado cuando hay jaque mate
     */
    public ImageIcon getIconoMate() {
        return iconoMate;
    }

    /**
     * @return Icono mostrado en caso de victoria
     */
    public ImageIcon getIconoVictoria() {
        return iconoVictoria;
    }

    /**
     * @return Icono mostrado durante un enroque
     */
    public ImageIcon getIconoEnroque() {
        return iconoEnroque;
    }

    /**
     * @return Icono mostrado en caso de tablas
     */
    public ImageIcon getTablas() {
        return iconoTablas;
    }

    /**
     * @return Icono para la ventana de estadísticas
     */
    public ImageIcon getEstadisticas() {
        return estadisticas;
    }
}
