package pe.edu.iesptecnojuliaca.animeworld.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PerfilRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 2, max = 80, message = "El nombre debe tener entre 2 y 80 caracteres")
        String nombre,

        @Size(max = 400, message = "La biografía es demasiado larga")
        String bio,

        @Size(max = 400, message = "La URL del avatar es demasiado larga")
        String avatarUrl
) {
}
