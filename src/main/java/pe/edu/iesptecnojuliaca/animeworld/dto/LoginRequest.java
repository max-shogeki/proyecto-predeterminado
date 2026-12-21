package pe.edu.iesptecnojuliaca.animeworld.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "Indica tu usuario o correo")
        @Size(max = 120, message = "El usuario o correo es demasiado largo")
        String usernameOrEmail,

        @NotBlank(message = "Indica tu contraseña")
        @Size(max = 72, message = "La contraseña es demasiado larga")
        String password
) {
}
