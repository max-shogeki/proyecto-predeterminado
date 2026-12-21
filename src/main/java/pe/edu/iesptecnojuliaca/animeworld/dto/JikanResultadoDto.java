package pe.edu.iesptecnojuliaca.animeworld.dto;

import java.util.List;

public record JikanResultadoDto(
        Long malId,
        String titulo,
        String tituloIngles,
        String imagenUrl,
        String sinopsis,
        Integer anio,
        Double puntuacion,
        String tipo,
        Integer episodios,
        List<String> generos
) {
}
