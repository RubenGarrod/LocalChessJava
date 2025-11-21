package GUI;

import model.usuarios.Usuario;
import model.usuarios.GestorUsuarios;
import img.Imagenes;
import javax.swing.DefaultListModel;
import javax.swing.JOptionPane;
import java.util.List;
import java.awt.event.ActionEvent;
import java.util.ResourceBundle;

/**
 * Diálogo que permite gestionar los usuarios del juego. El diálogo permite
 * visualizar todos los usuarios registrados y crear nuevos usuarios con su
 * nombre y avatar personalizado.
 *
 * @author Rubén García Rodríguez
 * @version 1.2
 * @see model.usuarios.Usuario
 * @see model.usuarios.GestorUsuarios
 * @see img.Imagenes
 */
public class DialogoGestion extends javax.swing.JDialog {

    private final VentanaPrincipal principal;
    private final DefaultListModel<Usuario> modeloLista;
    private final Imagenes imagenes;

    /**
     * Constructor del diálogo de gestión de usuarios. Inicializa los
     * componentes, configura el modelo de la lista y carga los usuarios
     * existentes.
     *
     * @param parent Ventana principal desde la que se invoca el diálogo
     * @param modal true si el diálogo debe ser modal, false en caso contrario
     */
    public DialogoGestion(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        this.principal = (VentanaPrincipal) parent;
        this.imagenes = new Imagenes();
        initComponents();
        this.modeloLista = new DefaultListModel<>();
        configurarComponentes();
        cargarTextos();
        cargarUsuarios();
    }

    /**
     * Configura los componentes visuales del diálogo. Inicializa la lista de
     * usuarios y establece los valores por defecto.
     */
    private void configurarComponentes() {
        listaUsuarios.setModel(modeloLista);

        btnNuevoUsuario.addActionListener((ActionEvent e) -> {
            crearNuevoUsuario();
        });

        // limpiar el tf
        tfNombre.setText("");

        // un rb `por defecto para evitar fallo
        rbIconHombre.setSelected(true);
    }

    /**
     * Carga los textos localizados en los componentes del diálogo. Utiliza el
     * ResourceBundle de la ventana principal para obtener los textos en el
     * idioma actual.
     */
    private void cargarTextos() {
        ResourceBundle bundle = principal.bundle;

        setTitle(bundle.getString("usuarios.gestion"));
        lbLista.setText(bundle.getString("usuarios.lista"));
        lbNuevo.setText(bundle.getString("usuarios.nuevo"));
        lbNombre.setText(bundle.getString("usuarios.nombre"));
        btnNuevoUsuario.setText(bundle.getString("usuarios.crear"));
        rbIconHombre.setText(bundle.getString("usuarios.icon.hombre"));
        rbIconMujer.setText(bundle.getString("usuarios.icon.mujer"));
        panelTabbs.setTitleAt(0, bundle.getString("usuarios.lista"));
        panelTabbs.setTitleAt(1, bundle.getString("usuarios.nuevo"));
    }

    /**
     * Carga la lista de usuarios existentes. Obtiene los usuarios del
     * GestorUsuarios y los muestra en la lista.
     */
    private void cargarUsuarios() {
        modeloLista.clear();
        List<Usuario> usuarios = GestorUsuarios.getUsuarios();
        usuarios.forEach(modeloLista::addElement);
    }

    /**
     * Crea un nuevo usuario con los datos introducidos en el formulario. Valida
     * los datos, crea el usuario y lo añade al gestor de usuarios. Muestra
     * mensajes de error o éxito según corresponda.
     */
    private void crearNuevoUsuario() {
        String nombre = tfNombre.getText().trim();

        if (nombre.isEmpty()) {
            mostrarError("usuarios.error.vacio");
            return;
        }
        if (GestorUsuarios.existeUsuario(nombre)) {
            mostrarError("usuarios.error.existente");
            return;
        }

        //nuevo usuario
        boolean iconoMasculino = rbIconHombre.isSelected();
        Usuario nuevoUsuario = new Usuario(nombre, iconoMasculino);

        if (GestorUsuarios.agregarUsuario(nuevoUsuario)) {
            JOptionPane.showMessageDialog(
                    this,
                    principal.bundle.getString("usuarios.creado"),
                    principal.bundle.getString("usuarios.titulo.exito"),
                    JOptionPane.INFORMATION_MESSAGE,
                    imagenes.getInfo1()
            );

            // limpiar campos
            tfNombre.setText("");
            rbIconHombre.setSelected(true);

            //actualizar la lista
            cargarUsuarios();

            // mostrar la lista al user
            panelTabbs.setSelectedIndex(0);
        } else {
            mostrarError("usuarios.error.existente");
        }
    }

