package GUI;

import componentes.Jugador;
import model.usuarios.Usuario;
import model.usuarios.GestorUsuarios;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * Diálogo que permite seleccionar los jugadores para una partida. Muestra una
 * lista de usuarios registrados para seleccionar los jugadores blanco y azul.
 * El diálogo es modal y no permite cerrarse hasta que se seleccione un jugador
 * válido.Además, se asegura de que no se pueda seleccionar el mismo jugador
 * para ambos colores.
 *
 * @author Rubén García Rodríguez
 * @version 1.0
 * @see componentes.Jugador
 * @see model.usuarios.Usuario
 * @see model.piezas.ColorPieza
 */
public class DialogoSeleccionJugadores extends javax.swing.JDialog {

    private final VentanaPrincipal principal;
    private Usuario jugadorSeleccionado;
    private JPanel contenidoScroll;

    /**
     * Constructor del diálogo de selección de jugadores. Inicializa los
     * componentes y configura el panel de selección. El diálogo es modal y no
     * permite ser cerrado sin una selección.
     *
     * @param parent Ventana principal desde la que se invoca el diálogo
     * @param modal true si el diálogo debe ser modal, false en caso contrario
     */
    public DialogoSeleccionJugadores(java.awt.Frame parent, boolean modal) {
        super(parent, true);
        this.principal = (VentanaPrincipal) parent;
        initComponents();
        configurarScrollJugadores();
        cargarTextos();
        cargarJugadores();
    }

    /**
     * Establece el layout del panel de jugadores para que se comporte
     * correctamente.
     */
    private void configurarScrollJugadores() {
        contenidoScroll = new JPanel();
        contenidoScroll.setLayout(new BoxLayout(contenidoScroll, BoxLayout.Y_AXIS));
        panelJugadores.setViewportView(contenidoScroll);
        this.setLocationRelativeTo(principal);
    }

    /**
     * Carga los textos localizados en los componentes del diálogo. Configura el
     * título según el color del jugador que se está seleccionando (blanco o
     * azul).
     */
    private void cargarTextos() {
        String colorTexto;
        if (principal.jugadorBlanco == null) {
            colorTexto = principal.bundle.getString("pieza.blanco");
        } else {
            colorTexto = principal.bundle.getString("pieza.azul");
        }
        this.setTitle(principal.bundle.getString("seleccion.titulo") + " - " + colorTexto);
        lbJugador.setText(principal.bundle.getString("seleccion.jugador") + " " + colorTexto);
    }

    /**
     * Carga la lista de jugadores disponibles. Verifica que haya al menos dos
     * jugadores registrados y muestra un error si no hay suficientes. Excluye
     * al jugador ya seleccionado (si existe) de la lista de opciones.
     */
    private void cargarJugadores() {
        List<Usuario> usuarios = GestorUsuarios.getUsuarios();

        if (usuarios.size() < 2) {
            JOptionPane.showMessageDialog(
                    this,
                    principal.bundle.getString("usuarios.error.minimo"),
                    principal.bundle.getString("error.titulo"),
                    JOptionPane.ERROR_MESSAGE,
                    principal.imagenes.getAviso()
            );
            dispose();
            return;
        }

        for (Usuario usuario : usuarios) {
            // quitar al jugador blanco si ya está seleccionado
            if (principal.jugadorBlanco == null || !usuario.equals(principal.jugadorBlanco)) {
                Jugador componenteJugador = new Jugador(usuario);
                componenteJugador.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        seleccionarJugador(componenteJugador);
                    }
                });
                contenidoScroll.add(componenteJugador);
                contenidoScroll.add(Box.createVerticalStrut(5)); // un gap entre componentes
            }
        }
    }

    /**
     * Método que maneja la selección de un jugador. Actualiza la interfaz para
     * mostrar el jugador seleccionado y cierra el diálogo después de un breve
     * delay para permitir ver la selección.
     *
     * @param seleccionado Componente Jugador que ha sido seleccionado
     */
    private void seleccionarJugador(Jugador seleccionado) {
        //limpiar
        for (Component comp : contenidoScroll.getComponents()) {
            if (comp instanceof Jugador) {
                ((Jugador) comp).setSeleccionado(false);
            }
        }

        seleccionado.setSeleccionado(true);
        jugadorSeleccionado = seleccionado.getUsuario();

        //cerrar el diálogo después de un breve delay para que se vea la selección
        Timer timer = new Timer(200, (e) -> dispose());
        timer.setRepeats(false);
        timer.start();
    }

    public Usuario getJugadorSeleccionado() {
        return jugadorSeleccionado;
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panelJugadores = new javax.swing.JScrollPane();
        lbJugador = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);

        panelJugadores.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        lbJugador.setFont(new java.awt.Font("Segoe UI", 0, 36)); // NOI18N
        lbJugador.setText("jLabel1");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(panelJugadores)
                    .addComponent(lbJugador, javax.swing.GroupLayout.DEFAULT_SIZE, 418, Short.MAX_VALUE))
                .addContainerGap(23, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(23, Short.MAX_VALUE)
                .addComponent(lbJugador, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(panelJugadores, javax.swing.GroupLayout.PREFERRED_SIZE, 206, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(23, 23, 23))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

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
            java.util.logging.Logger.getLogger(DialogoSeleccionJugadores.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(DialogoSeleccionJugadores.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(DialogoSeleccionJugadores.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(DialogoSeleccionJugadores.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                DialogoSeleccionJugadores dialog = new DialogoSeleccionJugadores(new javax.swing.JFrame(), true);
                dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosing(java.awt.event.WindowEvent e) {
                        System.exit(0);
                    }
                });
                dialog.setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lbJugador;
    private javax.swing.JScrollPane panelJugadores;
    // End of variables declaration//GEN-END:variables
}
