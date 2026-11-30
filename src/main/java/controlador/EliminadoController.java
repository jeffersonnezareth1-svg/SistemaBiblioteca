package controlador;

import dao.EliminadoDAO;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import modelo.RegistroEliminado;
import util.ErrorBD;
import util.Resultado;
import util.Sesion;

/**
 * Controlador de la consulta de registros eliminados (opción solo para el
 * administrador).
 *
 * <p>Los módulos usan borrado lógico: al eliminar, el registro se marca como
 * eliminado y deja de aparecer en las ventanas normales. Este controlador
 * permite al administrador consultarlos por módulo.</p>
 *
 * @author Guashpa Gualli Jefferson Nezareth
 * @version 1.0
 */
public class EliminadoController {

    /** Módulo Libros. */
    public static final String LIBROS = "Libros";
    /** Módulo Autores. */
    public static final String AUTORES = "Autores";
    /** Módulo Lectores. */
    public static final String LECTORES = "Lectores";
    /** Módulo Préstamos. */
    public static final String PRESTAMOS = "Préstamos";
    /** Módulo Devoluciones. */
    public static final String DEVOLUCIONES = "Devoluciones";

    /** Módulos que se pueden consultar, en el orden en que se muestran. */
    public static final List<String> MODULOS = Arrays.asList(LIBROS, AUTORES, LECTORES, PRESTAMOS, DEVOLUCIONES);

    private final EliminadoDAO dao;

    /**
     * Crea el controlador con el DAO real.
     */
    public EliminadoController() {
        this(new EliminadoDAO());
    }

    /**
     * Crea el controlador con un DAO dado (útil en pruebas unitarias).
     *
     * @param dao DAO de registros eliminados
     */
    public EliminadoController(EliminadoDAO dao) {
        this.dao = dao;
    }

    /**
     * Lista los registros eliminados de un módulo. Solo el administrador
     * puede consultarlos.
     *
     * @param modulo uno de {@link #MODULOS}
     * @return resultado con los registros, o el mensaje de error
     */
    public Resultado<List<RegistroEliminado>> listarEliminados(String modulo) {
        if (!Sesion.esAdministrador()) {
            return Resultado.error("Solo el administrador puede ver los registros eliminados",
                    new ArrayList<>());
        }
        try {
            return Resultado.ok(consultar(modulo));
        } catch (SQLException e) {
            return Resultado.error(ErrorBD.mensaje("cargar los registros eliminados", e), new ArrayList<>());
        }
    }

    /**
     * Elige la consulta según el módulo.
     *
     * @param modulo nombre del módulo
     * @return registros eliminados del módulo (vacío si no se reconoce)
     * @throws SQLException si ocurre un error con la base de datos
     */
    private List<RegistroEliminado> consultar(String modulo) throws SQLException {
        if (LIBROS.equals(modulo)) {
            return dao.listarLibros();
        }
        if (AUTORES.equals(modulo)) {
            return dao.listarAutores();
        }
        if (LECTORES.equals(modulo)) {
            return dao.listarLectores();
        }
        if (PRESTAMOS.equals(modulo)) {
            return dao.listarPrestamos();
        }
        if (DEVOLUCIONES.equals(modulo)) {
            return dao.listarDevoluciones();
        }
        return new ArrayList<>();
    }
}
