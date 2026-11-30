package util;

import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Traduce los errores de base de datos a mensajes para el usuario.
 *
 * <p>Los controladores atrapan las {@link SQLException} de los DAO y usan esta
 * clase para obtener un mensaje sencillo; el detalle técnico se escribe en el
 * registro (consola) y no llega a las ventanas.</p>
 *
 * @author Guashpa Gualli Jefferson Nezareth
 * @version 1.0
 */
public final class ErrorBD {

    private static final Logger LOG = Logger.getLogger(ErrorBD.class.getName());

    /**
     * Constructor privado: la clase solo expone métodos estáticos.
     */
    private ErrorBD() {
    }

    /**
     * Registra el error y devuelve el mensaje para el usuario.
     *
     * @param accion lo que se intentaba hacer, por ejemplo
     * "cargar los libros"
     * @param e excepción producida por el DAO
     * @return mensaje para mostrar en la ventana
     */
    public static String mensaje(String accion, SQLException e) {
        LOG.log(Level.WARNING, "Error de base de datos al " + accion, e);
        return "No se pudo " + accion + ". Verifique la conexión con la base de datos.";
    }
}
