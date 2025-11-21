package GUI;

import img.Imagenes;
import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;

/**
 * Diálogo que muestra las reglas del juego y los movimientos permitidos para
 * cada pieza. Presenta dos pestañas: una con las reglas básicas del ajedrez y
 * otra con una visualización interactiva de los movimientos de cada pieza.
 *
 * @author Rubén García Rodríguez
 * @version 2.0
 * @see img.Imagenes
 * @see javax.swing.JDialog
 */
public class DialogoReglas extends javax.swing.JDialog {

    private final VentanaPrincipal principal;
    private final Imagenes imagenes;

    /**
     * Constructor del diálogo de reglas. Inicializa y configura los componentes
     * visuales, carga los textos según el idioma actual y prepara las imágenes
     * de movimientos.
     *
     * @param parent Ventana principal desde la que se invoca el diálogo
     * @param modal true si el diálogo debe ser modal, false en caso contrario
     */
    public DialogoReglas(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        this.principal = (VentanaPrincipal) parent;
        this.imagenes = new Imagenes();
        initComponents();
        configurarComponentes();
        cargarTextos();
    }

    /**
     * Configura los componentes visuales del diálogo. Inicializa el ComboBox
     * con las piezas disponibles, configura las propiedades del área de texto
     * para las reglas y carga la primera imagen de movimiento.
     */
    private void configurarComponentes() {
        //el ComboBox
        String[] piezas = {
            principal.bundle.getString("pieza.peon"),
            principal.bundle.getString("pieza.torre"),
            principal.bundle.getString("pieza.alfil"),
            principal.bundle.getString("pieza.caballo"),
            principal.bundle.getString("pieza.reina"),
            principal.bundle.getString("pieza.rey")
        };

        DefaultComboBoxModel<String> modeloPiezas = new DefaultComboBoxModel<>(piezas);
        cbMovimientos.setModel(modeloPiezas);

        //para el area de texto
        areaReglas.setLineWrap(true);
        areaReglas.setWrapStyleWord(true);
        areaReglas.setEditable(false);

        cargarReglasBasicas();
        actualizarImagenMovimiento();
    }

    /**
     * Carga los textos localizados en los componentes del diálogo. Utiliza el
     * ResourceBundle de la ventana principal para obtener los textos en el
     * idioma actual y actualiza las etiquetas y títulos.
     */
    private void cargarTextos() {
        jTabbedPane1.setTitleAt(0, principal.bundle.getString("reglas.basicas"));
        jTabbedPane1.setTitleAt(1, principal.bundle.getString("reglas.movimientos"));
        lbReglas.setText(principal.bundle.getString("reglas.titulo"));
        setTitle(principal.bundle.getString("reglas.titulo"));
    }

    /**
     * Carga las reglas básicas del ajedrez en el área de texto. Concatena los
     * diferentes aspectos del juego (objetivo, turnos, jaque, etc.) obtenidos
     * del ResourceBundle y los formatea para su visualización.
     */
    private void cargarReglasBasicas() {
        StringBuilder reglas = new StringBuilder();
        reglas.append(principal.bundle.getString("reglas.intro")).append("\n\n");
        reglas.append(principal.bundle.getString("reglas.objetivo")).append("\n\n");
        reglas.append(principal.bundle.getString("reglas.turnos")).append("\n\n");
        reglas.append(principal.bundle.getString("reglas.jaque")).append("\n\n");
        reglas.append(principal.bundle.getString("reglas.mate")).append("\n\n");
        reglas.append(principal.bundle.getString("reglas.enroque")).append(" ");
        reglas.append(principal.bundle.getString("reglas.enroque.dos")).append("\n\n");
        reglas.append(principal.bundle.getString("reglas.tablas")).append("\n");

        areaReglas.setText(reglas.toString());
        areaReglas.setCaretPosition(0);
    }

