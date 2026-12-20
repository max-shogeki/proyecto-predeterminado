package pe.edu.iesptecnojuliaca.biblio.model;

import java.util.List;

/**
 * Resultado detallado de evaluar una solicitud de préstamo.
 * Conserva el mensaje que espera la interfaz y agrega el desglose de reglas
 * para explicar el motivo de la decisión.
 */
public record EvaluacionPrestamo(
        boolean autorizado,
        String mensaje,
        Long idEstudiante,
        String estudiante,
        boolean estudianteExiste,
        boolean estudianteActivo,
        int stock,
        int prestamosActivos,
        int maxPrestamos,
        List<String> incumplimientos,
        String motivo) {
}
