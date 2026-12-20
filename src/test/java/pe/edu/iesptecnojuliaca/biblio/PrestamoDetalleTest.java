package pe.edu.iesptecnojuliaca.biblio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import pe.edu.iesptecnojuliaca.biblio.model.EvaluacionPrestamo;
import pe.edu.iesptecnojuliaca.biblio.repository.EstudianteRepository;
import pe.edu.iesptecnojuliaca.biblio.service.PrestamoService;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Capa 17 — desglose de reglas de préstamo que la interfaz muestra al evaluar.
 * La decisión debe ser equivalente a evaluarPrestamoPorId.
 */
@DisplayName("PrestamoService — desglose detallado de reglas")
@Tag("unitario")
class PrestamoDetalleTest {

    private PrestamoService servicio;

    @BeforeEach
    void setUp() {
        servicio = new PrestamoService(new EstudianteRepository());
    }

    @Test
    @DisplayName("CP-PD-01 — autoriza y marca todas las reglas como cumplidas")
    void autorizaConTodasLasReglasCumplidas() {
        EvaluacionPrestamo evaluacion = servicio.evaluarPrestamoDetallado(1L, 2, 1);

        assertAll("autorizado",
                () -> assertTrue(evaluacion.autorizado()),
                () -> assertEquals("✅ Préstamo AUTORIZADO", evaluacion.mensaje()),
                () -> assertTrue(evaluacion.estudianteExiste()),
                () -> assertTrue(evaluacion.estudianteActivo()),
                () -> assertEquals("Juan Perez", evaluacion.estudiante()),
                () -> assertEquals(3, evaluacion.maxPrestamos()),
                () -> assertTrue(evaluacion.incumplimientos().isEmpty()),
                () -> assertTrue(evaluacion.motivo().contains("Cumple"))
        );
    }

    @Test
    @DisplayName("CP-PD-02 — deniega a estudiante inactivo e informa el motivo")
    void deniegaEstudianteInactivo() {
        EvaluacionPrestamo evaluacion = servicio.evaluarPrestamoDetallado(2L, 1, 0);

        assertAll("inactivo",
                () -> assertFalse(evaluacion.autorizado()),
                () -> assertEquals("❌ Préstamo DENEGADO", evaluacion.mensaje()),
                () -> assertTrue(evaluacion.estudianteExiste()),
                () -> assertFalse(evaluacion.estudianteActivo()),
                () -> assertEquals(1, evaluacion.incumplimientos().size()),
                () -> assertTrue(evaluacion.motivo().contains("no está activo"))
        );
    }

    @Test
    @DisplayName("CP-PD-03 — deniega sin stock")
    void deniegaSinStock() {
        EvaluacionPrestamo evaluacion = servicio.evaluarPrestamoDetallado(1L, 0, 0);

        assertAll("sin stock",
                () -> assertFalse(evaluacion.autorizado()),
                () -> assertEquals(1, evaluacion.incumplimientos().size()),
                () -> assertTrue(evaluacion.motivo().contains("stock"))
        );
    }

    @Test
    @DisplayName("CP-PD-04 — deniega al alcanzar el límite de 3 préstamos activos")
    void deniegaLimiteAlcanzado() {
        EvaluacionPrestamo evaluacion = servicio.evaluarPrestamoDetallado(3L, 1, 3);

        assertAll("límite",
                () -> assertFalse(evaluacion.autorizado()),
                () -> assertEquals(3, evaluacion.prestamosActivos()),
                () -> assertEquals(3, evaluacion.maxPrestamos()),
                () -> assertEquals(1, evaluacion.incumplimientos().size()),
                () -> assertTrue(evaluacion.motivo().contains("límite"))
        );
    }

    @Test
    @DisplayName("CP-PD-05 — deniega estudiante inexistente y acumula varios incumplimientos")
    void deniegaInexistenteYAcumulaMotivos() {
        EvaluacionPrestamo evaluacion = servicio.evaluarPrestamoDetallado(99L, 0, 3);

        assertAll("inexistente",
                () -> assertFalse(evaluacion.autorizado()),
                () -> assertFalse(evaluacion.estudianteExiste()),
                () -> assertEquals("No registrado", evaluacion.estudiante()),
                () -> assertEquals(3, evaluacion.incumplimientos().size()),
                () -> assertTrue(evaluacion.motivo().contains("no existe"))
        );
    }

    @ParameterizedTest(name = "[{index}] id={0}, stock={1}, préstamos={2} → {3}")
    @DisplayName("CP-PD-06 — la decisión detallada coincide con evaluarPrestamoPorId")
    @CsvSource({
            "1, 2, 0, true",
            "1, 1, 2, true",
            "1, 0, 0, false",
            "2, 1, 0, false",
            "3, 1, 3, false",
            "99, 1, 0, false"
    })
    void equivalenciaConEvaluacionSimple(long idEstudiante, int stock, int activos, boolean esperado) {
        assertEquals(esperado, servicio.evaluarPrestamoPorId(idEstudiante, stock, activos));
        assertEquals(esperado, servicio.evaluarPrestamoDetallado(idEstudiante, stock, activos).autorizado());
    }
}
