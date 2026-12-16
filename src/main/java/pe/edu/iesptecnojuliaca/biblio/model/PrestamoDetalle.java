package pe.edu.iesptecnojuliaca.biblio.model;

import java.time.LocalDate;

/**
 * Semana 16 — Préstamo con los datos del libro y del estudiante resueltos por JOIN.
 */
public record PrestamoDetalle(
        long id,
        String titulo,
        String estudiante,
        LocalDate fechaPrestamo,
        LocalDate fechaDevolucion) {
}
