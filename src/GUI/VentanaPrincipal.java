package GUI;

import componentes.PanelPiezas;
import i18n.GestorIdioma;
import img.Imagenes;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.Locale;
import java.util.ResourceBundle;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.filechooser.FileNameExtensionFilter;
import model.piezas.Alfil;
import model.piezas.Caballo;
import model.Partida;
import model.Posicion;
import model.piezas.ColorPieza;
import model.piezas.Peon;
import model.piezas.Pieza;
import model.piezas.Reina;
import model.piezas.Rey;
import model.Tablero;
import model.piezas.Torre;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.themes.FlatMacLightLaf;
import componentes.PanelLateral;
import java.awt.BorderLayout;
import javax.swing.Timer;
import model.usuarios.GestorUsuarios;
import model.usuarios.Usuario;
import preferencias.GestorPreferencias;

/**
 * Es la ventana principal del juego. Además, hace las veces de controlador
 * principal de todo el apartado grafico/visual y gestiona todas las
 * interacciones del juego.
 *
 * @author Rubén García Rodríguez
 * @version 0.1
 * @see model.Partida
 * @see componentes.PanelLateral
 */
public class VentanaPrincipal extends javax.swing.JFrame {

    private final Border BORDE_ERROR = BorderFactory.createLineBorder(Color.RED, 2);
    private final Border BORDE_SELECCION = BorderFactory.createBevelBorder(WIDTH, Color.GREEN, Color.GREEN);
    public Color colorSecundario = Color.DARK_GRAY;
    public Imagenes imagenes = new Imagenes();
    private PanelPiezas PiezaSeleccionada;//para el control de la pieza seleccionada 
    public ResourceBundle bundle;
    public Locale idiomaActual;
    private boolean partidaEnCurso;// para cierres o nuevas partidas
    private Partida partida; //control de la partida(turnos, movimientos...)
    private Tablero tablero; //tablero logico
    private static final String SNAP = "snapshot/partida.snapshot"; //archivo para actualizar tablero (tooltip o colores)
    public Usuario jugadorBlanco = null;
    public Usuario jugadorAzul = null;
    private PanelLateral panelIzquierdo;
    private PanelLateral panelDerecho;

    /**
     * Constructor principal de la ventana. Se cargan todos los recursos
     * necesarios para la visualización correcta de la app y la persistencia de
     * preferencias del usuario de anteriores ejecuciones.
     */
    public VentanaPrincipal() {
        initComponents();
        inicializarPreferencias();
        idiomaActual = GestorIdioma.cargarIdioma();
        guardarIdiomaActual();
        cargarTextos();
        inicializarVentana();
    }

