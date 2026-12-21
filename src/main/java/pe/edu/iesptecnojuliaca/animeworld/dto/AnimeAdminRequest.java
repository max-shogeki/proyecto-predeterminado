package pe.edu.iesptecnojuliaca.animeworld.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import pe.edu.iesptecnojuliaca.animeworld.model.EstadoAnime;
import pe.edu.iesptecnojuliaca.animeworld.model.Temporada;
import pe.edu.iesptecnojuliaca.animeworld.model.TipoAnime;

import java.util.List;

public record AnimeAdminRequest(
        @NotBlank(message = "El título es obligatorio")
        @Size(max = 200, message = "El título es demasiado largo")
        String titulo,

        @Size(max = 200, message = "El título original es demasiado largo")
        String tituloOriginal,

        @NotBlank(message = "La sinopsis es obligatoria")
        @Size(max = 2500, message = "La sinopsis es demasiado larga")
        String sinopsis,

        @Size(max = 500)
        String imagenUrl,

        @Size(max = 500)
        String bannerUrl,

        @NotNull(message = "El año es obligatorio")
        @Min(value = 1950, message = "El año mínimo es 1950")
        @Max(value = 2100, message = "El año máximo es 2100")
        Integer anio,

        @NotNull(message = "La temporada es obligatoria")
        Temporada temporada,

        @NotNull(message = "El estado es obligatorio")
        EstadoAnime estado,

        @NotNull(message = "El tipo es obligatorio")
        TipoAnime tipo,

        @NotNull(message = "El número de episodios es obligatorio")
        @Min(value = 1, message = "Debe tener al menos un episodio")
        @Max(value = 5000, message = "El número de episodios es demasiado alto")
        Integer episodios,

        @Min(value = 1, message = "La duración mínima es 1 minuto")
        @Max(value = 300, message = "La duración máxima es 300 minutos")
        Integer duracionMin,

        @Min(value = 0, message = "La puntuación no puede ser negativa")
        @Max(value = 10, message = "La puntuación máxima es 10")
        Double puntuacion,

        @Min(value = 0, message = "La popularidad no puede ser negativa")
        Long popularidad,

        Long estudioId,

        @Size(max = 100)
        String estudioNombre,

        List<Long> generoIds,

        @Size(max = 500)
        String trailerUrl,

        Long malId
) {
}
