package pe.edu.iesptecnojuliaca.animeworld.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record GeneroAdminRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 60, message = "El nombre es demasiado largo")
        String nombre,

        @Size(max = 300, message = "La descripción es demasiado larga")
        String descripcion,

        @Pattern(regexp = "^#([0-9a-fA-F]{3}|[0-9a-fA-F]{6})$",
                message = "El color debe ser hexadecimal, por ejemplo #8b5cf6")
        String color,

        @Size(max = 20)
        String icono
) {
}
