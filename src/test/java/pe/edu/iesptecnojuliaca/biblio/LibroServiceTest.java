package pe.edu.iesptecnojuliaca.biblio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import pe.edu.iesptecnojuliaca.biblio.model.Libro;
import pe.edu.iesptecnojuliaca.biblio.repository.LibroRepository;
import pe.edu.iesptecnojuliaca.biblio.service.LibroService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Semana 4 — Pruebas unitarias de LibroService y LibroRepository.
 */
@DisplayName("LibroService — catálogo de libros")
@Tag("unitario")
class LibroServiceTest {

    private LibroRepository libroRepository;
    private LibroService libroService;

    @BeforeEach
    void setUp() {
        libroRepository = new LibroRepository();
        libroService = new LibroService(libroRepository);
    }

    @Test
    @DisplayName("CP-L01 — obtenerLibro(2) devuelve el libro 'Spring Boot básico'")
    void obtenerLibroPorId() {
        // Act
        Libro resultado = libroService.obtenerLibro(2);

        // Assert
        assertNotNull(resultado);
        assertEquals("Spring Boot básico", resultado.getTitulo());
    }

    @Test
    @DisplayName("CP-L02 — listarLibros() devuelve los tres libros del catálogo en orden")
    void listarLibrosDevuelveCatalogoCompleto() {
        List<Libro> libros = libroService.listarLibros();

        assertAll("catálogo",
                () -> assertEquals(3, libros.size(), "deben existir 3 libros"),
                () -> assertEquals("Java desde cero", libros.get(0).getTitulo()),
                () -> assertEquals("Spring Boot básico", libros.get(1).getTitulo()),
                () -> assertEquals("Testing de Software", libros.get(2).getTitulo())
        );
    }

    @ParameterizedTest(name = "[{index}] id={0} → {1}")
    @DisplayName("CP-L03 — cada id válido devuelve su título correspondiente")
    @CsvSource({
            "1, Java desde cero",
            "2, Spring Boot básico",
            "3, Testing de Software"
    })
    void obtenerLibroPorIdValido(int id, String tituloEsperado) {
        Libro libro = libroService.obtenerLibro(id);
        assertNotNull(libro);
        assertEquals(tituloEsperado, libro.getTitulo());
    }

    @ParameterizedTest(name = "[{index}] id={0} no existe → null")
    @DisplayName("CP-L04 — un id fuera de rango devuelve null")
    @ValueSource(ints = {0, -1, 4, 99})
    void obtenerLibroInexistenteDevuelveNull(int id) {
        assertNull(libroService.obtenerLibro(id));
    }
}
