package pe.edu.iesptecnojuliaca.animeworld.dto;

import java.util.List;

public record AnimeDetalleDto(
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
        EstudioDto estudio,
        List<GeneroDto> generos,
        List<EpisodioDto> listaEpisodios,
        String trailerUrl,
        Long malId,
        boolean favorito,
        String estadoLista,
        Integer progreso,
        Integer puntuacionPersonal,
        long totalFavoritos,
        long totalResenas,
        Double promedioResenas,
        List<ResenaDto> resenas,
        List<AnimeResumenDto> similares
) {
}
