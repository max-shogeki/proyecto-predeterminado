package pe.edu.iesptecnojuliaca.animeworld.dto;

import java.time.LocalDate;

public record EpisodioDto(
        Long id,
        Integer numero,
        String titulo,
        String sinopsis,
        Integer duracionMin,
        LocalDate fechaEmision,
        String imagenUrl
) {
}
