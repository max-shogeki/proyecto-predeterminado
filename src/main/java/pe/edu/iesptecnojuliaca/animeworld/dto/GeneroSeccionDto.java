package pe.edu.iesptecnojuliaca.animeworld.dto;

import java.util.List;

/**
 * Género con una selección de animes para la sección "Explora por género" de la portada.
 */
public record GeneroSeccionDto(
        GeneroDto genero,
        List<AnimeResumenDto> animes
) {
}
