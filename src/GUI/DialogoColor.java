package GUI;

import com.formdev.flatlaf.FlatDarculaLaf;
import com.formdev.flatlaf.FlatIntelliJLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.themes.FlatMacDarkLaf;
import com.formdev.flatlaf.themes.FlatMacLightLaf;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import preferencias.GestorPreferencias;

/**
 * Diálogo que permite personalizar la apariencia visual de la aplicación. Este
 * diálogo utiliza FlatLaf para la gestión de temas y el GestorPreferencias para
 * persistir las configuraciones seleccionadas.
 *
 * @author Rubén García Rodríguez
 * @version 2.1
 * @see preferencias.GestorPreferencias
 * @see com.formdev.flatlaf.FlatLaf
 */
public class DialogoColor extends javax.swing.JDialog {

    private final VentanaPrincipal principal;
    private static final String[] TEMAS = {"tema.light", "tema.dark", "tema.intellij", "tema.dracula"};
    private GestorPreferencias.Preferencias preferencias;

    /**
     * Constructor del diálogo de configuración de color. Inicializa los
     * componentes, carga las preferencias existentes y configura la interfaz de
     * usuario.
     *
     * @param parent Ventana principal desde la que se invoca el diálogo
     * @param modal true si el diálogo debe ser modal, false en caso contrario
     */
    public DialogoColor(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        this.principal = (VentanaPrincipal) parent;
        this.preferencias = GestorPreferencias.cargarPreferencias();
        initComponents();
        this.setSize(800, 400);
        this.setLocationRelativeTo(null);
        configurarComponentes();
        cargarTextos();
    }

    /**
     * Configura los componentes visuales del diálogo. Inicializa el ComboBox
     * con los temas disponibles y selecciona el tema actual. También establece
     * el color inicial en el selector de color según las preferencias.
     */
    private void configurarComponentes() {
        //el comboBox
        DefaultComboBoxModel<String> modeloTemas = new DefaultComboBoxModel<>();
        for (String tema : TEMAS) {
            modeloTemas.addElement(principal.bundle.getString(tema));
        }
        cbTemas.setModel(modeloTemas);

        //cogemos el tema actual por nombre literal
        String temaActual = UIManager.getLookAndFeel().getClass().getName();
        if (temaActual.contains("FlatMacLightLaf")) {
            cbTemas.setSelectedIndex(0);
        } else if (temaActual.contains("FlatMacDarkLaf")) {
            cbTemas.setSelectedIndex(1);
        } else if (temaActual.contains("FlatIntelliJLaf")) {
            cbTemas.setSelectedIndex(2);
        } else if (temaActual.contains("FlatDarculaLaf")) {
            cbTemas.setSelectedIndex(3);
        }

        jColorChooser1.setColor(preferencias.getColorCasillas());
    }

    /**
     * Carga los textos localizados en los componentes del diálogo. Utiliza el
     * ResourceBundle de la ventana principal para obtener los textos en el
     * idioma actual.
     */
    private void cargarTextos() {
        this.setTitle(principal.bundle.getString("menu.color"));
        tabColor.setTitleAt(0, principal.bundle.getString("tema.color.casillas"));
        tabColor.setTitleAt(1, principal.bundle.getString("tema.titulo"));
        btnCancelar.setText(principal.bundle.getString("tema.cancelar"));
        btnSeleccionar.setText(principal.bundle.getString("tema.aplicar"));
        btnCancelar2.setText(principal.bundle.getString("tema.cancelar"));
        btnAplicar.setText(principal.bundle.getString("tema.aplicar"));
        lbTemas.setText(principal.bundle.getString("tema.titulo"));
    }

