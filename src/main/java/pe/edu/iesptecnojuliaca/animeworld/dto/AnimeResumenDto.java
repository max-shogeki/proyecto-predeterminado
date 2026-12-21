package pe.edu.iesptecnojuliaca.animeworld.dto;

import java.util.List;

public record AnimeResumenDto(
        Long id,
        String titulo,
        String tituloOriginal,
        String sinopsis,
        String imagenUrl,
        String bannerUrl,
        Integer anio,
        String temporada,
        String estado,
        String tipo,
        Integer episodios,
        Integer duracionMin,
        Double puntuacion,
        Long popularidad,
        String estudio,
        List<String> generos,
        boolean favorito,
        String estadoLista,
        Integer progreso
) {
}
