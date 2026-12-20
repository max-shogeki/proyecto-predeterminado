package pe.edu.iesptecnojuliaca.biblio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import pe.edu.iesptecnojuliaca.biblio.model.CategoriaResumen;
import pe.edu.iesptecnojuliaca.biblio.model.ResumenCatalogo;
import pe.edu.iesptecnojuliaca.biblio.repository.EstudianteRepository;
import pe.edu.iesptecnojuliaca.biblio.repository.LibroRepository;
import pe.edu.iesptecnojuliaca.biblio.service.CatalogoService;
import pe.edu.iesptecnojuliaca.biblio.service.LibroService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Capa 17 — indicadores del catálogo que alimentan el panel de la portada.
 */
@DisplayName("CatalogoService — resumen e indicadores del catálogo")
@Tag("unitario")
class CatalogoServiceTest {

    private CatalogoService catalogoService;

    @BeforeEach
    void setUp() {
        catalogoService = new CatalogoService(
                new LibroService(new LibroRepository()),
                new EstudianteRepository());
    }

    @Test
    @DisplayName("CP-CAT-01 — totales de libros, ejemplares y disponibilidad")
    void totalesDelCatalogo() {
        ResumenCatalogo resumen = catalogoService.obtenerResumen();

        assertNotNull(resumen);
        assertAll("totales",
                () -> assertEquals(3, resumen.totalLibros()),
                () -> assertEquals(6, resumen.totalEjemplares()),
                () -> assertEquals(6, resumen.ejemplaresDisponibles()),
                () -> assertEquals(3, resumen.titulosDisponibles()),
                () -> assertEquals(3, resumen.totalCategorias())
        );
    }

    @Test
    @DisplayName("CP-CAT-02 — rango de años y libro más reciente")
    void rangoDeAniosYReciente() {
        ResumenCatalogo resumen = catalogoService.obtenerResumen();

        assertAll("años",
                () -> assertEquals(2024, resumen.anioMin()),
                () -> assertEquals(2026, resumen.anioMax()),
                () -> assertEquals("Java desde cero", resumen.libroMasReciente())
        );
    }

    @Test
    @DisplayName("CP-CAT-03 — estudiantes registrados y activos")
    void estudiantesRegistradosYActivos() {
        ResumenCatalogo resumen = catalogoService.obtenerResumen();

        assertAll("estudiantes",
                () -> assertEquals(3, resumen.totalEstudiantes()),
                () -> assertEquals(2, resumen.estudiantesActivos())
        );
    }

    @Test
    @DisplayName("CP-CAT-04 — distribución por categoría con títulos, ejemplares y disponibles")
    void distribucionPorCategoria() {
        ResumenCatalogo resumen = catalogoService.obtenerResumen();
        List<CategoriaResumen> categorias = resumen.categorias();

        assertEquals(3, categorias.size());
        assertAll("categorías",
                () -> assertEquals("Programación", categorias.get(0).nombre()),
                () -> assertEquals(1, categorias.get(0).titulos()),
                () -> assertEquals(2, categorias.get(0).ejemplares()),
                () -> assertEquals(2, categorias.get(0).disponibles()),
                () -> assertEquals("Desarrollo Web", categorias.get(1).nombre()),
                () -> assertEquals(1, categorias.get(1).ejemplares()),
                () -> assertEquals("Pruebas de Software", categorias.get(2).nombre()),
                () -> assertEquals(3, categorias.get(2).ejemplares())
        );
    }
}
