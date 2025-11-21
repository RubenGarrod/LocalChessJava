package componentes;

import java.awt.BorderLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import javax.swing.ImageIcon;
import javax.swing.JPanel;

/**
 * Componente visual que representa una casilla del tablero y puede contener una
 * pieza. Este panel personalizado se utiliza principalmente para las casillas
 * del tablero.
 *
 * @author Rubén García Rodríguez
 * @version 0.5
 * @see javax.swing.JPanel
 */
public class PanelPiezas extends JPanel {

    //mejor con imageicon para usar la clase imagenes (yo lo tenia con file y una ruta al png)
    private ImageIcon imagenPieza;
    private Image imagenEscalada;

    /**
     * Constructor que inicializa el panel. Configura el layout y añade un
     * listener para manejar los cambios de tamaño.
     */
    public PanelPiezas() {
        super();
        setLayout(new BorderLayout()); //le ponenmos border layout como en el otro ajedrez
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                reescalarImagen();
            }
        });
    }

    /**
     * Reescala la imagen al tamaño actual del panel. Este método se llama
     * automáticamente cuando el panel cambia de tamaño. Incluye comprobaciones
     * de seguridad para evitar excepciones por dimensiones inválidas.
     */
    private void reescalarImagen() {
        //Hay que comprobar que tenga imagen el panel y tamaño para que no crashee al ejecutar
        //Sin esto dara esta exception Exception in thread "AWT-EventQueue-0" java.lang.IllegalArgumentException: Width (0) and height (0) must be non-zero
        if (imagenPieza != null && getWidth() > 0 && getHeight() > 0) {
            imagenEscalada = imagenPieza.getImage().getScaledInstance(
                    getWidth(), getHeight(), Image.SCALE_SMOOTH);
        } else {
            imagenEscalada = null;  //limpiar la imagen escalada para que no se dupliquen 
        }
        repaint();
    }

    /**
     * Establece una nueva imagen para la pieza. Si se proporciona null, limpia
     * la imagen actual. La imagen se escalará automáticamente si el panel tiene
     * dimensiones válidas.
     *
     * @param imagen Nueva imagen a mostrar o null para limpiar el panel
     */
    public void setImagenPieza(ImageIcon imagen) {
        this.imagenPieza = imagen;

        if (imagen == null) {
            imagenEscalada = null;  // para que desaparezca de origen es necesarios settear la imagen escalada a null
        }
        // y aqui igual que antes se reescala solo si el panel tiene tamaño sino peta de primeras
        if (getWidth() > 0 && getHeight() > 0) {
            reescalarImagen();
        }
    }

    /**
     * Obtiene la imagen original (sin escalar) de la pieza.
     *
     * @return ImageIcon de la pieza o null si no hay imagen
     */
    public ImageIcon getImagenPieza() {
        return imagenPieza;
    }

    /**
     * Sobrescribe el método de pintado para proporcionar renderizado de alta
     * calidad con Graphics2D
     *
     * @param g Contexto gráfico para el pintado
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        //Cogido de chat gpt para que las imagenes no pierdan calidad al ponerlas en el panel
        //PREGUNTA: porque en java swing las imagenes que cargo (png) pierden calidad aunque no las reescale?
        //RESPUESTA: Aunque uses ImageIcon, puedes controlar cómo se dibuja la imagen en el componente. 
        //Puedes sobrescribir el método paintComponent para mejorar la calidad del renderizado:
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (imagenEscalada != null) {
            g2d.drawImage(imagenEscalada, 0, 0, getWidth(), getHeight(), this);
        }
    }

}
