package controlador;

import dao.ConfiguracionMultaDAO;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.regex.Pattern;
import modelo.ConfiguracionMulta;
import util.ErrorBD;
import util.Respuesta;
import util.Resultado;
import util.Sesion;

/**
 * Controlador de la configuración de multas (opción solo para el
 * administrador).
 *
 * <p>Permite consultar y cambiar el valor por día de retraso y los recargos
 * por libro dañado o perdido. El módulo Devolución usa estos valores al
 * calcular la multa.</p>
 *
 * @author Guashpa Gualli Jefferson Nezareth
 * @version 1.0
 */
public class ConfiguracionMultaController {

    /** Valor máximo permitido para cualquier tarifa (USD). */
    public static final BigDecimal VALOR_MAXIMO = new BigDecimal("1000.00");

    /** Nombre del campo valor por día en el formulario. */
    public static final String CAMPO_POR_DIA = "multaPorDia";
    /** Nombre del campo recargo por libro dañado en el formulario. */
    public static final String CAMPO_DANADO = "recargoDanado";
    /** Nombre del campo recargo por libro perdido en el formulario. */
    public static final String CAMPO_PERDIDO = "recargoPerdido";

    /** Número con hasta 4 enteros y 2 decimales, con punto o coma. */
    private static final Pattern VALOR_VALIDO = Pattern.compile("\\d{1,4}([.,]\\d{1,2})?");

    private final ConfiguracionMultaDAO dao;

    /**
     * Crea el controlador con el DAO real.
     */
    public ConfiguracionMultaController() {
        this(new ConfiguracionMultaDAO());
    }

    /**
     * Crea el controlador con un DAO dado (útil en pruebas unitarias).
     *
     * @param dao DAO de la configuración de multas
     */
    public ConfiguracionMultaController(ConfiguracionMultaDAO dao) {
        this.dao = dao;
    }

    /**
     * Obtiene la configuración vigente.
     *
     * @return resultado con la configuración, o el mensaje de error
     */
    public Resultado<ConfiguracionMulta> obtenerConfiguracion() {
        try {
            return Resultado.ok(dao.obtener());
        } catch (SQLException e) {
            return Resultado.error(ErrorBD.mensaje("leer la configuración de multas", e), null);
        }
    }

    /**
     * Guarda la configuración de multas. Solo el administrador puede hacerlo.
     *
     * @param multaPorDia valor por día de retraso
     * @param recargoDanado recargo si el libro vuelve dañado
     * @param recargoPerdido recargo si el libro se perdió
     * @return respuesta exitosa o el error encontrado
     */
    public Respuesta guardarConfiguracion(String multaPorDia, String recargoDanado, String recargoPerdido) {
        if (!Sesion.esAdministrador()) {
            return Respuesta.error("Solo el administrador puede configurar las multas");
        }
        String error = validarValor(multaPorDia, "El valor por día de retraso");
        if (error != null) {
            return Respuesta.error(error, CAMPO_POR_DIA);
        }
        error = validarValor(recargoDanado, "El recargo por libro dañado");
        if (error != null) {
            return Respuesta.error(error, CAMPO_DANADO);
        }
        error = validarValor(recargoPerdido, "El recargo por libro perdido");
        if (error != null) {
            return Respuesta.error(error, CAMPO_PERDIDO);
        }
        ConfiguracionMulta c = new ConfiguracionMulta(convertir(multaPorDia), convertir(recargoDanado),
                convertir(recargoPerdido));
        try {
            if (dao.guardar(c, Sesion.nombreUsuario())) {
                return Respuesta.ok("Configuración de multas guardada. Se aplicará a las próximas devoluciones");
            }
            return Respuesta.error("No se pudo guardar la configuración de multas");
        } catch (SQLException e) {
            return Respuesta.error(ErrorBD.mensaje("guardar la configuración de multas", e));
        }
    }

    /**
     * Valida una tarifa: obligatoria, número no negativo con hasta 2
     * decimales y no mayor a {@link #VALOR_MAXIMO}.
     *
     * @param valor texto escrito
     * @param nombre nombre de la tarifa para el mensaje
     * @return mensaje de error o {@code null} si es válida
     */
    public String validarValor(String valor, String nombre) {
        if (valor == null || valor.isBlank()) {
            return nombre + " es obligatorio";
        }
        if (!VALOR_VALIDO.matcher(valor.trim()).matches()) {
            return nombre + " debe ser un número no negativo con hasta 2 decimales (ej. 0.50)";
        }
        if (convertir(valor).compareTo(VALOR_MAXIMO) > 0) {
            return nombre + " no puede superar $" + VALOR_MAXIMO.toPlainString();
        }
        return null;
    }

    /**
     * Convierte un texto ya validado en valor monetario de 2 decimales.
     *
     * @param valor texto con punto o coma decimal
     * @return valor con escala 2
     */
    private BigDecimal convertir(String valor) {
        return new BigDecimal(valor.trim().replace(',', '.')).setScale(2);
    }
}
