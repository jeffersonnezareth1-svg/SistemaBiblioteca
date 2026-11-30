package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import modelo.RegistroEliminado;
import util.Conexion;

/**
 * Consulta los registros marcados como eliminados (borrado lógico) de cada
 * módulo. Solo lectura: lo usa la opción de administrador
 * "Registros eliminados".
 *
 * <p>Cada consulta devuelve las mismas columnas: {@code descripcion},
 * {@code detalle}, {@code fecha_eliminacion}, {@code eliminado_por} y
 * {@code motivo}.</p>
 *
 * @author Guashpa Gualli Jefferson Nezareth
 * @version 1.0
 */
public class EliminadoDAO {

    private static final String SQL_LIBROS =
            "SELECT titulo AS descripcion, "
            + "CONCAT('ISBN ', isbn, ' | ', editorial, ' | ', anio_publicacion, ' | ', genero) AS detalle, "
            + "fecha_eliminacion, eliminado_por, motivo_eliminacion AS motivo "
            + "FROM libro WHERE eliminado = TRUE ORDER BY fecha_eliminacion DESC";

    private static final String SQL_AUTORES =
            "SELECT CONCAT(nombres, ' ', apellidos) AS descripcion, nacionalidad AS detalle, "
            + "fecha_eliminacion, eliminado_por, NULL AS motivo "
            + "FROM autor WHERE eliminado = TRUE ORDER BY fecha_eliminacion DESC";

    private static final String SQL_LECTORES =
            "SELECT CONCAT(nombres, ' ', apellidos) AS descripcion, "
            + "CONCAT('Cédula ', cedula, ' | ', correo) AS detalle, "
            + "fecha_eliminacion, eliminado_por, NULL AS motivo "
            + "FROM lector WHERE eliminado = TRUE ORDER BY fecha_eliminacion DESC";

    private static final String SQL_PRESTAMOS =
            "SELECT CONCAT(l.titulo, ' - ', r.nombres, ' ', r.apellidos) AS descripcion, "
            + "CONCAT('Prestado el ', DATE_FORMAT(p.fecha_prestamo, '%d/%m/%Y'), ' | límite ', "
            + "DATE_FORMAT(p.fecha_limite, '%d/%m/%Y'), ' | ', p.estado) AS detalle, "
            + "p.fecha_eliminacion, p.eliminado_por, NULL AS motivo "
            + "FROM prestamo p JOIN libro l ON l.id_libro = p.id_libro "
            + "JOIN lector r ON r.id_lector = p.id_lector "
            + "WHERE p.eliminado = TRUE ORDER BY p.fecha_eliminacion DESC";

    private static final String SQL_DEVOLUCIONES =
            "SELECT CONCAT(l.titulo, ' - ', r.nombres, ' ', r.apellidos) AS descripcion, "
            + "CONCAT('Devuelto el ', DATE_FORMAT(d.fecha_devolucion, '%d/%m/%Y'), ' | ', d.estado_libro, "
            + "' | multa $', d.multa) AS detalle, "
            + "d.fecha_eliminacion, d.eliminado_por, NULL AS motivo "
            + "FROM devolucion d JOIN prestamo p ON p.id_prestamo = d.id_prestamo "
            + "JOIN libro l ON l.id_libro = p.id_libro "
            + "JOIN lector r ON r.id_lector = p.id_lector "
            + "WHERE d.eliminado = TRUE ORDER BY d.fecha_eliminacion DESC";

    /**
     * Crea el DAO de registros eliminados.
     */
    public EliminadoDAO() {
    }

    /**
     * @return libros eliminados, del más reciente al más antiguo
     * @throws SQLException si ocurre un error con la base de datos
     */
    public List<RegistroEliminado> listarLibros() throws SQLException {
        return consultar(SQL_LIBROS);
    }

    /**
     * @return autores eliminados
     * @throws SQLException si ocurre un error con la base de datos
     */
    public List<RegistroEliminado> listarAutores() throws SQLException {
        return consultar(SQL_AUTORES);
    }

    /**
     * @return lectores eliminados
     * @throws SQLException si ocurre un error con la base de datos
     */
    public List<RegistroEliminado> listarLectores() throws SQLException {
        return consultar(SQL_LECTORES);
    }

    /**
     * @return préstamos eliminados
     * @throws SQLException si ocurre un error con la base de datos
     */
    public List<RegistroEliminado> listarPrestamos() throws SQLException {
        return consultar(SQL_PRESTAMOS);
    }

    /**
     * @return devoluciones eliminadas
     * @throws SQLException si ocurre un error con la base de datos
     */
    public List<RegistroEliminado> listarDevoluciones() throws SQLException {
        return consultar(SQL_DEVOLUCIONES);
    }

    /**
     * Ejecuta una de las consultas y convierte las filas.
     *
     * @param sql consulta con las cinco columnas comunes
     * @return registros eliminados
     * @throws SQLException si ocurre un error con la base de datos
     */
    private List<RegistroEliminado> consultar(String sql) throws SQLException {
        List<RegistroEliminado> lista = new ArrayList<>();
        try (Connection cn = Conexion.getConexion();
                PreparedStatement ps = cn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Timestamp fecha = rs.getTimestamp("fecha_eliminacion");
                lista.add(new RegistroEliminado(rs.getString("descripcion"), rs.getString("detalle"),
                        fecha == null ? null : fecha.toLocalDateTime(),
                        rs.getString("eliminado_por"), rs.getString("motivo")));
            }
        }
        return lista;
    }
}
