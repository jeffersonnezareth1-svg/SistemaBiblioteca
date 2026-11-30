package modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Valores con los que se calcula la multa de una devolución
 * (tabla {@code configuracion_multa}).
 *
 * <p>Multa = días de retraso × {@link #getMultaPorDia()} + recargo según el
 * estado del libro (dañado o perdido). Solo el administrador puede
 * cambiarlos.</p>
 *
 * @author Guashpa Gualli Jefferson Nezareth
 * @version 1.0
 */
public class ConfiguracionMulta {

    /** Valor inicial por día de retraso. */
    public static final BigDecimal MULTA_POR_DIA_INICIAL = new BigDecimal("0.50");
    /** Recargo inicial si el libro vuelve dañado. */
    public static final BigDecimal RECARGO_DANADO_INICIAL = new BigDecimal("5.00");
    /** Recargo inicial si el libro se perdió. */
    public static final BigDecimal RECARGO_PERDIDO_INICIAL = new BigDecimal("20.00");

    private BigDecimal multaPorDia;
    private BigDecimal recargoDanado;
    private BigDecimal recargoPerdido;
    private LocalDateTime fechaActualizacion;
    private String actualizadoPor;

    /**
     * Crea la configuración con los valores iniciales del sistema.
     */
    public ConfiguracionMulta() {
        this(MULTA_POR_DIA_INICIAL, RECARGO_DANADO_INICIAL, RECARGO_PERDIDO_INICIAL);
    }

    /**
     * Crea la configuración con valores dados.
     *
     * @param multaPorDia valor por cada día de retraso
     * @param recargoDanado recargo si el libro vuelve dañado
     * @param recargoPerdido recargo si el libro se perdió
     */
    public ConfiguracionMulta(BigDecimal multaPorDia, BigDecimal recargoDanado, BigDecimal recargoPerdido) {
        this.multaPorDia = multaPorDia;
        this.recargoDanado = recargoDanado;
        this.recargoPerdido = recargoPerdido;
    }

    /**
     * @return valor por cada día de retraso
     */
    public BigDecimal getMultaPorDia() {
        return multaPorDia;
    }

    /**
     * @param multaPorDia valor por cada día de retraso
     */
    public void setMultaPorDia(BigDecimal multaPorDia) {
        this.multaPorDia = multaPorDia;
    }

    /**
     * @return recargo si el libro vuelve dañado
     */
    public BigDecimal getRecargoDanado() {
        return recargoDanado;
    }

    /**
     * @param recargoDanado recargo si el libro vuelve dañado
     */
    public void setRecargoDanado(BigDecimal recargoDanado) {
        this.recargoDanado = recargoDanado;
    }

    /**
     * @return recargo si el libro se perdió
     */
    public BigDecimal getRecargoPerdido() {
        return recargoPerdido;
    }

    /**
     * @param recargoPerdido recargo si el libro se perdió
     */
    public void setRecargoPerdido(BigDecimal recargoPerdido) {
        this.recargoPerdido = recargoPerdido;
    }

    /**
     * @return fecha del último cambio, o {@code null} si no se conoce
     */
    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }

    /**
     * @param fechaActualizacion fecha del último cambio
     */
    public void setFechaActualizacion(LocalDateTime fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }

    /**
     * @return usuario que hizo el último cambio
     */
    public String getActualizadoPor() {
        return actualizadoPor;
    }

    /**
     * @param actualizadoPor usuario que hizo el último cambio
     */
    public void setActualizadoPor(String actualizadoPor) {
        this.actualizadoPor = actualizadoPor;
    }

    /**
     * Texto corto para mostrar las tarifas en pantalla.
     *
     * @return descripción de las tarifas
     */
    public String descripcion() {
        return "Multa: $" + multaPorDia.toPlainString() + " por día de retraso, + $"
                + recargoDanado.toPlainString() + " si está dañado, + $"
                + recargoPerdido.toPlainString() + " si se perdió.";
    }
}
