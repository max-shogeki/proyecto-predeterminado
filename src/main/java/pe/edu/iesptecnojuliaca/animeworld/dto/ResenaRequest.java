package pe.edu.iesptecnojuliaca.animeworld.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ResenaRequest(
        @NotNull(message = "La puntuación es obligatoria")
        @Min(value = 1, message = "La puntuación mínima es 1")
        @Max(value = 10, message = "La puntuación máxima es 10")
        Integer puntuacion,

        @NotBlank(message = "El comentario es obligatorio")
        @Size(min = 5, max = 1200, message = "El comentario debe tener entre 5 y 1200 caracteres")
        String comentario
) {
}
