package preferencias;

import java.awt.Color;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

/**
 * Gestiona las preferencias de la aplicación, tema y color. Esta clase
 * proporciona funcionalidad para guardar y cargar las preferencias del usuario
 * entre sesiones.
 *
 * @author Rubén García Rodríguez
 * @version 1.0
 */
public class GestorPreferencias {

    private static final String PREFE = "preferencias.prefe";

    /**
     * Clase estática que representa las preferencias del usuario. Almacena la
     * configuración visual de la aplicación.
     */
    public static class Preferencias implements Serializable {

        private static final long serialVersionUID = 1L;

        private String temaUI;
        private Color colorCasillas;

        /**
         * Constructor que inicializa las preferencias con valores por defecto.
         * Establece el tema claro de MacOS y color gris oscuro para las
         * casillas.
         */
        public Preferencias() {
            //por defecto
            this.temaUI = "com.formdev.flatlaf.themes.FlatMacLightLaf";
            this.colorCasillas = Color.DARK_GRAY;
        }

        /**
         *
         * @return el temaUI
         */
        public String getTemaUI() {
            return temaUI;
        }

        /**
         *
         * @param temaUI el String que referencia al tema de FlatLaf
         */
        public void setTemaUI(String temaUI) {
            this.temaUI = temaUI;
        }

        /**
         *
         * @return el Color de las casillas
         */
        public Color getColorCasillas() {
            return colorCasillas;
        }

        /**
         *
         * @param colorCasillas
         */
        public void setColorCasillas(Color colorCasillas) {
            this.colorCasillas = colorCasillas;
        }
    }

    /**
     * Guarda las preferencias en el archivo .prefe.
     *
     * @param prefs Preferencias a guardar
     */
    public static void guardarPreferencias(Preferencias prefs) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(PREFE))) {
            oos.writeObject(prefs);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Carga las preferencias desde el archivo .prefe. Si no existe el archivo o
     * hay un error, pone las preferencias por defecto.
     *
     * @return Preferencias cargadas o nuevas preferencias por defecto
     */
    public static Preferencias cargarPreferencias() {
        File archivo = new File(PREFE);
        if (archivo.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(archivo))) {
                return (Preferencias) ois.readObject();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return new Preferencias(); // Retornar preferencias por defecto si no existe el archivo
    }
}