    /**
     * Actualiza la imagen que muestra los movimientos de la pieza seleccionada.
     * Se activa cuando se selecciona una pieza diferente en el ComboBox y carga
     * la imagen correspondiente desde los recursos.
     */
    private void actualizarImagenMovimiento() {
        String pieza = cbMovimientos.getSelectedItem().toString().toLowerCase();
        ImageIcon imagen = null;

        switch (pieza) {
            case "peon":
            case "peón":
            case "pawn":
                imagen = new ImageIcon(getClass().getResource("/img/peonmov.png"));
                break;
            case "torre":
            case "rook":
            case "tour":
                imagen = new ImageIcon(getClass().getResource("/img/torremov.png"));
                break;
            case "alfil":
            case "bishop":
            case "fou":
                imagen = new ImageIcon(getClass().getResource("/img/alfilmov.png"));
                break;
            case "caballo":
            case "knight":
            case "cavalier":
                imagen = new ImageIcon(getClass().getResource("/img/caballomov.png"));
                break;
            case "reina":
            case "queen":
            case "reine":
                imagen = new ImageIcon(getClass().getResource("/img/reinamov.png"));
                break;
            case "rey":
            case "king":
            case "roi":
                imagen = new ImageIcon(getClass().getResource("/img/reymov.png"));
                break;
        }

        if (imagen != null) {
            panelMovimientos.setImagenPieza(imagen);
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

        jTextField1 = new javax.swing.JTextField();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        tabReglas = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        areaReglas = new javax.swing.JTextArea();
        lbReglas = new javax.swing.JLabel();
        tabMovimientos = new javax.swing.JPanel();
        cbMovimientos = new javax.swing.JComboBox<>();
        panelMovimientos = new componentes.PanelPiezas();

        jTextField1.setText("jTextField1");

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setPreferredSize(new java.awt.Dimension(530, 517));
        setResizable(false);

        jTabbedPane1.setTabPlacement(javax.swing.JTabbedPane.LEFT);

        areaReglas.setColumns(20);
        areaReglas.setRows(5);
        jScrollPane1.setViewportView(areaReglas);

        lbReglas.setFont(new java.awt.Font("Segoe UI", 0, 36)); // NOI18N
        lbReglas.setText("jLabel1");

        javax.swing.GroupLayout tabReglasLayout = new javax.swing.GroupLayout(tabReglas);
        tabReglas.setLayout(tabReglasLayout);
        tabReglasLayout.setHorizontalGroup(
            tabReglasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(tabReglasLayout.createSequentialGroup()
                .addGap(56, 56, 56)
                .addGroup(tabReglasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 314, Short.MAX_VALUE)
                    .addComponent(lbReglas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(56, 56, 56))
        );
        tabReglasLayout.setVerticalGroup(
            tabReglasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(tabReglasLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(lbReglas)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 19, Short.MAX_VALUE)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 335, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(35, 35, 35))
        );

        jTabbedPane1.addTab("tab1", tabReglas);

        cbMovimientos.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        cbMovimientos.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cbMovimientos.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cbMovimientosItemStateChanged(evt);
            }
        });

        javax.swing.GroupLayout tabMovimientosLayout = new javax.swing.GroupLayout(tabMovimientos);
        tabMovimientos.setLayout(tabMovimientosLayout);
        tabMovimientosLayout.setHorizontalGroup(
            tabMovimientosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(tabMovimientosLayout.createSequentialGroup()
                .addGap(56, 56, 56)
                .addGroup(tabMovimientosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(panelMovimientos, javax.swing.GroupLayout.DEFAULT_SIZE, 320, Short.MAX_VALUE)
                    .addComponent(cbMovimientos, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(56, 56, 56))
        );
        tabMovimientosLayout.setVerticalGroup(
            tabMovimientosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(tabMovimientosLayout.createSequentialGroup()
                .addContainerGap(26, Short.MAX_VALUE)
                .addComponent(cbMovimientos, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(27, 27, 27)
                .addComponent(panelMovimientos, javax.swing.GroupLayout.PREFERRED_SIZE, 320, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(32, 32, 32))
        );

        jTabbedPane1.addTab("tab2", tabMovimientos);

        getContentPane().add(jTabbedPane1, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void cbMovimientosItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cbMovimientosItemStateChanged
        actualizarImagenMovimiento();
    }//GEN-LAST:event_cbMovimientosItemStateChanged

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
            java.util.logging.Logger.getLogger(DialogoReglas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(DialogoReglas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(DialogoReglas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(DialogoReglas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                DialogoReglas dialog = new DialogoReglas(new javax.swing.JFrame(), true);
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
    private javax.swing.JTextArea areaReglas;
    private javax.swing.JComboBox<String> cbMovimientos;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JLabel lbReglas;
    private componentes.PanelPiezas panelMovimientos;
    private javax.swing.JPanel tabMovimientos;
    private javax.swing.JPanel tabReglas;
    // End of variables declaration//GEN-END:variables
}
