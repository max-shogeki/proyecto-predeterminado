package pe.edu.iesptecnojuliaca.animeworld.dto;

import java.time.Instant;

public record ResenaDto(
        Long id,
        Long usuarioId,
        String usuarioNombre,
        String usuarioUsername,
        String usuarioAvatar,
        Integer puntuacion,
        String comentario,
        Instant fecha,
        boolean propia
) {
}
