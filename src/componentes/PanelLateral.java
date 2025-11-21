package componentes;

import GUI.VentanaPrincipal;
import img.Imagenes;
import java.awt.*;
import java.util.ResourceBundle;
import javax.swing.*;
import model.usuarios.Usuario;
import model.piezas.ColorPieza;

/**
 * Componente que sirve como panel lateral para mostrar la información del
 * jugador y las piezas capturadas.
 *
 * @author Rubén García Rodríguez
 * @version 2.1
 * @see componentes.Jugador
 * @see model.piezas.ColorPieza
 */
public class PanelLateral extends JPanel {

    private final Jugador jugadorComponent;
    private final JPanel piezasCapturadas;
    private final ColorPieza color;
    private final int PIEZAS_POR_FILA = 3;
    private ResourceBundle bundle;
    private JCheckBox ofertaTablas;
    private final VentanaPrincipal ventanaPrincipal;
    private Imagenes img;
    private JPanel panelCapturas;

    /**
     * Constructor del panel lateral. Inicializa y configura todos los
     * componentes visuales necesarios.
     *
     * @param jugador Usuario asociado al panel
     * @param color Color de las piezas del jugador
     * @param bundle Bundle de recursos para internacionalización
     * @param ventanaPrincipal Referencia a la ventana principal para
     * comunicación
     */
    public PanelLateral(Usuario jugador, ColorPieza color, ResourceBundle bundle, VentanaPrincipal ventanaPrincipal) {
        this.color = color;
        this.bundle = bundle;
        this.ventanaPrincipal = ventanaPrincipal;
        this.img = new Imagenes();
        setLayout(new BorderLayout(5, 5));

        //panel padre
        setMinimumSize(new Dimension(150, 0));
        setPreferredSize(new Dimension(250, 0));

        //panel superior que tendra jugador + checkbox
        JPanel panelSuperior = new JPanel();
        panelSuperior.setLayout(new BoxLayout(panelSuperior, BoxLayout.Y_AXIS));
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        //el componente jugador 
        jugadorComponent = new Jugador(jugador);
        jugadorComponent.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelSuperior.add(jugadorComponent);
        panelSuperior.add(Box.createRigidArea(new Dimension(0, 10)));

        //la checkbox de tablas
        ofertaTablas = new JCheckBox(bundle.getString("tablas.ofrecer"));
        ofertaTablas.setAlignmentX(Component.LEFT_ALIGNMENT);
        ofertaTablas.addActionListener(e -> verificarOfertaTablas());
        panelSuperior.add(ofertaTablas);
        panelSuperior.add(Box.createRigidArea(new Dimension(0, 10)));

        //panel superior arriba en el panel principal
        add(panelSuperior, BorderLayout.NORTH);

        // el panel de capturas
        panelCapturas = new JPanel(new BorderLayout());
        piezasCapturadas = new JPanel() {
            @Override
            public Dimension getPreferredSize() {
                int componentCount = getComponentCount();
                int rows = (componentCount + PIEZAS_POR_FILA - 1) / PIEZAS_POR_FILA;
                int pieceSize = (getWidth() - 20) / PIEZAS_POR_FILA;
                return new Dimension(getWidth(), Math.max(50, rows * pieceSize + 20));
            }
        };
        piezasCapturadas.setLayout(new FlowLayout(FlowLayout.LEFT, 5, 5));

        // el panel de capturas con un borde titulado (piezas tal capturadas)
        actualizarTituloBorde();
        panelCapturas.add(piezasCapturadas, BorderLayout.CENTER);

        //se añade al padre
        add(panelCapturas, BorderLayout.CENTER);

        //ponemos un panel de relleno que empuje para arriba las capturas para que no se expandan
        JPanel rellenoBlanco = new JPanel();
        rellenoBlanco.setPreferredSize(new Dimension(1, 1));
        add(rellenoBlanco, BorderLayout.SOUTH);

        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent evt) {
                ajustarTamañoPiezas();
            }
        });
    }

    /**
     * Verifica el estado de la negociación de tablas. Si ambos jugadores han
     * marcado la opción, muestra un diálogo de confirmación.
     */
    private void verificarOfertaTablas() {
        if (ofertaTablas.isSelected() && ventanaPrincipal != null) {
            // Obtener el estado del otro checkbox
            boolean otroJugadorAcepta = ventanaPrincipal.verificarAcuerdoTablas(color);

            if (otroJugadorAcepta) {
                // Mostrar diálogo de confirmación
                int confirmacion = JOptionPane.showConfirmDialog(
                        ventanaPrincipal,
                        bundle.getString("tablas.confirmar"),
                        bundle.getString("tablas.titulo"),
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE,
                        img.getTablas()
                );

                if (confirmacion == JOptionPane.YES_OPTION) {
                    ventanaPrincipal.finalizarPartidaEnTablas();
                } else {
                    // Si algún jugador cancela, deseleccionar ambos checkboxes
                    ventanaPrincipal.resetearOfertasTablas();
                }
            }
        }
    }

    /**
     * Desmarca el checkbox de oferta de tablas.
     */
    public void resetearOfertaTablas() {
        if (ofertaTablas != null) {
            ofertaTablas.setSelected(false);
        }
    }

    /**
     * Verifica si el jugador ha marcado las tablas.
     *
     * @return true si el jugador ha marcado tablas, false en caso contrario
     */
    public boolean isOfertaTablas() {
        return ofertaTablas != null && ofertaTablas.isSelected();
    }

    /**
     * Actualiza el título del borde del panel de piezas capturadas segun el
     * color e internacionalizado claro.
     */
    private void actualizarTituloBorde() {
        String titulo;

        if (color == ColorPieza.BLANCO) {
            titulo = "panel.capturadas.azules";
        } else {
            titulo = "panel.capturadas.blancas";
        }
        piezasCapturadas.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(),
                bundle.getString(titulo)
        ));
    }

    /**
     * Se llama automáticamente cuando cambia el tamaño del panel.
     */
    private void ajustarTamañoPiezas() {
        int anchoPieza = (piezasCapturadas.getWidth() - 20) / PIEZAS_POR_FILA;
        for (Component comp : piezasCapturadas.getComponents()) {
            if (comp instanceof PanelPiezas) {
                comp.setPreferredSize(new Dimension(anchoPieza - 5, anchoPieza - 5));
            }
        }
        piezasCapturadas.revalidate();
    }

    /**
     * Crea una copia visual de la pieza comida y la añade al panel
     * correspondiente.
     *
     * @param pieza Panel que contiene la pieza capturada a añadir
     */
    public void añadirPiezaCapturada(PanelPiezas pieza) {
        PanelPiezas nuevaPieza = new PanelPiezas();
        nuevaPieza.setImagenPieza(pieza.getImagenPieza());
        piezasCapturadas.add(nuevaPieza);
        ajustarTamañoPiezas();
        piezasCapturadas.revalidate();
        piezasCapturadas.repaint();
    }

    /**
     * Limpia todas las piezas capturadas del panel.
     */
    public void limpiarPiezasCapturadas() {
        piezasCapturadas.removeAll();
        piezasCapturadas.revalidate();
        piezasCapturadas.repaint();
    }

    /**
     * Actualiza los textos del panel según el idioma actual.
     *
     * @param newBundle Nuevo bundle de recursos con los textos actualizados
     */
    public void actualizarTextos(ResourceBundle newBundle) {
        this.bundle = newBundle;
        actualizarTituloBorde();
        if (ofertaTablas != null) {
            ofertaTablas.setText(bundle.getString("tablas.ofrecer"));
        }
        repaint();
    }
}
