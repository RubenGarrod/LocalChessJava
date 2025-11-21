package i18n;

import java.io.*;
import java.util.Locale;

/**
 * Es una clase estática que gestiona la persistencia del idioma de la
 * aplicación. Permite guardar y cargar la configuración de idioma entre
 * ejecuciones.
 *
 * @author ruben
 * @version 1.0
 */
public class GestorIdioma {

    private static final String IDIOMA = "idioma.txt";

    /**
     * Guarda el idioma actual en el archivo de texto idioma.txt.
     *
     * @param idiomaActual Locale que representa el idioma a guardar
     */
    public static void guardarIdioma(Locale idiomaActual) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(IDIOMA))) {
            writer.write(idiomaActual.toLanguageTag()); //como idiomaActual es un objeto locale extraemos el tag 
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Carga el idioma guardado del archivo txt.
     *
     * @return Locale que representa el idioma guardado o el idioma por defecto
     */
    public static Locale cargarIdioma() {
        File archivo = new File(IDIOMA);
        if (archivo.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(archivo))) {
                String idioma = reader.readLine();
                if (idioma != null && !idioma.isEmpty()) {
                    return Locale.forLanguageTag(idioma);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return Locale.forLanguageTag("es"); //si no hay archivo pues en español
    }
}
