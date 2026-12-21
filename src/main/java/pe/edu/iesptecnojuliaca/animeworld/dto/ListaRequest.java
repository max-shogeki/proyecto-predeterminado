package pe.edu.iesptecnojuliaca.animeworld.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import pe.edu.iesptecnojuliaca.animeworld.model.EstadoLista;

public record ListaRequest(
        @NotNull(message = "El estado de la lista es obligatorio")
        EstadoLista estado,

        @Min(value = 0, message = "El progreso no puede ser negativo")
        Integer progreso,

        @Min(value = 1, message = "La puntuación personal mínima es 1")
        @Max(value = 10, message = "La puntuación personal máxima es 10")
        Integer puntuacionPersonal
) {
}
