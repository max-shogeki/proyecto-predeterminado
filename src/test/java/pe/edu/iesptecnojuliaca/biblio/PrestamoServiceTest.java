package pe.edu.iesptecnojuliaca.biblio;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import pe.edu.iesptecnojuliaca.biblio.repository.EstudianteRepository;
import pe.edu.iesptecnojuliaca.biblio.service.PrestamoService;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Semana 4 — Pruebas unitarias de PrestamoService con JUnit 5.
 * Se conservan los casos CP01–CP05 del proyecto original y se completan
 * con valores límite, pruebas parametrizadas y pruebas de evaluarPrestamoPorId.
 */
@DisplayName("PrestamoService — reglas de préstamo")
@Tag("unitario")
class PrestamoServiceTest {

    private EstudianteRepository repo;
    private PrestamoService servicio;

    @BeforeEach
    void setUp() {
        // Arrange común a todas las pruebas
        repo = new EstudianteRepository();
        servicio = new PrestamoService(repo);
    }

    @AfterEach
    void tearDown() {
        servicio = null;
        repo = null;
    }

    @Nested
    @DisplayName("puedePrestar(stock, lectorActivo, prestamosActivos)")
    class PuedePrestar {

        // CP01: No hay stock (Ejemplo del PDF)
        @Test
        @DisplayName("CP01 — no debe prestar cuando no hay stock")
        void noDebePrestarSinStock() {
            // Act
            boolean resultado = servicio.puedePrestar(0, true, 0);

            // Assert
            assertFalse(resultado, "Debería retornar false porque no hay stock");
        }

        // CP02: Lector inactivo
        @Test
        @DisplayName("CP02 — no debe prestar cuando el lector está inactivo")
        void noDebePrestarSiLectorInactivo() {
            // Act
            boolean resultado = servicio.puedePrestar(1, false, 0);

            // Assert
            assertFalse(resultado, "Debería retornar false porque el lector no está activo");
        }

        // CP03: Límite de préstamos alcanzado (3 o más)
        @Test
        @DisplayName("CP03 — no debe prestar cuando tiene tres préstamos activos")
        void noDebePrestarSiTieneTresPrestamosActivos() {
            // Act
            boolean resultado = servicio.puedePrestar(1, true, 3);

            // Assert
            assertFalse(resultado, "Debería retornar false porque ya tiene 3 préstamos");
        }

        // CP04: Préstamo exitoso (Todas las condiciones se cumplen)
        @Test
        @DisplayName("CP04 — debe prestar cuando cumple todas las condiciones")
        void debePrestarSiCumpleTodasLasCondiciones() {
            // Act
            boolean resultado = servicio.puedePrestar(1, true, 0);

            // Assert
            assertTrue(resultado, "Debería retornar true porque todo está correcto");
        }

        // CP05: Límite inferior de préstamos (2 activos)
        @Test
        @DisplayName("CP05 — debe prestar cuando tiene dos préstamos activos (valor límite)")
        void debePrestarSiTieneDosPrestamosActivos() {
            // Act
            boolean resultado = servicio.puedePrestar(1, true, 2);

            // Assert
            assertTrue(resultado, "Debería retornar true porque tiene menos de 3 préstamos");
        }

        @Test
        @DisplayName("CP06 — debe prestar con stock de 5 y un préstamo activo (caso nominal)")
        void debePrestarCasoNominal() {
            assertTrue(servicio.puedePrestar(5, true, 1));
        }

        @Test
        @DisplayName("CP07 — stock negativo y cuatro préstamos activos devuelven false")
        void condicionesInvalidasDevuelvenFalse() {
            // assertAll agrupa varias aserciones y reporta todos los fallos
            assertAll("condiciones inválidas",
                    () -> assertFalse(servicio.puedePrestar(-1, true, 0), "stock negativo"),
                    () -> assertFalse(servicio.puedePrestar(1, true, 4), "más de tres préstamos")
            );
        }

        @ParameterizedTest(name = "[{index}] stock={0}, activo={1}, préstamos={2} → {3}")
        @DisplayName("CP08 — tabla de decisión parametrizada (particiones y valores límite)")
        @CsvSource({
                "0,  true,  2, false",
                "-1, true,  0, false",
                "1,  false, 2, false",
                "1,  false, 0, false",
                "1,  true,  3, false",
                "1,  true,  4, false",
                "1,  true,  0, true",
                "1,  true,  1, true",
                "1,  true,  2, true",
                "5,  true,  1, true"
        })
        void tablaDeDecision(int stock, boolean lectorActivo, int prestamosActivos, boolean esperado) {
            boolean resultado = servicio.puedePrestar(stock, lectorActivo, prestamosActivos);
            assertTrue(esperado == resultado,
                    "Se esperaba " + esperado + " para stock=" + stock
                            + ", activo=" + lectorActivo + ", préstamos=" + prestamosActivos);
        }
    }

    @Nested
    @DisplayName("evaluarPrestamoPorId(idEstudiante, stock, prestamosActivos)")
    class EvaluarPrestamoPorId {

        @Test
        @DisplayName("CP09 — autoriza a estudiante activo con stock y menos de tres préstamos")
        void autorizaEstudianteActivo() {
            assertTrue(servicio.evaluarPrestamoPorId(1L, 2, 1));
        }

        @Test
        @DisplayName("CP10 — deniega a estudiante inactivo (María, id 2)")
        void deniegaEstudianteInactivo() {
            assertFalse(servicio.evaluarPrestamoPorId(2L, 1, 0));
        }

        @Test
        @DisplayName("CP11 — deniega cuando no hay stock aunque el estudiante esté activo")
        void deniegaSinStock() {
            assertFalse(servicio.evaluarPrestamoPorId(3L, 0, 0));
        }

        @Test
        @DisplayName("CP12 — deniega cuando el estudiante alcanzó el límite de préstamos")
        void deniegaLimiteDePrestamos() {
            assertFalse(servicio.evaluarPrestamoPorId(3L, 1, 3));
        }

        @Test
        @DisplayName("CP13 — deniega cuando el estudiante no existe (id 99)")
        void deniegaEstudianteInexistente() {
            assertFalse(servicio.evaluarPrestamoPorId(99L, 1, 0));
        }
    }
}
