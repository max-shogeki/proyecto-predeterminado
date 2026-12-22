package pe.edu.iesptecnojuliaca.animeworld.dto;

/**
 * Relación real de un anime con secuelas, películas, OVAs, especiales, manga u otras obras.
 */
public record RelacionDto(
        String tipo,
        String titulo,
        String tituloJapones,
        String formato,
        Integer anio,
        Integer episodios,
        String imagenUrl,
        Long animeId,
        Long malId
) {
}
