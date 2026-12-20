package pe.edu.iesptecnojuliaca.biblio.model;

/**
 * Resumen agregado de una categoría del catálogo de Biblio.
 */
public record CategoriaResumen(
        String nombre,
        int titulos,
        int ejemplares,
        int disponibles) {
}
