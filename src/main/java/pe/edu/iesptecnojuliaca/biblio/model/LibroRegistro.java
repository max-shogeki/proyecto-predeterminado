package pe.edu.iesptecnojuliaca.biblio.model;

/**
 * Semana 16 — Registro de libro tal como se almacena en la tabla libro.
 */
public record LibroRegistro(
        long id,
        String titulo,
        String autor,
        String categoria,
        int anio,
        int stock,
        String isbn) {
}
