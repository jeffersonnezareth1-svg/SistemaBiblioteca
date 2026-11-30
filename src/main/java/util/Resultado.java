package util;

/**
 * Resultado de una consulta de la capa controlador.
 *
 * <p>Las vistas no conocen la base de datos ni sus excepciones: cuando piden
 * datos al controlador reciben un {@code Resultado} que indica si la consulta
 * fue exitosa, los datos obtenidos y, si hubo un problema, el mensaje que se
 * muestra al usuario. Complementa a {@link Respuesta}, que se usa en las
 * operaciones que no devuelven datos (registrar, modificar, eliminar).</p>
 *
 * @param <T> tipo de los datos devueltos
 * @author Guashpa Gualli Jefferson Nezareth
 * @version 1.0
 */
public final class Resultado<T> {

    private final boolean exitosa;
    private final T datos;
    private final String mensaje;

    /**
     * Crea un resultado. Se usa a través de {@link #ok(Object)} y
     * {@link #error(String, Object)}.
     *
     * @param exitosa {@code true} si la consulta se completó
     * @param datos datos obtenidos (o el valor por defecto si hubo error)
     * @param mensaje mensaje de error, o {@code null} si fue exitosa
     */
    private Resultado(boolean exitosa, T datos, String mensaje) {
        this.exitosa = exitosa;
        this.datos = datos;
        this.mensaje = mensaje;
    }

    /**
     * Crea un resultado exitoso.
     *
     * @param <T> tipo de los datos
     * @param datos datos obtenidos
     * @return resultado exitoso
     */
    public static <T> Resultado<T> ok(T datos) {
        return new Resultado<>(true, datos, null);
    }

    /**
     * Crea un resultado con error.
     *
     * @param <T> tipo de los datos
     * @param mensaje mensaje para el usuario
     * @param porDefecto valor que la vista puede usar igualmente (por ejemplo,
     * una lista vacía)
     * @return resultado con error
     */
    public static <T> Resultado<T> error(String mensaje, T porDefecto) {
        return new Resultado<>(false, porDefecto, mensaje);
    }

    /**
     * Indica si la consulta fue exitosa.
     *
     * @return {@code true} si fue exitosa
     */
    public boolean isExitosa() {
        return exitosa;
    }

    /**
     * Devuelve los datos obtenidos (o el valor por defecto si hubo error).
     *
     * @return datos de la consulta
     */
    public T getDatos() {
        return datos;
    }

    /**
     * Devuelve el mensaje de error.
     *
     * @return mensaje para el usuario, o {@code null} si fue exitosa
     */
    public String getMensaje() {
        return mensaje;
    }
}
