package pe.edu.iesptecnojuliaca.animeworld.dto;

import java.util.List;

public record JikanRespuestaDto(
        boolean disponible,
        String fuente,
        List<JikanResultadoDto> resultados
) {
}
