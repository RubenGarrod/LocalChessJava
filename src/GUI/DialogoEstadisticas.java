package GUI;

import img.Imagenes;
import java.io.File;
import java.io.IOException;
import model.usuarios.Usuario;
import model.usuarios.GestorUsuarios;
import javax.swing.table.DefaultTableModel;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts.FontName;

/**
 * Diálogo que muestra las estadísticas de todos los usuarios registrados en el
 * juego. Presenta una tabla con información detallada sobre el rendimiento de
 * cada jugador, incluyendo partidas jugadas, ganadas, perdidas y porcentaje de
 * victorias.
 *
 *
 * @author Rubén García Rodríguez
 * @version 2.0
 * @see model.usuarios.Usuario
 * @see model.usuarios.GestorUsuarios
 * @see javax.swing.JDialog
 */
public class DialogoEstadisticas extends javax.swing.JDialog {

    private final VentanaPrincipal principal;
    private DefaultTableModel modeloTabla;

    /**
     * Constructor del diálogo de estadísticas. Inicializa y configura los
     * componentes visuales, carga los textos según el idioma actual y muestra
     * los datos de los usuarios.
     *
     * @param parent Ventana principal desde la que se invoca el diálogo
     * @param modal true si el diálogo debe ser modal, false en caso contrario
     */
    public DialogoEstadisticas(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        this.principal = (VentanaPrincipal) parent;
        initComponents();
        inicializarTabla();
        cargarTextos();
        cargarDatos();
    }

