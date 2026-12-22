package pe.edu.iesptecnojuliaca.animeworld.dto;

/**
 * Temporada o entrega de la franquicia de un anime.
 */
public record TemporadaDto(
        Integer numero,
        String titulo,
        String tituloJapones,
        Integer anio,
        String formato,
        Integer episodios,
        String estado,
        String relacion,
        String sinopsis,
        String imagenUrl,
        Long animeId,
        Long malId
) {
}
