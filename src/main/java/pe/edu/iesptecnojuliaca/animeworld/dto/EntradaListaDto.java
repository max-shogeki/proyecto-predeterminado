package pe.edu.iesptecnojuliaca.animeworld.dto;

import java.time.Instant;

public record EntradaListaDto(
        Long id,
        String estado,
        int progreso,
        Integer puntuacionPersonal,
        Instant fechaActualizacion,
        AnimeResumenDto anime
) {
}