    /**
     * Método que inicializa el modelo de la tabla con las columnas necesarias y
     * establece sus propiedades, como la no editabilidad de las celdas y el
     * ordenamiento automático.
     */
    private void inicializarTabla() {
        modeloTabla = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false; //que las celdas no sean editables pero si se pueda seleccionar una fila para que se vea mejor, 
                //si pongo enabled false no se puede seleccionar una fila para seguir bien los datos
            }
        };
        tablaEstadisticas.setModel(modeloTabla);
        tablaEstadisticas.setAutoCreateRowSorter(true);  //para que se pueda ordenar por columnas
    }

    /**
     * Carga los textos i18n en los componentes del diálogo. Utiliza el
     * ResourceBundle de la ventana principal para obtener los textos en el
     * idioma actual.
     */
    private void cargarTextos() {
        setTitle(principal.bundle.getString("estadisticas.titulo"));
        lbEstadisticas.setText(principal.bundle.getString("estadisticas.titulo"));
        modeloTabla.addColumn(principal.bundle.getString("estadisticas.columna.nombre"));
        modeloTabla.addColumn(principal.bundle.getString("estadisticas.columna.jugadas"));
        modeloTabla.addColumn(principal.bundle.getString("estadisticas.columna.ganadas"));
        modeloTabla.addColumn(principal.bundle.getString("estadisticas.columna.empatadas"));
        modeloTabla.addColumn(principal.bundle.getString("estadisticas.columna.perdidas"));
        modeloTabla.addColumn(principal.bundle.getString("estadisticas.columna.winrate"));
        btnExportarPDF.setText(principal.bundle.getString("estadisticas.exportar.titulo"));
    }

    /**
     * Carga los datos de los usuarios en la tabla de estadísticas. Obtiene la
     * lista de usuarios del GestorUsuarios, calcula sus estadísticas y las
     * muestra en la tabla. Ajusta el ancho de las columnas para una mejor
     * visualización.
     */
    private void cargarDatos() {
        //limpieza
        modeloTabla.setRowCount(0);

        //recarga de usuarios desde el archivo
        List<Usuario> usuarios = GestorUsuarios.cargarUsuarios();

        // se añaden a la tabla
        for (Usuario usuario : usuarios) {
            Object[] fila = {
                usuario.getNombre(),
                usuario.getPartidasJugadas(),
                usuario.getPartidasGanadas(),
                usuario.getPartidasEmpatadas(),
                usuario.getPartidasPerdidas(),
                String.format("%.1f%%", usuario.getPorcentajeVictorias())
            };
            modeloTabla.addRow(fila);
        }
    }

    /**
     * Método que actualiza las estadísticas mostradas en la tabla. Al ser
     * público permite refrescar los datos de la tabla desde otras partes del
     * programa cuando sea necesario, por ejemplo, después de finalizar una
     * partida.
     */
    public void actualizarEstadisticas() {
        cargarDatos();
    }

    /**
     * Este método genera un documento PDF con la tabla de estadisticas de los
     * usuarios de la app. Se utiliza PDFBox para la generación del documento.
     *
     * @throws IOException Si ocurre un error durante la creación del documento
     * PDF o al guardarlo en el sistema de archivos.
     *
     * @see org.apache.pdfbox.pdmodel.PDDocument
     * @see org.apache.pdfbox.pdmodel.PDPage
     * @see org.apache.pdfbox.pdmodel.PDPageContentStream
     * @see javax.swing.JFileChooser
     */
    private void exportarEstadisticas() {
        try {
            PDDocument document = new PDDocument();
            PDPage page = new PDPage();
            document.addPage(page);

            PDPageContentStream contentStream = new PDPageContentStream(document, page);

            float y = page.getMediaBox().getHeight() - 50;
            float x = 50;

            FontName fuente = FontName.HELVETICA_BOLD;
            PDType1Font font = new PDType1Font(fuente);
            contentStream.setFont(font, 12);

            java.util.ArrayList<String> lineas = new java.util.ArrayList<>();
            lineas.add(String.format("%-20s %-15s %-15s %-15s %-15s %-15s",
                    principal.bundle.getString("estadisticas.columna.nombre"),
                    principal.bundle.getString("estadisticas.columna.jugadas"),
                    principal.bundle.getString("estadisticas.columna.ganadas"),
                    principal.bundle.getString("estadisticas.columna.empatadas"),
                    principal.bundle.getString("estadisticas.columna.perdidas"),
                    principal.bundle.getString("estadisticas.columna.winrate")));

            for (int i = 0; i < tablaEstadisticas.getRowCount(); i++) {
                lineas.add(String.format("%-30s %-20s %-25s %-25s %-25s %-25s",
                        tablaEstadisticas.getValueAt(i, 0),
                        tablaEstadisticas.getValueAt(i, 1),
                        tablaEstadisticas.getValueAt(i, 2),
                        tablaEstadisticas.getValueAt(i, 3),
                        tablaEstadisticas.getValueAt(i, 4),
                        tablaEstadisticas.getValueAt(i, 5)));
            }

            for (String linea : lineas) {
                contentStream.beginText();
                contentStream.newLineAtOffset(x, y);
                contentStream.showText(linea);
                contentStream.endText();
                y -= 20; //espaciado
            }

            contentStream.close();

            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle(principal.bundle.getString("estadisticas.exportar.titulo"));
            UIManager.put("FileChooser.saveButtonText", principal.bundle.getString("estadisticas.exportar.guardar"));
            SwingUtilities.updateComponentTreeUI(fileChooser);

            Imagenes img = new Imagenes();
            if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                String ruta = fileChooser.getSelectedFile().getAbsolutePath();
                if (!ruta.toLowerCase().endsWith(".pdf")) {
                    ruta += ".pdf";
                }
                document.save(new File(ruta));
                JOptionPane.showMessageDialog(this,
                        principal.bundle.getString("estadisticas.exportar.exito"),
                        principal.bundle.getString("estadisticas.exportar.titulo"),
                        JOptionPane.INFORMATION_MESSAGE,
                        img.getInfo1());
            }

            document.close();

        } catch (IOException e) {
            Imagenes img = new Imagenes();
            JOptionPane.showMessageDialog(this,
                    principal.bundle.getString("estadisticas.exportar.error"),
                    principal.bundle.getString("error.titulo"),
                    JOptionPane.ERROR_MESSAGE,
                    img.getAviso2());
            e.printStackTrace();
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

        lbEstadisticas = new javax.swing.JLabel();
        scrollTabla = new javax.swing.JScrollPane();
        tablaEstadisticas = new javax.swing.JTable();
        btnExportarPDF = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setResizable(false);

        lbEstadisticas.setFont(new java.awt.Font("Segoe UI", 0, 36)); // NOI18N
        lbEstadisticas.setText("jLabel1");

        tablaEstadisticas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        scrollTabla.setViewportView(tablaEstadisticas);

        btnExportarPDF.setText("jButton1");
        btnExportarPDF.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExportarPDFActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(19, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(lbEstadisticas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(scrollTabla, javax.swing.GroupLayout.DEFAULT_SIZE, 443, Short.MAX_VALUE)
                    .addComponent(btnExportarPDF, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(20, 20, 20))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(lbEstadisticas, javax.swing.GroupLayout.PREFERRED_SIZE, 69, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(scrollTabla, javax.swing.GroupLayout.PREFERRED_SIZE, 319, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnExportarPDF)
                .addGap(0, 16, Short.MAX_VALUE))
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnExportarPDFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportarPDFActionPerformed
        exportarEstadisticas();
    }//GEN-LAST:event_btnExportarPDFActionPerformed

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
            java.util.logging.Logger.getLogger(DialogoEstadisticas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(DialogoEstadisticas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(DialogoEstadisticas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(DialogoEstadisticas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                DialogoEstadisticas dialog = new DialogoEstadisticas(new javax.swing.JFrame(), true);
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
    private javax.swing.JButton btnExportarPDF;
    private javax.swing.JLabel lbEstadisticas;
    private javax.swing.JScrollPane scrollTabla;
    private javax.swing.JTable tablaEstadisticas;
    // End of variables declaration//GEN-END:variables
}
