package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import modelo.ConfiguracionMulta;
import util.Conexion;

/**
 * Acceso a datos de la tabla {@code configuracion_multa} (una sola fila).
 *
 * @author Guashpa Gualli Jefferson Nezareth
 * @version 1.0
 */
public class ConfiguracionMultaDAO {

    private static final String SQL_OBTENER =
            "SELECT multa_por_dia, recargo_danado, recargo_perdido, fecha_actualizacion, actualizado_por "
            + "FROM configuracion_multa WHERE id_configuracion = 1";

    private static final String SQL_GUARDAR =
            "INSERT INTO configuracion_multa (id_configuracion, multa_por_dia, recargo_danado, "
            + "recargo_perdido, fecha_actualizacion, actualizado_por) VALUES (1, ?, ?, ?, NOW(), ?) "
            + "ON DUPLICATE KEY UPDATE multa_por_dia = VALUES(multa_por_dia), "
            + "recargo_danado = VALUES(recargo_danado), recargo_perdido = VALUES(recargo_perdido), "
            + "fecha_actualizacion = NOW(), actualizado_por = VALUES(actualizado_por)";

    /**
     * Crea el DAO de la configuración de multas.
     */
    public ConfiguracionMultaDAO() {
    }

    /**
     * Lee la configuración de multas. Si la tabla está vacía devuelve los
     * valores iniciales del sistema.
     *
     * @return configuración vigente
     * @throws SQLException si ocurre un error con la base de datos
     */
    public ConfiguracionMulta obtener() throws SQLException {
        try (Connection cn = Conexion.getConexion();
                PreparedStatement ps = cn.prepareStatement(SQL_OBTENER);
                ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) {
                return new ConfiguracionMulta();
            }
            ConfiguracionMulta c = new ConfiguracionMulta(rs.getBigDecimal("multa_por_dia"),
                    rs.getBigDecimal("recargo_danado"), rs.getBigDecimal("recargo_perdido"));
            Timestamp fecha = rs.getTimestamp("fecha_actualizacion");
            c.setFechaActualizacion(fecha == null ? null : fecha.toLocalDateTime());
            c.setActualizadoPor(rs.getString("actualizado_por"));
            return c;
        }
    }

    /**
     * Guarda la configuración de multas.
     *
     * @param c valores nuevos
     * @param usuario usuario que hace el cambio
     * @return {@code true} si se guardó
     * @throws SQLException si ocurre un error con la base de datos
     */
    public boolean guardar(ConfiguracionMulta c, String usuario) throws SQLException {
        try (Connection cn = Conexion.getConexion();
                PreparedStatement ps = cn.prepareStatement(SQL_GUARDAR)) {
            ps.setBigDecimal(1, c.getMultaPorDia());
            ps.setBigDecimal(2, c.getRecargoDanado());
            ps.setBigDecimal(3, c.getRecargoPerdido());
            ps.setString(4, usuario);
            return ps.executeUpdate() > 0;
        }
    }
}
