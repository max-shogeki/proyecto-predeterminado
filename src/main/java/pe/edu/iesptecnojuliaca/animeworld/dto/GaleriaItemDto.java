package pe.edu.iesptecnojuliaca.animeworld.dto;

/**
 * Imagen local de la galería de un anime.
 */
public record GaleriaItemDto(
        String id,
        String url,
        String titulo,
        String descripcion
) {
}
