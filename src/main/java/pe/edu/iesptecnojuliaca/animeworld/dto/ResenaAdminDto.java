package pe.edu.iesptecnojuliaca.animeworld.dto;

import java.time.Instant;

public record ResenaAdminDto(
        Long id,
        Long animeId,
        String animeTitulo,
        Long usuarioId,
        String usuarioNombre,
        String usuarioUsername,
        Integer puntuacion,
        String comentario,
        Instant fecha
) {
}
