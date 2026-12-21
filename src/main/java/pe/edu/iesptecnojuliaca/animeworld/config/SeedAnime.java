package pe.edu.iesptecnojuliaca.animeworld.config;

import pe.edu.iesptecnojuliaca.animeworld.model.EstadoAnime;
import pe.edu.iesptecnojuliaca.animeworld.model.Temporada;
import pe.edu.iesptecnojuliaca.animeworld.model.TipoAnime;

record SeedAnime(
        String slug,
        String titulo,
        String tituloOriginal,
        String sinopsis,
        int anio,
        Temporada temporada,
        EstadoAnime estado,
        TipoAnime tipo,
        int episodios,
        int duracion,
        double puntuacion,
        long popularidad,
        String estudio,
        String paisEstudio,
        Integer fundacionEstudio,
        String... generos
) {
}