    /**
     * Aplica el tema seleccionado a toda la aplicación. Cambia el Look and Feel
     * según la selección del usuario, actualiza todos los componentes visuales
     * y guarda la preferencia.
     */
    private void aplicarTema() {
        try {
            FlatLaf nuevoTema;
            String nombreTema;

            switch (cbTemas.getSelectedIndex()) {
                case 0:
                    nuevoTema = new FlatMacLightLaf();
                    nombreTema = "com.formdev.flatlaf.themes.FlatMacLightLaf";
                    break;
                case 1:
                    nuevoTema = new FlatMacDarkLaf();
                    nombreTema = "com.formdev.flatlaf.themes.FlatMacDarkLaf";
                    break;
                case 2:
                    nuevoTema = new FlatIntelliJLaf();
                    nombreTema = "com.formdev.flatlaf.FlatIntelliJLaf";
                    break;
                case 3:
                default:
                    nuevoTema = new FlatDarculaLaf();
                    nombreTema = "com.formdev.flatlaf.FlatDarculaLaf";
                    break;
            }

            UIManager.setLookAndFeel(nuevoTema);
            SwingUtilities.updateComponentTreeUI(principal);
            SwingUtilities.updateComponentTreeUI(this);

            // actualizar la ventana principal
            for (java.awt.Window window : java.awt.Window.getWindows()) {
                if (window instanceof JFrame) {
                    SwingUtilities.updateComponentTreeUI(window);
                }
            }
            // guardar las preferencias
            preferencias.setTemaUI(nombreTema);
            GestorPreferencias.guardarPreferencias(preferencias);

        } catch (Exception ex) {
            ex.printStackTrace();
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

        tabColor = new javax.swing.JTabbedPane();
        panelCasillas = new javax.swing.JPanel();
        jColorChooser1 = new javax.swing.JColorChooser();
        btnCancelar = new javax.swing.JButton();
        btnSeleccionar = new javax.swing.JButton();
        panelApp = new javax.swing.JPanel();
        btnAplicar = new javax.swing.JButton();
        btnCancelar2 = new javax.swing.JButton();
        cbTemas = new javax.swing.JComboBox<>();
        lbTemas = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setMinimumSize(new java.awt.Dimension(699, 368));
        setResizable(false);

        tabColor.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        tabColor.setTabPlacement(javax.swing.JTabbedPane.LEFT);
        tabColor.setToolTipText("");

        btnCancelar.setText("jButton2");
        btnCancelar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelarActionPerformed(evt);
            }
        });

        btnSeleccionar.setText("jButton1");
        btnSeleccionar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSeleccionarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelCasillasLayout = new javax.swing.GroupLayout(panelCasillas);
        panelCasillas.setLayout(panelCasillasLayout);
        panelCasillasLayout.setHorizontalGroup(
            panelCasillasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jColorChooser1, javax.swing.GroupLayout.DEFAULT_SIZE, 642, Short.MAX_VALUE)
            .addGroup(panelCasillasLayout.createSequentialGroup()
                .addGap(63, 63, 63)
                .addComponent(btnSeleccionar, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(194, 194, 194)
                .addComponent(btnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 159, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelCasillasLayout.setVerticalGroup(
            panelCasillasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCasillasLayout.createSequentialGroup()
                .addGap(1, 1, 1)
                .addComponent(jColorChooser1, javax.swing.GroupLayout.PREFERRED_SIZE, 280, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 27, Short.MAX_VALUE)
                .addGroup(panelCasillasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSeleccionar)
                    .addComponent(btnCancelar))
                .addGap(21, 21, 21))
        );

        tabColor.addTab("tab2", panelCasillas);

        btnAplicar.setText("jButton1");
        btnAplicar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAplicarActionPerformed(evt);
            }
        });

        btnCancelar2.setText("jButton2");
        btnCancelar2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelar2ActionPerformed(evt);
            }
        });

        cbTemas.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        cbTemas.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        lbTemas.setFont(new java.awt.Font("Segoe UI Variable", 1, 36)); // NOI18N
        lbTemas.setText("jLabel1");

        javax.swing.GroupLayout panelAppLayout = new javax.swing.GroupLayout(panelApp);
        panelApp.setLayout(panelAppLayout);
        panelAppLayout.setHorizontalGroup(
            panelAppLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelAppLayout.createSequentialGroup()
                .addGroup(panelAppLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelAppLayout.createSequentialGroup()
                        .addGap(52, 52, 52)
                        .addGroup(panelAppLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lbTemas, javax.swing.GroupLayout.PREFERRED_SIZE, 212, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cbTemas, javax.swing.GroupLayout.PREFERRED_SIZE, 282, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(panelAppLayout.createSequentialGroup()
                        .addGap(63, 63, 63)
                        .addComponent(btnAplicar, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(194, 194, 194)
                        .addComponent(btnCancelar2, javax.swing.GroupLayout.PREFERRED_SIZE, 159, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(71, Short.MAX_VALUE))
        );
        panelAppLayout.setVerticalGroup(
            panelAppLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelAppLayout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(lbTemas, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(26, 26, 26)
                .addComponent(cbTemas, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 139, Short.MAX_VALUE)
                .addGroup(panelAppLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAplicar)
                    .addComponent(btnCancelar2))
                .addGap(21, 21, 21))
        );

        tabColor.addTab("tab1", panelApp);

        getContentPane().add(tabColor, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarActionPerformed
        this.dispose();
    }//GEN-LAST:event_btnCancelarActionPerformed

    private void btnSeleccionarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSeleccionarActionPerformed
        principal.colorSecundario = jColorChooser1.getColor();
        preferencias.setColorCasillas(jColorChooser1.getColor());
        GestorPreferencias.guardarPreferencias(preferencias);
        this.dispose();

    }//GEN-LAST:event_btnSeleccionarActionPerformed

    private void btnCancelar2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelar2ActionPerformed
        this.dispose();
    }//GEN-LAST:event_btnCancelar2ActionPerformed

    private void btnAplicarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAplicarActionPerformed
        aplicarTema();
    }//GEN-LAST:event_btnAplicarActionPerformed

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
            java.util.logging.Logger.getLogger(DialogoColor.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(DialogoColor.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(DialogoColor.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(DialogoColor.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                DialogoColor dialog = new DialogoColor(new javax.swing.JFrame(), true);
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
    private javax.swing.JButton btnAplicar;
    private javax.swing.JButton btnCancelar;
    private javax.swing.JButton btnCancelar2;
    private javax.swing.JButton btnSeleccionar;
    private javax.swing.JComboBox<String> cbTemas;
    private javax.swing.JColorChooser jColorChooser1;
    private javax.swing.JLabel lbTemas;
    private javax.swing.JPanel panelApp;
    private javax.swing.JPanel panelCasillas;
    private javax.swing.JTabbedPane tabColor;
    // End of variables declaration//GEN-END:variables
}
