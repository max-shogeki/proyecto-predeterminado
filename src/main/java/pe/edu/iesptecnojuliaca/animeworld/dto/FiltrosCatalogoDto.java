package pe.edu.iesptecnojuliaca.animeworld.dto;

import java.util.List;

public record FiltrosCatalogoDto(
        List<Integer> anios,
        List<String> estados,
        List<String> tipos,
        List<String> temporadas,
        List<EstudioDto> estudios,
        Double puntuacionMaxima,
        Long popularidadMaxima
) {
}
