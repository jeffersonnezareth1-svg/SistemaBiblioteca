package controlador;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dao.LibroDAO;
import modelo.Libro;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import util.Respuesta;

/**
 * Pruebas unitarias del módulo Libro sobre los métodos analizados con
 * complejidad ciclomática: {@code validarIsbn} y {@code registrarLibro}.
 *
 * <p>Para {@code registrarLibro} se usa un DAO simulado (no toca la base de
 * datos), así la prueba se puede ejecutar en cualquier computadora.</p>
 */
class LibroControllerTest {

    /** DAO simulado: dice si el ISBN ya existe y si la inserción funciona. */
    private static LibroDAO daoSimulado(boolean isbnExiste, boolean insertaBien) {
        return new LibroDAO() {
            @Override
            public boolean existeIsbn(String isbn, int idExcluir) {
                return isbnExiste;
            }

            @Override
            public boolean insertar(Libro libro) {
                return insertaBien;
            }
        };
    }

    // ---------------------------------------------------------------
    // validarIsbn
    // ---------------------------------------------------------------

    @Test
    @DisplayName("validarIsbn - correcto: ISBN de 13 dígitos")
    void validarIsbnCorrecto() {
        LibroController lc = new LibroController(daoSimulado(false, true));

        String resultadoObtenido = lc.validarIsbn("9780307474728");

        assertNull(resultadoObtenido);
    }

    @Test
    @DisplayName("validarIsbn - error: ISBN con guiones")
    void validarIsbnError() {
        LibroController lc = new LibroController(daoSimulado(false, true));

        String resultadoEsperado = "El ISBN solo debe contener números (sin guiones ni espacios)";
        String resultadoObtenido = lc.validarIsbn("978-0307474728");

        assertEquals(resultadoEsperado, resultadoObtenido);
    }

    // ---------------------------------------------------------------
    // registrarLibro
    // ---------------------------------------------------------------

    @Test
    @DisplayName("registrarLibro - correcto: datos válidos e ISBN nuevo")
    void registrarLibroCorrecto() {
        LibroController lc = new LibroController(daoSimulado(false, true));

        String resultadoEsperado = "Libro registrado correctamente";
        Respuesta resultadoObtenido = lc.registrarLibro("9780307474728", "Cien años de soledad",
                "Sudamericana", "1967", "Novela", "471", "5");

        assertTrue(resultadoObtenido.isExitosa());
        assertEquals(resultadoEsperado, resultadoObtenido.getMensaje());
    }

    @Test
    @DisplayName("registrarLibro - error: ISBN ya registrado")
    void registrarLibroError() {
        LibroController lc = new LibroController(daoSimulado(true, true));

        String resultadoEsperado = "Ya existe un libro registrado con ese ISBN";
        Respuesta resultadoObtenido = lc.registrarLibro("9780307474728", "Cien años de soledad",
                "Sudamericana", "1967", "Novela", "471", "5");

        assertFalse(resultadoObtenido.isExitosa());
        assertEquals(resultadoEsperado, resultadoObtenido.getMensaje());
    }
}
