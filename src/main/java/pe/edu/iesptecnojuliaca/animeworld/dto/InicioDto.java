package pe.edu.iesptecnojuliaca.animeworld.dto;

import java.util.List;

public record InicioDto(
        AnimeResumenDto destacado,
        List<AnimeResumenDto> populares,
        List<AnimeResumenDto> mejorValorados,
        List<AnimeResumenDto> temporada,
        List<AnimeResumenDto> recientes,
        List<GeneroDto> generos,
        EstadisticasDto estadisticas
) {
}
