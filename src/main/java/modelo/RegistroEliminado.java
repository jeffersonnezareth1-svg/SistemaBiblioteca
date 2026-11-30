package modelo;

import java.time.LocalDateTime;

/**
 * Fila de la consulta de registros eliminados (borrado lógico) que ve el
 * administrador. Es común a todos los módulos: describe el registro con
 * texto, sin mostrar su identificador de base de datos.
 *
 * @author Guashpa Gualli Jefferson Nezareth
 * @version 1.0
 */
public class RegistroEliminado {

    private final String descripcion;
    private final String detalle;
    private final LocalDateTime fechaEliminacion;
    private final String eliminadoPor;
    private final String motivo;

    /**
     * Crea el registro.
     *
     * @param descripcion texto principal (título, nombre, etc.)
     * @param detalle datos adicionales del registro
     * @param fechaEliminacion fecha y hora en que se eliminó
     * @param eliminadoPor usuario que lo eliminó
     * @param motivo motivo escrito al eliminar (puede ser {@code null})
     */
    public RegistroEliminado(String descripcion, String detalle, LocalDateTime fechaEliminacion,
            String eliminadoPor, String motivo) {
        this.descripcion = descripcion;
        this.detalle = detalle;
        this.fechaEliminacion = fechaEliminacion;
        this.eliminadoPor = eliminadoPor;
        this.motivo = motivo;
    }

    /**
     * @return texto principal del registro
     */
    public String getDescripcion() {
        return descripcion;
    }

    /**
     * @return datos adicionales del registro
     */
    public String getDetalle() {
        return detalle;
    }

    /**
     * @return fecha y hora de eliminación
     */
    public LocalDateTime getFechaEliminacion() {
        return fechaEliminacion;
    }

    /**
     * @return usuario que lo eliminó
     */
    public String getEliminadoPor() {
        return eliminadoPor;
    }

    /**
     * @return motivo escrito al eliminar, o {@code null}
     */
    public String getMotivo() {
        return motivo;
    }
}