    /**
     * Método para inicializar las propiedades de la ventana. Basicamente el
     * icono de la app y la accion de cierre.
     */
    private void inicializarVentana() {
        //el icon
        setIconImage(new ImageIcon(getClass().getResource("/img/ajedrez.png")).getImage());
        //la accion de cierre
        WindowListener exitListener = new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                accionCierre();
            }
        };
        this.addWindowListener(exitListener);
    }

    /**
     * Método que inicializa las preferencias del usuario, que son el tema y el
     * color de las casillas oscuras del tablero.
     */
    private void inicializarPreferencias() {
        // se cargan preferencias del archivo desde el gestor
        GestorPreferencias.Preferencias prefs = GestorPreferencias.cargarPreferencias();

        //se aplica el lookandFeel
        try {
            Class<?> temaClass = Class.forName(prefs.getTemaUI());
            FlatLaf tema = (FlatLaf) temaClass.getDeclaredConstructor().newInstance();
            UIManager.setLookAndFeel(tema);
            SwingUtilities.updateComponentTreeUI(this);
        } catch (Exception e) {
            e.printStackTrace();
            //por defecto ponemos el blanco como todas laas apps
            try {
                UIManager.setLookAndFeel(new FlatMacLightLaf());
                SwingUtilities.updateComponentTreeUI(this);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }    //el color de las casillas se guarda en la variable y listo
        colorSecundario = prefs.getColorCasillas();
    }

    /**
     * Método para cargar los textos de la interfaz desde el bundle dependiendo
     * del idioma actual.
     */
    private void cargarTextos() {
        // barra de menu
        menuJuego.setText(bundle.getString("menu.juego"));
        menuUsuarios.setText(bundle.getString("menu.usuarios"));
        menuIdioma.setText(bundle.getString("menu.idioma"));
        menuColor.setText(bundle.getString("menu.color"));
        menuReglas.setText(bundle.getString("menu.reglas"));

        // items
        itemNuevaPartida.setText(bundle.getString("item.nuevaPartida"));
        itemCargar.setText(bundle.getString("item.cargarPartida"));
        itemGuardar.setText(bundle.getString("item.guardarPartida"));
        itemAcercaDe.setText(bundle.getString("item.acercaDe"));
        itemSalir.setText(bundle.getString("item.salir"));
        itemGestionUsuarios.setText(bundle.getString("item.gestionUsuarios"));
        itemEstadisticas.setText(bundle.getString("item.estadisticas"));
        itemESP.setText(bundle.getString("item.espanol"));
        itemENG.setText(bundle.getString("item.ingles"));
        itemFR.setText(bundle.getString("item.frances"));
        itemGestionColor.setText(bundle.getString("item.casillas"));
        itemConsultar.setText(bundle.getString("item.consultar"));

        // titulo de la ventana
        setTitle(bundle.getString("ventanaPpal.titulo"));

        configurarIdiomaFC();
    }

    /**
     * Guarda el idioma actual en el bundle.
     */
    private void guardarIdiomaActual() {
        bundle = ResourceBundle.getBundle("i18n.strings", idiomaActual);
    }

    /////////////////////AQUI EMPIEZA EL FLUJO DE JUEGO/////////////////////////
    /**
     * Método de Josué, genera el tablero con el patrón de ajedrez, pone los
     * nombres a las casillas para identificarlas y añade los listeners.
     */
    private void generarTablero() {
        jPanelTablero.setLayout(new GridLayout(8, 8));
        jPanelTablero.setPreferredSize(new Dimension(800, 800));

        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                PanelPiezas tempPanel = new PanelPiezas();
                tempPanel.setName("casilla" + i + j);
                tempPanel.setPreferredSize(new Dimension(50, 50));

                if ((i + j) % 2 == 0) {
                    tempPanel.setBackground(Color.WHITE);
                } else {
                    tempPanel.setBackground(colorSecundario);
                }

                //le ponemos listener a todos los paneles
                tempPanel.addMouseListener(new java.awt.event.MouseAdapter() {
                    @Override
                    public void mouseClicked(java.awt.event.MouseEvent evt) {
                        panelClickado(evt);
                    }
                });

                jPanelTablero.add(tempPanel);
            }
        }

        jPanelTablero.revalidate();
        jPanelTablero.repaint();
    }

    /**
     * Inserta las piezas en sus posiciones iniciales en el tablero, tanto en la
     * interfaz como el modelo lógico. Como ya no son un jlabel no necesitan
     * listener es mucho mas sencillo con los setters de las imagenes.
     */
    private void insertarPiezas() {
        //imagenes = new Imagenes();
        tablero = partida.getTablero();

        // piezas blancas
        for (int j = 0; j < 8; j++) {
            PanelPiezas casilla = (PanelPiezas) obtenerComponentePorNombre(jPanelTablero, "casilla6" + j);
            if (casilla != null) {
                casilla.setImagenPieza(imagenes.getPeonBlanco());
                tablero.setCasilla(new Posicion(6, j), new Peon(ColorPieza.BLANCO));
                //System.out.println("Colocando peon blanco en fila 6, columna " + j); //para el debug
                casilla.setToolTipText(bundle.getString("pieza.peonBlanco"));
            }
        }

        colocarPieza("casilla70", imagenes.getTorreBlanco(), new Torre(ColorPieza.BLANCO));
        colocarPieza("casilla77", imagenes.getTorreBlanco(), new Torre(ColorPieza.BLANCO));

        colocarPieza("casilla71", imagenes.getCaballoBlanco(), new Caballo(ColorPieza.BLANCO));
        colocarPieza("casilla76", imagenes.getCaballoBlanco(), new Caballo(ColorPieza.BLANCO));

        colocarPieza("casilla72", imagenes.getAlfilBlanco(), new Alfil(ColorPieza.BLANCO));
        colocarPieza("casilla75", imagenes.getAlfilBlanco(), new Alfil(ColorPieza.BLANCO));

        colocarPieza("casilla73", imagenes.getReinaBlanco(), new Reina(ColorPieza.BLANCO));
        colocarPieza("casilla74", imagenes.getReyBlanco(), new Rey(ColorPieza.BLANCO));

        // todas las piezas azules
        for (int j = 0; j < 8; j++) {
            PanelPiezas casilla = (PanelPiezas) obtenerComponentePorNombre(jPanelTablero, "casilla1" + j);
            if (casilla != null) {
                casilla.setImagenPieza(imagenes.getPeonAzul());
                tablero.setCasilla(new Posicion(1, j), new Peon(ColorPieza.AZUL));
                casilla.setToolTipText(bundle.getString("pieza.peonAzul"));
            }
        }

        colocarPieza("casilla00", imagenes.getTorreAzul(), new Torre(ColorPieza.AZUL));
        colocarPieza("casilla07", imagenes.getTorreAzul(), new Torre(ColorPieza.AZUL));

        colocarPieza("casilla01", imagenes.getCaballoAzul(), new Caballo(ColorPieza.AZUL));
        colocarPieza("casilla06", imagenes.getCaballoAzul(), new Caballo(ColorPieza.AZUL));

        colocarPieza("casilla02", imagenes.getAlfilAzul(), new Alfil(ColorPieza.AZUL));
        colocarPieza("casilla05", imagenes.getAlfilAzul(), new Alfil(ColorPieza.AZUL));

        colocarPieza("casilla03", imagenes.getReinaAzul(), new Reina(ColorPieza.AZUL));
        colocarPieza("casilla04", imagenes.getReyAzul(), new Rey(ColorPieza.AZUL));
    }

    /**
     * Método auxiliar para colocar una pieza concreta en una casilla
     * específica.
     *
     * @param nombreCasilla Nombre de la casilla
     * @param imagen Imagen de la pieza
     * @param pieza Objeto que representa la pieza
     */
    private void colocarPieza(String nombreCasilla, ImageIcon imagen, Pieza pieza) {
        PanelPiezas casilla = (PanelPiezas) obtenerComponentePorNombre(jPanelTablero, nombreCasilla);
        if (casilla != null) {
            casilla.setImagenPieza(imagen);
            Posicion pos = obtenerPosicion(casilla);
            tablero.setCasilla(pos, pieza);
        }
        //aqui les añadimos el tooltip a las piezas
        String tipo = "pieza." + pieza.getClass().getSimpleName().toLowerCase();
        String tipoPieza = bundle.getString(tipo);
        String colorPieza = "";
        if (pieza.getColor() == ColorPieza.BLANCO) {
            colorPieza = bundle.getString("pieza.blanco");
        } else {
            colorPieza = bundle.getString("pieza.azul");
        }
        casilla.setToolTipText(tipoPieza + " - " + colorPieza);
    }

    /**
     * Calcula el destino de una pieza en un enroque
     *
     * @param origen Panel de origen de la pieza
     * @param destino Panel de destino de la pieza
     * @return Posicion final
     */
    private Posicion calcularDestinoPiezaParaEnroque(PanelPiezas origen, PanelPiezas destino) {
        Posicion posOrigen = obtenerPosicion(origen);
        Posicion posDestino = obtenerPosicion(destino);

        //se comprueba si es un movimiento de enroque, el rey se mueve 4 columnas
        if (posOrigen.getColumna() == 4 && posOrigen.getFila() == posDestino.getFila()) {
            if (posDestino.getColumna() == 7) {
                return new Posicion(posOrigen.getFila(), 6);
            }
            if (posDestino.getColumna() == 0) {
                return new Posicion(posOrigen.getFila(), 2);
            }
        }

        return posDestino;
    }

    /**
     * Método que maneja los clics en una casilla del tablero. Este método es la
     * clave de todo ya que se encarga de la interacción del usuario con el
     * juego, gestionando la selección de piezas y la validación de movimientos.
     *
     * @param evt El evento del mouse que desencadenó la acción
     *
     * @see model.Partida#moverPieza(Posicion, Posicion)
     * @see #mostrarErrorMovimiento(PanelPiezas)
     * @see #registrarCaptura(PanelPiezas, ColorPieza)
     */
    private void panelClickado(java.awt.event.MouseEvent evt) {
        PanelPiezas panelClickado = (PanelPiezas) evt.getSource();
        //System.out.println("Panel clickado: " + panelClickado.getName());

        if (PiezaSeleccionada == null) {
            //si no hay pieza seleccionada y el panel tiene imagen lo seleccionamos
            if (panelClickado.getImagenPieza() != null) {
                // hay que ver si la pieza es del color del turno actual
                if (esPiezaDelTurnoActual(panelClickado)) {
                    //System.out.println("Seleccionando pieza en: " + panelClickado.getName());
                    PiezaSeleccionada = panelClickado;
                    panelClickado.setBorder(BORDE_SELECCION);
                    panelClickado.repaint();
                } else {
                    // mostrar error si se selecciona pieza del turno incorrecto
                    mostrarErrorMovimiento(panelClickado);
                }
            }
        } else {
            // si se hace clic en la misma pieza deseleccionar
            //System.out.println("Intentando mover desde " + PiezaSeleccionada.getName() + " hasta " + panelClickado.getName());
            if (PiezaSeleccionada == panelClickado) {
                PiezaSeleccionada.setBorder(null);
                PiezaSeleccionada.repaint();
                PiezaSeleccionada = null;
                return;
            }
            //si es distinta intentar realizar el movimiento
            if (PiezaSeleccionada != panelClickado) {
                Posicion origen = obtenerPosicion(PiezaSeleccionada);
                Posicion destino = calcularDestinoPiezaParaEnroque(PiezaSeleccionada, panelClickado);

                Pieza pieza = tablero.getCasilla(origen);

                // validacion y en tal caso ejecucion del movimiento
                if (partida.moverPieza(origen, destino)) {
                    //System.out.println("Movimiento valido");

                    //solo registrar captura si no es un movimiento de enroque
                    boolean esEnroque = pieza instanceof Rey && Math.abs(destino.getColumna() - origen.getColumna()) == 2;
                    if (!esEnroque && panelClickado.getImagenPieza() != null) {
                        ColorPieza colorCapturado = obtenerColorPieza(panelClickado.getImagenPieza());
                        registrarCaptura(panelClickado, colorCapturado);
                    }

                    ImageIcon imagenAMover = PiezaSeleccionada.getImagenPieza();
                    String tooltipAMover = PiezaSeleccionada.getToolTipText();
                    PiezaSeleccionada.setImagenPieza(null);
                    PiezaSeleccionada.setToolTipText(null);

                    // obtener el panel de destino
                    PanelPiezas panelDestino = (PanelPiezas) obtenerComponentePorNombre(
                            jPanelTablero,
                            "casilla" + destino.getFila() + destino.getColumna()
                    );
                    panelDestino.setImagenPieza(imagenAMover);
                    panelDestino.setToolTipText(tooltipAMover);

                    // si es enroque se mueve tambn la torre
                    if (esEnroque) {
                        //enroque largo o corto
                        boolean enroqueLargo = destino.getColumna() < origen.getColumna();
                        int colTorreOrigen = enroqueLargo ? 0 : 7;
                        int colTorreDestino = enroqueLargo ? 3 : 5;

                        PanelPiezas panelTorreOrigen = (PanelPiezas) obtenerComponentePorNombre(
                                jPanelTablero,
                                "casilla" + origen.getFila() + colTorreOrigen
                        );
                        PanelPiezas panelTorreDestino = (PanelPiezas) obtenerComponentePorNombre(
                                jPanelTablero,
                                "casilla" + origen.getFila() + colTorreDestino
                        );

                        if (panelTorreOrigen != null && panelTorreDestino != null) {
                            ImageIcon imagenTorre = panelTorreOrigen.getImagenPieza();
                            String tooltipTorre = panelTorreOrigen.getToolTipText();
                            panelTorreOrigen.setImagenPieza(null);
                            panelTorreOrigen.setToolTipText(null);
                            panelTorreDestino.setImagenPieza(imagenTorre);
                            panelTorreDestino.setToolTipText(tooltipTorre);
                        }
                    }

                    // limpiamos
                    PiezaSeleccionada.setBorder(null);
                    PiezaSeleccionada.repaint();
                    if (esEnroque) {
                        jPanelTablero.repaint();
                    }
                    PiezaSeleccionada = null;

                    // si es jaque
                    if (partida.estaEnJaque()) {
                        if (partida.estaTerminada()) {
                            //si esta terminada es mate
                            ColorPieza ganador;

                            if (partida.getTurnoActual() == ColorPieza.BLANCO) {
                                ganador = ColorPieza.AZUL;
                            } else {
                                ganador = ColorPieza.BLANCO;
                            }

                            partida.setGanador(ganador);

                            String mensajeVictoria = bundle.getString("info.jaqueMate") + " ";
                            if (ganador == ColorPieza.BLANCO) {
                                mensajeVictoria += bundle.getString("pieza.blanco");
                            } else {
                                mensajeVictoria += bundle.getString("pieza.azul");
                            }
                            mensajeVictoria += " " + bundle.getString("info.victoria");

                            // dialogo de mate
                            JOptionPane.showMessageDialog(this,
                                    mensajeVictoria,
                                    bundle.getString("info.finPartida"),
                                    JOptionPane.INFORMATION_MESSAGE,
                                    imagenes.getIconoMate());

                            // dialogo de victoria
                            String nombreGanador;

                            if (ganador == ColorPieza.BLANCO) {
                                nombreGanador = jugadorBlanco.getNombre();
                            } else {
                                nombreGanador = jugadorAzul.getNombre();
                            }

                            JOptionPane.showMessageDialog(
                                    this,
                                    nombreGanador + " " + bundle.getString("info.victoria"),
                                    bundle.getString("titulo.victoria"),
                                    JOptionPane.INFORMATION_MESSAGE,
                                    imagenes.getIconoVictoria()
                            );

                            //actualizar y limpiar
                            GestorUsuarios.actualizarUsuario(jugadorBlanco);
                            GestorUsuarios.actualizarUsuario(jugadorAzul);
                            limpiarTablero();
                            partidaEnCurso = false;

                            // mostrar las estadisticas
                            DialogoEstadisticas dialogoEstadisticas = new DialogoEstadisticas(this, true);
                            dialogoEstadisticas.actualizarEstadisticas();
                            dialogoEstadisticas.setVisible(true);
                        } else {
                            //solo jaque
                            JOptionPane.showMessageDialog(this,
                                    bundle.getString("info.jaque"),
                                    bundle.getString("info.aviso"),
                                    JOptionPane.INFORMATION_MESSAGE,
                                    imagenes.getIconoJaque());
                        }

                    } else if (partida.estaTerminada()) {
                        // si la partida termina pero no fue por  mate, entonces es tablas
                        JOptionPane.showMessageDialog(this,
                                bundle.getString("info.tablas"),
                                bundle.getString("info.finPartida"),
                                JOptionPane.INFORMATION_MESSAGE,
                                imagenes.getTablas());

                        GestorUsuarios.actualizarUsuario(jugadorBlanco);
                        GestorUsuarios.actualizarUsuario(jugadorAzul);

                        limpiarTablero();
                        partidaEnCurso = false;

                        DialogoEstadisticas dialogoEstadisticas = new DialogoEstadisticas(this, true);
                        dialogoEstadisticas.actualizarEstadisticas();
                        dialogoEstadisticas.setVisible(true);
                    }
                } else {
                    mostrarErrorMovimiento(panelClickado);
                    // no deseleccionar la pieza para permitir intentar otro movimiento
                }
            }
        }
    }

    /**
     * Método que sirve para poner un borde rojo durante medio segundo cuando se
     * hace click en un panel que no sirve en ese momento.
     *
     * @param panel Panel donde se mostrara el error con el borde
     */
    private void mostrarErrorMovimiento(PanelPiezas panel) {
        // guardamos el borde original para restaurarlo
        Border bordeOriginal = panel.getBorder();

        //el borde rojo
        panel.setBorder(BORDE_ERROR);
        panel.repaint();

        //timer para quitar el borde después de 500ms
        Timer timer = new Timer(500, (e) -> {
            panel.setBorder(bordeOriginal);
            panel.repaint();
        });
        timer.setRepeats(false);
        timer.start();
    }

    /**
     * Método que sirve para añadir una pieza capturada en el panel lateral
     * correspondiente.
     *
     * @param piezaCapturada panelPieza que contiene la pieza capturada
     * @param colorCapturado Color de la pieza capturada
     */
    public void registrarCaptura(PanelPiezas piezaCapturada, ColorPieza colorCapturado) {
        if (colorCapturado == ColorPieza.BLANCO) {
            panelDerecho.añadirPiezaCapturada(piezaCapturada);
        } else {
            panelIzquierdo.añadirPiezaCapturada(piezaCapturada);
        }
    }

    /////////////PRINCIPALES METODOS AUXILIARES PARA MOVIMIENTOS////////////////
    /**
     * Método auxiliar que determina el color de una pieza basándose en su
     * imagen. Este método es clave para identificar el color de las piezas
     * capturadas.
     *
     * @param imagen ImageIcon de la pieza a analizar
     * @return ColorPieza.BLANCO si es una pieza blanca, ColorPieza.AZUL en caso
     * contrario
     */
    private ColorPieza obtenerColorPieza(ImageIcon imagen) {
        // comprobamos si la imagen coincide con alguna pieza blanca
        if (imagen.equals(imagenes.getPeonBlanco())
                || imagen.equals(imagenes.getTorreBlanco())
                || imagen.equals(imagenes.getCaballoBlanco())
                || imagen.equals(imagenes.getAlfilBlanco())
                || imagen.equals(imagenes.getReyBlanco())
                || imagen.equals(imagenes.getReinaBlanco())) {
            return ColorPieza.BLANCO;
        }
        //sino azul
        return ColorPieza.AZUL;
    }

    /**
     * Metodo auxiliar que recibe la posición lógica en el tablero
     * correspondiente a un panelPieza y la convierte en coordenadas para el
     * modelo lógico.
     *
     * @param panel PanelPiezas del que se quiere obtener la posición
     * @return Posicion correspondiente en el modelo lógico del tablero
     */
    private Posicion obtenerPosicion(PanelPiezas panel) {
        String nombre = panel.getName();
        int filaVisual = Character.getNumericValue(nombre.charAt(7));
        int columna = Character.getNumericValue(nombre.charAt(8));
        return new Posicion(filaVisual, columna);
    }

    /**
     * Método auxiliar para verificar si una pieza pertenece al jugador que
     * tiene el turno actual, clave para la validación de movimientos y el
     * control de turnos.
     *
     * @param panel PanelPiezas que contiene la pieza a verificar
     * @return true si la pieza pertenece al jugador del turno actual, false en
     * caso contrario
     */
    private boolean esPiezaDelTurnoActual(PanelPiezas panel) {
        ImageIcon imagen = panel.getImagenPieza();
        if (imagen == null) {
            return false;
        }

        boolean esAzul = imagen.equals(imagenes.getPeonAzul())
                || imagen.equals(imagenes.getTorreAzul())
                || imagen.equals(imagenes.getCaballoAzul())
                || imagen.equals(imagenes.getAlfilAzul())
                || imagen.equals(imagenes.getReyAzul())
                || imagen.equals(imagenes.getReinaAzul());

        return (partida.getTurnoActual() == ColorPieza.AZUL && esAzul) || (partida.getTurnoActual() == ColorPieza.BLANCO && !esAzul);
    }

    /**
     * Busca un componente concreto pasado como string dentro de un contenedor
     * recorriendo recursivamente todos los componentes anidados.
     *
     * @param contenedor Contenedor donde buscar
     * @param nombre Nombre del componente a buscar
     * @return Component encontrado o null si no se encuentra
     */
    public Component obtenerComponentePorNombre(Container contenedor, String nombre) {
        for (Component componente : contenedor.getComponents()) {
            if (componente instanceof Container) {
                Component resultado = obtenerComponentePorNombre((Container) componente, nombre);
                if (resultado != null) {
                    return resultado;
                }
            }
            if (nombre.equals(componente.getName())) {
                return componente;
            }
        }
        return null;
    }

    /**
     * Método para limpiar el tablero y los paneles laterales para una nueva
     * partida o para cargar una partida guardada.
     */
    private void limpiarTablero() {
        jPanelTablero.removeAll();
        jPanelTablero.revalidate();
        jPanelTablero.repaint();

        if (panelIzquierdo != null) {
            panelIzquierdo.limpiarPiezasCapturadas();
            getContentPane().remove(panelIzquierdo);
            panelIzquierdo = null;
        }
        if (panelDerecho != null) {
            panelDerecho.limpiarPiezasCapturadas();
            getContentPane().remove(panelDerecho);
            panelDerecho = null;
        }

        jugadorBlanco = null;
        jugadorAzul = null;

        revalidate();
        repaint();
    }

    //////////////////METODOS DE GESTION GENERALES DE LA APP////////////////////
    /**
     * Método para configurar los FileChooser con los textos
     * internacionalizados. Actualiza todas las etiquetas y mensajes del
     * selector de archivos según el idioma actual de la aplicación.
     */
    public void configurarIdiomaFC() {
        UIManager.put("FileChooser.openDialogTitleText", bundle.getString("item.cargarPartida"));
        UIManager.put("FileChooser.saveDialogTitleText", bundle.getString("item.guardarPartida"));
        UIManager.put("FileChooser.cancelButtonText", bundle.getString("info.cancelar"));
        UIManager.put("FileChooser.acceptAllFileFilterText", bundle.getString("archivos.todos"));
        UIManager.put("FileChooser.filesOfTypeLabelText", bundle.getString("archivos.tipo"));
        UIManager.put("FileChooser.fileNameLabelText", bundle.getString("archivos.nombre"));
        UIManager.put("FileChooser.openButtonText", bundle.getString("item.cargarPartida"));
        UIManager.put("FileChooser.saveButtonText", bundle.getString("item.guardarPartida"));
        UIManager.put("FileChooser.directoryOpenButtonText", bundle.getString("archivos.carpeta"));
        UIManager.put("FileChooser.directoryOpenTitleText", bundle.getString("archivos.carpeta"));
        UIManager.put("FileChooser.directoryDescriptionText", bundle.getString("archivos.dir"));
        UIManager.put("FileChooser.fileDescriptionText", bundle.getString("archivos.archivo"));
        UIManager.put("FileChooser.lookInLabelText", bundle.getString("archivos.buscarEn"));
        UIManager.put("FileChooser.upFolderToolTipText", bundle.getString("archivos.subirCarpeta"));
        UIManager.put("FileChooser.homeFolderToolTipText", bundle.getString("archivos.carpetaInicio"));
        UIManager.put("FileChooser.newFolderToolTipText", bundle.getString("archivos.nuevaCarpeta"));
        UIManager.put("FileChooser.newFolderButtonText", bundle.getString("archivos.nuevaCarpeta"));
        UIManager.put("FileChooser.listViewButtonToolTipText", bundle.getString("archivos.vistaLista"));
        UIManager.put("FileChooser.detailsViewButtonToolTipText", bundle.getString("archivos.vistaDetalles"));
        UIManager.put("FileChooser.fileNameHeaderText", bundle.getString("archivos.nombreArchivo"));
        UIManager.put("FileChooser.fileSizeHeaderText", bundle.getString("archivos.tamañoArchivo"));
        UIManager.put("FileChooser.fileDateHeaderText", bundle.getString("archivos.fechaModificacion"));
        UIManager.put("FileChooser.saveInLabelText", bundle.getString("archivos.guardarEn"));
        UIManager.put("FileChooser.fileTypeLabelText", bundle.getString("archivos.tipoArchivo"));
        UIManager.put("FileChooser.folderNameLabelText", bundle.getString("archivos.nombreCarpeta"));
        UIManager.put("OptionPane.okButtonText", bundle.getString("info.ok"));
    }

    /**
     * Método de manejo de cierre de la aplicación. Verifica si hay una partida
     * en curso y ofrece opciones para guardar antes de cerrar. También guarda
     * las preferencias de idioma.
     */
    public void accionCierre() {
        if (partidaEnCurso) {
            Icon icon = imagenes.getAviso();
            Object[] opciones = {bundle.getString("info.confirmar"), bundle.getString("item.guardarPartida"), bundle.getString("info.cancelar")};
            int opcion = JOptionPane.showOptionDialog(
                    this,
                    bundle.getString("confirmacion.cerrarapp"),
                    bundle.getString("item.salir"),
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.PLAIN_MESSAGE,
                    icon,
                    opciones,
                    opciones[2]
            );

            if (opcion == 2) {
                return;
            } else if (opcion == 1) {
                guardarPartida();
            }
            GestorIdioma.guardarIdioma(idiomaActual);
            this.dispose();
        } else {
            GestorIdioma.guardarIdioma(idiomaActual);
            this.dispose();
        }
    }

    /**
     * Método de guardado para la partida actual. Con un FileChooser el usuario
     * puede seleccionar la ubicación y nombre del archivo de guardado. El
     * archivo se guarda con la extensión personalizada .chess.
     */
    private void guardarPartida() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle(bundle.getString("guardar.titulo"));
        fileChooser.setApproveButtonText("GUARDAR");
        fileChooser.setMultiSelectionEnabled(false);
        fileChooser.setFileFilter(new FileNameExtensionFilter(bundle.getString("archivos.filtro"), "chess"));
        Icon icon = imagenes.getInfo1();
        Icon icon2 = imagenes.getAviso2();

        int seleccion = fileChooser.showSaveDialog(this);

        if (seleccion == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            //le ponemos la extenxion personalizada .chess
            if (!file.getName().toLowerCase().endsWith(".chess")) {
                file = new File(file.getAbsolutePath() + ".chess");
            }

            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
                //guradar el estado actual de la partida
                oos.writeObject(partida);
                JOptionPane.showMessageDialog(this,
                        bundle.getString("guardar.exito"),
                        bundle.getString("guardar.titulo"),
                        JOptionPane.INFORMATION_MESSAGE,
                        icon);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        bundle.getString("guardar.error"),
                        bundle.getString("error.titulo"),
                        JOptionPane.ERROR_MESSAGE,
                        icon2);
            }
        }
    }

    /**
     * Método para cargar una partida desde un archivo previamente guardado.
     * Abre un FileChooser que permite al usuario seleccionar el archivo de
     * partida a cargar. Solo acepta archivos de la app. (.chess)
     */
    private void cargarPartida() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setMultiSelectionEnabled(false);
        fileChooser.setDialogTitle(bundle.getString("cargar.titulo"));
        fileChooser.setFileFilter(new FileNameExtensionFilter(bundle.getString("archivos.filtro"), "chess"));
        Icon icon = imagenes.getInfo2();
        Icon icon2 = imagenes.getAviso2();

        int seleccion = fileChooser.showOpenDialog(this);

        if (seleccion == JFileChooser.APPROVE_OPTION) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fileChooser.getSelectedFile()))) {
                //limpiamos antes
                limpiarTablero();

                //cargargamos la partida
                partida = (Partida) ois.readObject();
                jugadorBlanco = partida.getJugadorBlanco();
                jugadorAzul = partida.getJugadorAzul();
                tablero = partida.getTablero();

                // restauramos dimensiones
                this.setSize(new Dimension(1200, 700));
                this.setLocationRelativeTo(null);
                jPanelTablero.setPreferredSize(new Dimension(600, 600));

                //restauramos el tablero y tal
                generarTablero();
                inicializarPanelesLaterales();
                actualizarTableroVisual();

                partidaEnCurso = true;

                JOptionPane.showMessageDialog(this,
                        bundle.getString("cargar.exito"),
                        bundle.getString("cargar.titulo"),
                        JOptionPane.INFORMATION_MESSAGE, icon);

            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        bundle.getString("cargar.error"),
                        bundle.getString("error.titulo"),
                        JOptionPane.ERROR_MESSAGE, icon2);
            }
        }
    }

    /**
     * Método de guardado silencioso del estado actual de la partida.Basicamente
     * hace un snapshot para restaurar el estado después de cambios en la
     * interfaz.
     */
    private void guardarSigiloso() {
        File archivo = new File(SNAP);

        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(archivo))) {
            oos.writeObject(partida);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Método de carga sigilosa. Restaura el estado del juego después de cambios
     * en la interfaz.
     */
    private void cargarSigiloso() {
        File archivo = new File(SNAP);
        if (archivo.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(archivo))) {
                limpiarTablero();

                partida = (Partida) ois.readObject();
                jugadorBlanco = partida.getJugadorBlanco();
                jugadorAzul = partida.getJugadorAzul();
                tablero = partida.getTablero();

                this.setSize(new Dimension(1200, 700));
                this.setLocationRelativeTo(null);
                jPanelTablero.setPreferredSize(new Dimension(600, 600));

                generarTablero();
                inicializarPanelesLaterales();
                actualizarTableroVisual();

                partidaEnCurso = true;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Método que actualiza la interfaz, se utiliza después de cambios que
     * requieren una actualización del estado visual como el idioma o los
     * colores. Es un guardar cargar instantaneo.
     */
    private void actualizarEstado() {
        guardarSigiloso();
        cargarSigiloso();

        //para los paneles laterales
        if (panelIzquierdo != null) {
            panelIzquierdo.actualizarTextos(bundle);
        }
        if (panelDerecho != null) {
            panelDerecho.actualizarTextos(bundle);
        }
    }

    /**
     * Metodo que actualiza el tablero y las piezas capturadas. Recorre el
     * tablero completo, actualiza la posición de cada pieza y reconstruye los
     * paneles de piezas capturadas.
     */
    private void actualizarTableroVisual() {
        // primero limpiamos los paneles laterales por si quedan piezas de otra partida
        if (panelIzquierdo != null) {
            panelIzquierdo.limpiarPiezasCapturadas();
        }
        if (panelDerecho != null) {
            panelDerecho.limpiarPiezasCapturadas();
        }

        // contadores
        int peonesBlancosVivos = 0;
        int peonesAzulesVivos = 0;
        int torresBlancasVivas = 0;
        int torresAzulesVivas = 0;
        int caballosBlancosVivos = 0;
        int caballosAzulesVivos = 0;
        int alfilesBlancosVivos = 0;
        int alfilesAzulesVivos = 0;
        int reinasBlancasVivas = 0;
        int reinasAzulesVivas = 0;

        //actualizar el tablero visual y contar piezas existentes
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                Posicion pos = new Posicion(i, j);
                Pieza pieza = partida.getTablero().getCasilla(pos);

                PanelPiezas panel = (PanelPiezas) obtenerComponentePorNombre(jPanelTablero, "casilla" + i + j);
                if (panel != null) {
                    if (pieza != null) {
                        //panel con la pieza
                        panel.setImagenPieza(obtenerImagenPieza(pieza));
                        actualizarTooltip(panel, pieza);

                        //sumar al contador la pieza correspondient
                        if (pieza.getColor() == ColorPieza.BLANCO) {
                            if (pieza instanceof Peon) {
                                peonesBlancosVivos++;
                            } else if (pieza instanceof Torre) {
                                torresBlancasVivas++;
                            } else if (pieza instanceof Caballo) {
                                caballosBlancosVivos++;
                            } else if (pieza instanceof Alfil) {
                                alfilesBlancosVivos++;
                            } else if (pieza instanceof Reina) {
                                reinasBlancasVivas++;
                            }
                        } else {
                            if (pieza instanceof Peon) {
                                peonesAzulesVivos++;
                            } else if (pieza instanceof Torre) {
                                torresAzulesVivas++;
                            } else if (pieza instanceof Caballo) {
                                caballosAzulesVivos++;
                            } else if (pieza instanceof Alfil) {
                                alfilesAzulesVivos++;
                            } else if (pieza instanceof Reina) {
                                reinasAzulesVivas++;
                            }
                        }
                    } else {
                        // limpiar el que queda vacio
                        panel.setImagenPieza(null);
                        panel.setToolTipText(null);
                    }
                }
            }
        }

        //calcular (num original - num contador) y añadir piezas capturadas con el metodo
        añadirPiezasCapturadas(ColorPieza.BLANCO,
                8 - peonesBlancosVivos,
                2 - torresBlancasVivas,
                2 - caballosBlancosVivos,
                2 - alfilesBlancosVivos,
                1 - reinasBlancasVivas);

        añadirPiezasCapturadas(ColorPieza.AZUL,
                8 - peonesAzulesVivos,
                2 - torresAzulesVivas,
                2 - caballosAzulesVivos,
                2 - alfilesAzulesVivos,
                1 - reinasAzulesVivas);

        jPanelTablero.revalidate();
        jPanelTablero.repaint();
    }

    /**
     * Método auxiliar para cuando se carga una partida, calcula y añade las
     * piezas capturadas para un color pasado como parametro. Compara el número
     * total de piezas que debería haber con las que hay actualmente en el
     * tablero para determinar cuántas han sido capturadas.
     *
     * @param color Color de las piezas capturadas a añadir
     * @param peones Número de peones capturados
     * @param torres Número de torres capturadas
     * @param caballos Número de caballos capturados
     * @param alfiles Número de alfiles capturados
     * @param reinas Número de reinas capturadas
     */
    private void añadirPiezasCapturadas(ColorPieza color, int peones, int torres, int caballos, int alfiles, int reinas) {
        if (color == ColorPieza.BLANCO) {
            for (int i = 0; i < peones && peones > 0; i++) {
                añadirPiezaCapturada(imagenes.getPeonBlanco(), color);
            }
            for (int i = 0; i < torres && torres > 0; i++) {
                añadirPiezaCapturada(imagenes.getTorreBlanco(), color);
            }
            for (int i = 0; i < caballos && caballos > 0; i++) {
                añadirPiezaCapturada(imagenes.getCaballoBlanco(), color);
            }
            for (int i = 0; i < alfiles && alfiles > 0; i++) {
                añadirPiezaCapturada(imagenes.getAlfilBlanco(), color);
            }
            if (reinas > 0) {
                añadirPiezaCapturada(imagenes.getReinaBlanco(), color);
            }
        } else {
            for (int i = 0; i < peones && peones > 0; i++) {
                añadirPiezaCapturada(imagenes.getPeonAzul(), color);
            }
            for (int i = 0; i < torres && torres > 0; i++) {
                añadirPiezaCapturada(imagenes.getTorreAzul(), color);
            }
            for (int i = 0; i < caballos && caballos > 0; i++) {
                añadirPiezaCapturada(imagenes.getCaballoAzul(), color);
            }
            for (int i = 0; i < alfiles && alfiles > 0; i++) {
                añadirPiezaCapturada(imagenes.getAlfilAzul(), color);
            }
            if (reinas > 0) {
                añadirPiezaCapturada(imagenes.getReinaAzul(), color);
            }
        }
    }

    /**
     * Sirve para añadir una pieza comida al panel de capturas correspondiente.
     *
     * @param imagen Imagen de la pieza capturada
     * @param color Color de la pieza para determinar en qué panel se mostrará
     */
    private void añadirPiezaCapturada(ImageIcon imagen, ColorPieza color) {
        PanelPiezas piezaCapturada = new PanelPiezas();
        piezaCapturada.setImagenPieza(imagen);
        if (color == ColorPieza.BLANCO) {
            panelDerecho.añadirPiezaCapturada(piezaCapturada);
        } else {
            panelIzquierdo.añadirPiezaCapturada(piezaCapturada);
        }
    }

    /**
     * Metodo para actualizar el tooltip de una casilla-pieza.
     *
     * @param panel Panel cuyo tooltip se actualizará
     * @param pieza Pieza que ocupa la casilla
     */
    private void actualizarTooltip(PanelPiezas panel, Pieza pieza) {
        String tipo = "pieza." + pieza.getClass().getSimpleName().toLowerCase();
        String tipoPieza = bundle.getString(tipo);
        String colorPieza;
        if (pieza.getColor() == ColorPieza.BLANCO) {
            colorPieza = bundle.getString("pieza.blanco");
        } else {
            colorPieza = bundle.getString("pieza.azul");
        }
        panel.setToolTipText(tipoPieza + " - " + colorPieza);
    }

    /**
     * Metodo que devulve la imagen correspondiente a una pieza pasada como
     * parametro. Para las capturas.
     *
     * @param pieza Pieza de la que se quiere obtener la imagen
     * @return ImageIcon correspondiente a la pieza, o null si no se encuentra
     */
    private ImageIcon obtenerImagenPieza(Pieza pieza) {
        if (pieza.getColor() == ColorPieza.BLANCO) {
            if (pieza instanceof Peon) {
                return imagenes.getPeonBlanco();
            }
            if (pieza instanceof Torre) {
                return imagenes.getTorreBlanco();
            }
            if (pieza instanceof Caballo) {
                return imagenes.getCaballoBlanco();
            }
            if (pieza instanceof Alfil) {
                return imagenes.getAlfilBlanco();
            }
            if (pieza instanceof Reina) {
                return imagenes.getReinaBlanco();
            }
            if (pieza instanceof Rey) {
                return imagenes.getReyBlanco();
            }
        } else {
            if (pieza instanceof Peon) {
                return imagenes.getPeonAzul();
            }
            if (pieza instanceof Torre) {
                return imagenes.getTorreAzul();
            }
            if (pieza instanceof Caballo) {
                return imagenes.getCaballoAzul();
            }
            if (pieza instanceof Alfil) {
                return imagenes.getAlfilAzul();
            }
            if (pieza instanceof Reina) {
                return imagenes.getReinaAzul();
            }
            if (pieza instanceof Rey) {
                return imagenes.getReyAzul();
            }
        }
        return null;
    }

    /**
     * Confirma si se puede iniciar una nueva partida. Si hay una partida en
     * curso, solicita confirmación al usuario y ofrece la opción de guardar la
     * partida actual.
     *
     * @return true si se puede iniciar una nueva partida, false si se cancela
     */
    private boolean confirmarNuevaPartida() {
        if (!partidaEnCurso) {
            return true;
        }

        Icon icon = imagenes.getAviso();
        Object[] opciones = {
            bundle.getString("info.confirmar"),
            bundle.getString("item.guardarPartida"),
            bundle.getString("info.cancelar")
        };

        int opcion = JOptionPane.showOptionDialog(
                this,
                bundle.getString("confirmacion.texto"),
                bundle.getString("item.nuevaPartida"),
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                icon,
                opciones,
                opciones[2]
        );

        switch (opcion) {
            case 0: //confirma
                limpiarTablero();
                return true;
            case 1: //gurdar
                guardarPartida();
                limpiarTablero();
                return true;
            default: //cerramos
                return false;
        }
    }

    /**
     * Método que inicia el proceso de creación de una partida.
     */
    private void iniciarNuevaPartida() {
        reiniciarJugadores();
        if (seleccionarJugadores()) {
            iniciarPartida();
        }
    }

    /**
     * Método para reiniciar las referencias de los jugadores.
     */
    private void reiniciarJugadores() {
        jugadorBlanco = null;
        jugadorAzul = null;
    }

    /**
     * Método para la selección de jugadores.
     *
     * @return true si se seleccionaron ambos jugadores correctamente, false en
     * caso contrario
     */
    private boolean seleccionarJugadores() {
        jugadorBlanco = seleccionarJugador("blanco");
        if (jugadorBlanco == null) {
            return false;
        }

        jugadorAzul = seleccionarJugador("azul");
        return jugadorAzul != null;
    }

    /**
     * Muestra el diálogo de selección para el jugador del color pasado como
     * param.
     *
     * @param color Color de las piezas para el jugador ("blanco" o "azul")
     * @return Usuario seleccionado o null si se cancela la selección
     */
    private Usuario seleccionarJugador(String color) {
        DialogoSeleccionJugadores dialogo = new DialogoSeleccionJugadores(this, true);
        dialogo.setVisible(true);
        return dialogo.getJugadorSeleccionado();
    }

    /**
     * Método para iniciar una nueva partida.
     */
    private void iniciarPartida() {
        configurarVentanaPartida();
        inicializarTableroYPiezas(jugadorBlanco, jugadorAzul);
        inicializarPanelesLaterales();
        partidaEnCurso = true;
    }

    /**
     * Método que configura los paneles que muestran las piezas capturadas y
     * contienen el user y el check de tablas.
     */
    private void inicializarPanelesLaterales() {
        //limpiamos cualquier panel lateral existente
        if (panelIzquierdo != null) {
            getContentPane().remove(panelIzquierdo);
        }
        if (panelDerecho != null) {
            getContentPane().remove(panelDerecho);
        }

        //nuevos paneles pasando el ResourceBundle(importante)
        panelIzquierdo = new PanelLateral(jugadorBlanco, ColorPieza.BLANCO, bundle, this);
        panelDerecho = new PanelLateral(jugadorAzul, ColorPieza.AZUL, bundle, this);

        getContentPane().setLayout(new BorderLayout(10, 10));

        // se añaden al container y los colocamos en su sitio
        getContentPane().add(panelIzquierdo, BorderLayout.WEST);
        getContentPane().add(jPanelTablero, BorderLayout.CENTER);
        getContentPane().add(panelDerecho, BorderLayout.EAST);

        revalidate();
        repaint();
    }

    /**
     * Método que configura el tamaño y la disposición de la ventana principal
     * ajustando las dimensiones de la ventana y los paneles laterales.
     */
    private void configurarVentanaPartida() {
        this.setSize(new Dimension(1200, 700));
        this.setLocationRelativeTo(null);

        if (panelIzquierdo != null) {
            panelIzquierdo.setPreferredSize(new Dimension(100, 0));
        }
        if (panelDerecho != null) {
            panelDerecho.setPreferredSize(new Dimension(100, 0));
        }
    }

    /**
     * Método para inicializar el tablero y las piezas para una nueva partida
     * con los jugadores seleccionados. Crea una nueva instancia de Partida con
     * los jugadores pasados como param.
     *
     * @param jugadorBlanco Usuario que jugará blancas
     * @param jugadorAzul Usuario que jugará con azules
     */
    private void inicializarTableroYPiezas(Usuario jugadorBlanco, Usuario jugadorAzul) {
        partida = new Partida(jugadorBlanco, jugadorAzul);
        generarTablero();
        imagenes = new Imagenes();
        insertarPiezas();
    }

    /**
     * Verifica si ambos jugadores han acordado tablas marcando su checkbox.
     *
     * @param colorJugador Color del jugador que realiza la oferta
     * @return true si ambos jugadores han acordado tablas, false en caso
     * contrario
     */
    public boolean verificarAcuerdoTablas(ColorPieza colorJugador) {
        if (colorJugador == ColorPieza.BLANCO) {
            return panelDerecho != null && panelDerecho.isOfertaTablas();
        } else {
            return panelIzquierdo != null && panelIzquierdo.isOfertaTablas();
        }
    }

    /**
     * Resetea las ofertas de tablas de ambos jugadores llamando al metodo que
     * quita el check a los checkboxes de tablas.
     */
    public void resetearOfertasTablas() {
        if (panelIzquierdo != null) {
            panelIzquierdo.resetearOfertaTablas();
        }
        if (panelDerecho != null) {
            panelDerecho.resetearOfertaTablas();
        }
    }

    /**
     * Finaliza la partida en curso en tablas. Actualizando las estadísticas de
     * ambos jugadores y reseteando tablero.
     */
    public void finalizarPartidaEnTablas() {
        if (partida != null && !partida.estaTerminada()) {
            partida.setPartidaTerminada(true);
            // No establecemos ganador, ya que es tablas
            partida.finalizarPartida();

            // Mostrar mensaje de tablas
            JOptionPane.showMessageDialog(this,
                    bundle.getString("info.tablas"),
                    bundle.getString("info.finPartida"),
                    JOptionPane.INFORMATION_MESSAGE,
                    imagenes.getTablas());

            GestorUsuarios.actualizarUsuario(jugadorBlanco);
            GestorUsuarios.actualizarUsuario(jugadorAzul);

            // Limpiar el tablero
            limpiarTablero();
            partidaEnCurso = false;

            // Mostrar las estadísticas
            DialogoEstadisticas dialogoEstadisticas = new DialogoEstadisticas(this, true);
            dialogoEstadisticas.setVisible(true);
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanelTablero = new javax.swing.JPanel();
        menuPrincipal = new javax.swing.JMenuBar();
        menuJuego = new javax.swing.JMenu();
        itemNuevaPartida = new javax.swing.JMenuItem();
        itemCargar = new javax.swing.JMenuItem();
        itemGuardar = new javax.swing.JMenuItem();
        itemAcercaDe = new javax.swing.JMenuItem();
        itemSalir = new javax.swing.JMenuItem();
        menuUsuarios = new javax.swing.JMenu();
        itemGestionUsuarios = new javax.swing.JMenuItem();
        itemEstadisticas = new javax.swing.JMenuItem();
        menuIdioma = new javax.swing.JMenu();
        itemESP = new javax.swing.JMenuItem();
        itemENG = new javax.swing.JMenuItem();
        itemFR = new javax.swing.JMenuItem();
        menuColor = new javax.swing.JMenu();
        itemGestionColor = new javax.swing.JMenuItem();
        menuReglas = new javax.swing.JMenu();
        itemConsultar = new javax.swing.JMenuItem();

        setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        setTitle("Ajedrez");
        setIconImages(getIconImages());
        getContentPane().setLayout(new javax.swing.BoxLayout(getContentPane(), javax.swing.BoxLayout.LINE_AXIS));

        javax.swing.GroupLayout jPanelTableroLayout = new javax.swing.GroupLayout(jPanelTablero);
        jPanelTablero.setLayout(jPanelTableroLayout);
        jPanelTableroLayout.setHorizontalGroup(
            jPanelTableroLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 595, Short.MAX_VALUE)
        );
        jPanelTableroLayout.setVerticalGroup(
            jPanelTableroLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 383, Short.MAX_VALUE)
        );

        getContentPane().add(jPanelTablero);

        menuJuego.setText("Juego");

        itemNuevaPartida.setText("Nueva Partida");
        itemNuevaPartida.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                itemNuevaPartidaActionPerformed(evt);
            }
        });
        menuJuego.add(itemNuevaPartida);

        itemCargar.setText("Cargar Partida");
        itemCargar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                itemCargarActionPerformed(evt);
            }
        });
        menuJuego.add(itemCargar);

        itemGuardar.setText("Guardar Partida");
        itemGuardar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                itemGuardarActionPerformed(evt);
            }
        });
        menuJuego.add(itemGuardar);

        itemAcercaDe.setText("Acerca de");
        itemAcercaDe.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                itemAcercaDeActionPerformed(evt);
            }
        });
        menuJuego.add(itemAcercaDe);

        itemSalir.setText("Salir");
        itemSalir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                itemSalirActionPerformed(evt);
            }
        });
        menuJuego.add(itemSalir);

        menuPrincipal.add(menuJuego);

        menuUsuarios.setText("Usuarios");

        itemGestionUsuarios.setText("Gestión de usuarios");
        itemGestionUsuarios.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                itemGestionUsuariosActionPerformed(evt);
            }
        });
        menuUsuarios.add(itemGestionUsuarios);

        itemEstadisticas.setText("Estadísticas");
        itemEstadisticas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                itemEstadisticasActionPerformed(evt);
            }
        });
        menuUsuarios.add(itemEstadisticas);

        menuPrincipal.add(menuUsuarios);

        menuIdioma.setText("Idioma");

        itemESP.setText("Español");
        itemESP.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                itemESPActionPerformed(evt);
            }
        });
        menuIdioma.add(itemESP);

        itemENG.setText("Inglés");
        itemENG.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                itemENGActionPerformed(evt);
            }
        });
        menuIdioma.add(itemENG);

        itemFR.setText("Francés");
        itemFR.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                itemFRActionPerformed(evt);
            }
        });
        menuIdioma.add(itemFR);

        menuPrincipal.add(menuIdioma);

        menuColor.setText("Color");

        itemGestionColor.setText("jMenuItem1");
        itemGestionColor.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                itemGestionColorActionPerformed(evt);
            }
        });
        menuColor.add(itemGestionColor);

        menuPrincipal.add(menuColor);

        menuReglas.setText("jMenu1");

        itemConsultar.setText("jMenuItem1");
        itemConsultar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                itemConsultarActionPerformed(evt);
            }
        });
        menuReglas.add(itemConsultar);

        menuPrincipal.add(menuReglas);

        setJMenuBar(menuPrincipal);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void itemNuevaPartidaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_itemNuevaPartidaActionPerformed
        if (confirmarNuevaPartida()) {
            iniciarNuevaPartida();
        }
    }//GEN-LAST:event_itemNuevaPartidaActionPerformed

    private void itemESPActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_itemESPActionPerformed
        idiomaActual = Locale.forLanguageTag("es");
        guardarIdiomaActual();
        cargarTextos();
        if (partidaEnCurso) {
            actualizarEstado();
        }
    }//GEN-LAST:event_itemESPActionPerformed

    private void itemENGActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_itemENGActionPerformed
        idiomaActual = Locale.forLanguageTag("en");
        guardarIdiomaActual();
        cargarTextos();
        if (partidaEnCurso) {
            actualizarEstado();
        }
    }//GEN-LAST:event_itemENGActionPerformed

    private void itemFRActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_itemFRActionPerformed
        idiomaActual = Locale.forLanguageTag("fr");
        guardarIdiomaActual();
        cargarTextos();
        if (partidaEnCurso) {
            actualizarEstado();
        }
    }//GEN-LAST:event_itemFRActionPerformed

    private void itemGestionColorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_itemGestionColorActionPerformed
        DialogoColor nd = new DialogoColor(this, true);
        nd.setVisible(rootPaneCheckingEnabled);
        if (partidaEnCurso) {
            actualizarEstado();
        }
    }//GEN-LAST:event_itemGestionColorActionPerformed

    private void itemSalirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_itemSalirActionPerformed
        accionCierre();
    }//GEN-LAST:event_itemSalirActionPerformed

    private void itemCargarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_itemCargarActionPerformed
        if (confirmarNuevaPartida()) {  // Reutilizamos el mismo método de confirmación
            cargarPartida();
        }
    }//GEN-LAST:event_itemCargarActionPerformed

    private void itemGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_itemGuardarActionPerformed
        if (partidaEnCurso) {
            guardarPartida();
        } else {
            JOptionPane.showMessageDialog(this,
                    bundle.getString("error.noPartida"),
                    bundle.getString("error.titulo"),
                    JOptionPane.ERROR_MESSAGE,
                    imagenes.getAviso2());
        }
    }//GEN-LAST:event_itemGuardarActionPerformed

    private void itemAcercaDeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_itemAcercaDeActionPerformed
        String mensaje = bundle.getString("info.app") + "\n"
                + bundle.getString("info.desarrollador") + "\n"
                + bundle.getString("info.contacto");
        Icon icon = imagenes.getUsuarios();
        JOptionPane.showMessageDialog(null, mensaje, bundle.getString("info.titulo"), JOptionPane.INFORMATION_MESSAGE, icon);
    }//GEN-LAST:event_itemAcercaDeActionPerformed

    private void itemGestionUsuariosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_itemGestionUsuariosActionPerformed
        DialogoGestion nd = new DialogoGestion(this, true);
        nd.setVisible(rootPaneCheckingEnabled);
    }//GEN-LAST:event_itemGestionUsuariosActionPerformed

    private void itemEstadisticasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_itemEstadisticasActionPerformed
        DialogoEstadisticas nd = new DialogoEstadisticas(this, true);
        nd.setVisible(rootPaneCheckingEnabled);
    }//GEN-LAST:event_itemEstadisticasActionPerformed

    private void itemConsultarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_itemConsultarActionPerformed
        DialogoReglas nd = new DialogoReglas(this, true);
        nd.setVisible(rootPaneCheckingEnabled);
    }//GEN-LAST:event_itemConsultarActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(VentanaPrincipal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(VentanaPrincipal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(VentanaPrincipal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(VentanaPrincipal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new VentanaPrincipal().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JMenuItem itemAcercaDe;
    private javax.swing.JMenuItem itemCargar;
    private javax.swing.JMenuItem itemConsultar;
    private javax.swing.JMenuItem itemENG;
    private javax.swing.JMenuItem itemESP;
    private javax.swing.JMenuItem itemEstadisticas;
    private javax.swing.JMenuItem itemFR;
    private javax.swing.JMenuItem itemGestionColor;
    private javax.swing.JMenuItem itemGestionUsuarios;
    private javax.swing.JMenuItem itemGuardar;
    private javax.swing.JMenuItem itemNuevaPartida;
    private javax.swing.JMenuItem itemSalir;
    private javax.swing.JPanel jPanelTablero;
    private javax.swing.JMenu menuColor;
    private javax.swing.JMenu menuIdioma;
    private javax.swing.JMenu menuJuego;
    private javax.swing.JMenuBar menuPrincipal;
    private javax.swing.JMenu menuReglas;
    private javax.swing.JMenu menuUsuarios;
    // End of variables declaration//GEN-END:variables
}
