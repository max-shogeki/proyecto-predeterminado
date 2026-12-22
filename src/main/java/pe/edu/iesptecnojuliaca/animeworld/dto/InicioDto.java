package pe.edu.iesptecnojuliaca.animeworld.dto;

import java.util.List;

public record InicioDto(
        AnimeResumenDto destacado,
        List<AnimeResumenDto> populares,
        List<AnimeResumenDto> mejorValorados,
        List<AnimeResumenDto> temporada,
        List<AnimeResumenDto> recientes,
        List<GeneroDto> generos,
        EstadisticasDto estadisticas,
        List<AnimeResumenDto> hero,
        List<AnimeResumenDto> tendencias,
        List<AnimeResumenDto> proximosEstrenos,
        List<AnimeResumenDto> recomendados,
        List<AnimeResumenDto> popularesHistoricos,
        List<GeneroSeccionDto> generosDestacados
) {
}
