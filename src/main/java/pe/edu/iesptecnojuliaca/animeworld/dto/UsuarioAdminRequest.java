package pe.edu.iesptecnojuliaca.animeworld.dto;

import jakarta.validation.constraints.NotNull;
import pe.edu.iesptecnojuliaca.animeworld.model.Rol;

public record UsuarioAdminRequest(
        @NotNull(message = "El rol es obligatorio")
        Rol rol,

        @NotNull(message = "El estado es obligatorio")
        Boolean activo
) {
}
