package model.usuarios;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase estática para el manejo y persistencia de usuarios del juego. Esta
 * clase proporciona funcionalidad para crear, cargar, guardar y gestionar
 * usuarios, manteniendo sus estadísticas y datos persistentes.
 *
 * @author ruben
 * @version 1.0
 */
public class GestorUsuarios {

    private static final String USERS = "usuarios.users";
    private static List<Usuario> usuarios;

    /**
     * Inicializa la lista de usuarios. Si no existen usuarios guardados, crea
     * dos usuarios por defecto.
     */
    static {
        usuarios = cargarUsuarios();
        if (usuarios.isEmpty()) {
            usuarios.add(new Usuario("Jugador1", true));
            usuarios.add(new Usuario("Jugador2", false));
            guardarUsuarios();
        }
    }

    /**
     * Obtiene una copia de la lista de todos los usuarios registrados.
     *
     * @return Lista de usuarios registrados
     */
    public static List<Usuario> getUsuarios() {
        return new ArrayList<>(usuarios);
    }

    /**
     * Verifica si ya existe un usuario con el nombre especificado.
     *
     * @param nombre Nombre a verificar
     * @return true si ya existe un usuario con ese nombre, false en caso
     * contrario
     */
    public static boolean existeUsuario(String nombre) {
        for (Usuario u : usuarios) {
            if (u.getNombre().equalsIgnoreCase(nombre)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Agrega un nuevo usuario al sistema. Verifica que no exista un usuario con
     * el mismo nombre antes de agregarlo.
     *
     * @param usuario Usuario a agregar
     * @return true si el usuario fue agregado exitosamente, false si ya existe
     */
    public static boolean agregarUsuario(Usuario usuario) {
        if (existeUsuario(usuario.getNombre())) {
            return false;
        }
        usuarios.add(usuario);
        return guardarUsuarios();
    }

    /**
     * Busca un usuario por su nombre.
     *
     * @param nombre Nombre del usuario a buscar
     * @return Usuario encontrado o null si no existe
     */
    public static Usuario buscarUsuario(String nombre) {
        for (Usuario u : usuarios) {
            if (u.getNombre().equalsIgnoreCase(nombre)) {
                return u;
            }
        }
        return null;
    }

    /**
     * Carga la lista de usuarios desde el archivo. Si el archivo no existe o
     * hay un error, retorna una lista vacía.
     *
     * @return Lista de usuarios cargados del archivo
     */
    public static List<Usuario> cargarUsuarios() {
        File archivo = new File(USERS);
        if (archivo.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(archivo))) {
                List<Usuario> usuariosCargados = (List<Usuario>) ois.readObject();
                /*System.out.println("=== ESTADISTICAS ANTERIORES (LA CARGA) ===");
                for (Usuario u : usuariosCargados) {
                    System.out.println(u.getNombre() + ": G=" + u.getPartidasGanadas()
                            + ", P=" + u.getPartidasPerdidas() + ", T=" + u.getPartidasJugadas());
                }*/
                return usuariosCargados;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return new ArrayList<>();
    }

    /**
     * Actualiza los datos de un usuario existente o lo agrega si no existe.
     * Este método es crucial para mantener las estadísticas actualizadas
     * después de cada partida.
     *
     * @param usuarioNuevo Usuario con los datos actualizados
     * @return true si la actualización fue exitosa, false en caso contrario
     */
    public static boolean actualizarUsuario(Usuario usuarioNuevo) {
        /*System.out.println("=== ACTUALIZACION DE ESTATS ===");
        System.out.println("Estado actual: G=" + usuario.getPartidasGanadas()
                + ", P=" + usuario.getPartidasPerdidas()
                + ", E=" + usuario.getPartidasEmpatadas()
                + ", T=" + usuario.getPartidasJugadas());*/

        boolean encontrado = false;
        for (int i = 0; i < usuarios.size(); i++) {
            Usuario usuarioExistente = usuarios.get(i);
            if (usuarioExistente.getNombre().equals(usuarioNuevo.getNombre())) {
                //si los empates del nuevo son mayores que 0 (o valdria =1 tambien) se registra un empate
                if (usuarioNuevo.getPartidasEmpatadas() > 0) {
                    usuarioExistente.registrarEmpate();
                }//lo mismo para victorias y derrotas
                else if (usuarioNuevo.getPartidasGanadas() > 0) {
                    usuarioExistente.registrarVictoria();
                } else if (usuarioNuevo.getPartidasPerdidas() > 0) {
                    usuarioExistente.registrarDerrota();
                }
                encontrado = true;
                break;
            }
        }
        // Guardar los cambios
        boolean guardadoExitoso = guardarUsuarios();
        if (guardadoExitoso) {
            /*if (guardadoExitoso) {
            Usuario usuarioActualizado = buscarUsuario(usuarioNuevo.getNombre());
            System.out.println("\nCON LO QUE SE GUARDO: G=" + usuarioActualizado.getPartidasGanadas()
                    + ", P=" + usuarioActualizado.getPartidasPerdidas()
                    + ", E=" + usuarioActualizado.getPartidasEmpatadas()
                    + ", T=" + usuarioActualizado.getPartidasJugadas());
        }*/

        }

        return guardadoExitoso;
    }

    /**
     * Guarda la lista actual de usuarios en el archivo. Este método es privado
     * ya que solo debe ser llamado internamente cuando se realizan cambios en
     * la lista de usuarios.
     *
     * @return true si el guardado fue exitoso, false en caso contrario
     */
    private static boolean guardarUsuarios() {
        //File archivo = new File(USERS);
        //System.out.println("Guardando en: " + archivo.getAbsolutePath());
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(USERS))) {
            /* System.out.println("===LOG DE GUARDADO ===");
            for (Usuario u : usuarios) {
                System.out.println(u.getNombre() + ": G=" + u.getPartidasGanadas()
                        + ", P=" + u.getPartidasPerdidas()
                        + ", E=" + u.getPartidasEmpatadas() // Añadimos los empates al log
                        + ", T=" + u.getPartidasJugadas());
            }*/
            oos.writeObject(usuarios);
            return true;
        } catch (Exception e) {
            System.out.println("Error al guardar usuarios: " + e.getMessage());
            return false;
        }
    }
}