    /**
     * Muestra un mensaje de error con el texto especificado.
     *
     * @param mensaje Clave del mensaje de error en el ResourceBundle
     */
    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this,
                principal.bundle.getString(mensaje),
                principal.bundle.getString("usuarios.titulo.error"),
                JOptionPane.ERROR_MESSAGE,
                imagenes.getAviso()
        );
    }

    /**
     * Obtiene el usuario seleccionado actualmente en la lista. (NO SE USA PERO
     * PUEDE SER UTIL EN UN FUTURO SI SE AMPLIA LA APP)
     *
     * @return Usuario seleccionado o null si no hay selección
     */
    public Usuario getUsuarioSeleccionado() {
        return listaUsuarios.getSelectedValue();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        buttonGroup1 = new javax.swing.ButtonGroup();
        panelTabbs = new javax.swing.JTabbedPane();
        panelLista = new javax.swing.JPanel();
        lbLista = new javax.swing.JLabel();
        scrollLista = new javax.swing.JScrollPane();
        listaUsuarios = new javax.swing.JList<>();
        panelNuevoUser = new javax.swing.JPanel();
        lbNuevo = new javax.swing.JLabel();
        btnNuevoUsuario = new javax.swing.JButton();
        tfNombre = new javax.swing.JTextField();
        lbNombre = new javax.swing.JLabel();
        panelH = new javax.swing.JPanel();
        lbIconHombre = new javax.swing.JLabel();
        rbIconHombre = new javax.swing.JRadioButton();
        panelM = new javax.swing.JPanel();
        lbIconMujer = new javax.swing.JLabel();
        rbIconMujer = new javax.swing.JRadioButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setResizable(false);

        panelTabbs.setTabPlacement(javax.swing.JTabbedPane.LEFT);

        lbLista.setFont(new java.awt.Font("Segoe UI", 0, 36)); // NOI18N
        lbLista.setText("jLabel1");

        scrollLista.setMaximumSize(new java.awt.Dimension(380, 332));

        scrollLista.setViewportView(listaUsuarios);

        javax.swing.GroupLayout panelListaLayout = new javax.swing.GroupLayout(panelLista);
        panelLista.setLayout(panelListaLayout);
        panelListaLayout.setHorizontalGroup(
            panelListaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelListaLayout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(panelListaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbLista, javax.swing.GroupLayout.PREFERRED_SIZE, 380, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(scrollLista, javax.swing.GroupLayout.PREFERRED_SIZE, 341, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );
        panelListaLayout.setVerticalGroup(
            panelListaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelListaLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lbLista, javax.swing.GroupLayout.PREFERRED_SIZE, 57, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(scrollLista, javax.swing.GroupLayout.PREFERRED_SIZE, 291, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30))
        );

        panelTabbs.addTab("tab1", panelLista);

        lbNuevo.setFont(new java.awt.Font("Segoe UI", 0, 36)); // NOI18N
        lbNuevo.setText("jLabel1");

        btnNuevoUsuario.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnNuevoUsuario.setText("jButton1");

        tfNombre.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N

        lbNombre.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        lbNombre.setText("jLabel1");

        lbIconHombre.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/hombre.png"))); // NOI18N
        lbIconHombre.setText("jLabel1");

        buttonGroup1.add(rbIconHombre);
        rbIconHombre.setText("jRadioButton1");

        javax.swing.GroupLayout panelHLayout = new javax.swing.GroupLayout(panelH);
        panelH.setLayout(panelHLayout);
        panelHLayout.setHorizontalGroup(
            panelHLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHLayout.createSequentialGroup()
                .addContainerGap(19, Short.MAX_VALUE)
                .addGroup(panelHLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(rbIconHombre, javax.swing.GroupLayout.PREFERRED_SIZE, 129, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelHLayout.createSequentialGroup()
                        .addComponent(lbIconHombre, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(34, 34, 34))))
        );
        panelHLayout.setVerticalGroup(
            panelHLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lbIconHombre, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(rbIconHombre)
                .addContainerGap())
        );

        lbIconMujer.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/mujer.png"))); // NOI18N
        lbIconMujer.setText("jLabel1");

        buttonGroup1.add(rbIconMujer);
        rbIconMujer.setText("jRadioButton2");

        javax.swing.GroupLayout panelMLayout = new javax.swing.GroupLayout(panelM);
        panelM.setLayout(panelMLayout);
        panelMLayout.setHorizontalGroup(
            panelMLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelMLayout.createSequentialGroup()
                .addGroup(panelMLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelMLayout.createSequentialGroup()
                        .addGap(23, 23, 23)
                        .addComponent(lbIconMujer, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(rbIconMujer, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 3, Short.MAX_VALUE))
        );
        panelMLayout.setVerticalGroup(
            panelMLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelMLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lbIconMujer, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(rbIconMujer)
                .addContainerGap())
        );

        javax.swing.GroupLayout panelNuevoUserLayout = new javax.swing.GroupLayout(panelNuevoUser);
        panelNuevoUser.setLayout(panelNuevoUserLayout);
        panelNuevoUserLayout.setHorizontalGroup(
            panelNuevoUserLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelNuevoUserLayout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(panelNuevoUserLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelNuevoUserLayout.createSequentialGroup()
                        .addGroup(panelNuevoUserLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(lbNombre, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbNuevo, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(30, 30, 30))
                    .addGroup(panelNuevoUserLayout.createSequentialGroup()
                        .addGroup(panelNuevoUserLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(panelNuevoUserLayout.createSequentialGroup()
                                .addComponent(panelH, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(82, 82, 82)
                                .addComponent(panelM, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(panelNuevoUserLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addComponent(tfNombre, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 360, Short.MAX_VALUE)
                                .addComponent(btnNuevoUsuario, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                        .addContainerGap(80, Short.MAX_VALUE))))
        );
        panelNuevoUserLayout.setVerticalGroup(
            panelNuevoUserLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelNuevoUserLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lbNuevo, javax.swing.GroupLayout.PREFERRED_SIZE, 57, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(lbNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(tfNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 69, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelNuevoUserLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(panelM, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(panelH, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnNuevoUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30))
        );

        panelTabbs.addTab("tab2", panelNuevoUser);

        getContentPane().add(panelTabbs, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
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
            java.util.logging.Logger.getLogger(DialogoGestion.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(DialogoGestion.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(DialogoGestion.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(DialogoGestion.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                DialogoGestion dialog = new DialogoGestion(new javax.swing.JFrame(), true);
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
    private javax.swing.JButton btnNuevoUsuario;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.JLabel lbIconHombre;
    private javax.swing.JLabel lbIconMujer;
    private javax.swing.JLabel lbLista;
    private javax.swing.JLabel lbNombre;
    private javax.swing.JLabel lbNuevo;
    private javax.swing.JList<Usuario> listaUsuarios;
    private javax.swing.JPanel panelH;
    private javax.swing.JPanel panelLista;
    private javax.swing.JPanel panelM;
    private javax.swing.JPanel panelNuevoUser;
    private javax.swing.JTabbedPane panelTabbs;
    private javax.swing.JRadioButton rbIconHombre;
    private javax.swing.JRadioButton rbIconMujer;
    private javax.swing.JScrollPane scrollLista;
    private javax.swing.JTextField tfNombre;
    // End of variables declaration//GEN-END:variables
}
