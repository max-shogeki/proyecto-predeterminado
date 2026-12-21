package pe.edu.iesptecnojuliaca.animeworld.dto;

import java.time.Instant;

public record UsuarioDto(
        Long id,
        String nombre,
        String username,
        String email,
        String rol,
        boolean activo,
        Instant fechaRegistro,
        String bio,
        String avatarUrl
) {
}
