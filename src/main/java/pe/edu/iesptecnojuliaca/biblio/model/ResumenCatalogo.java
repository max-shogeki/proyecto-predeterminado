package pe.edu.iesptecnojuliaca.biblio.model;

import java.util.List;

/**
 * Resumen del catálogo que alimenta el panel de indicadores de la portada.
 */
public record ResumenCatalogo(
        int totalLibros,
        int totalEjemplares,
        int ejemplaresDisponibles,
        int titulosDisponibles,
        int totalCategorias,
        List<CategoriaResumen> categorias,
        int anioMin,
        int anioMax,
        int totalEstudiantes,
        int estudiantesActivos,
        String libroMasReciente) {
}
