package pe.edu.iesptecnojuliaca.animeworld.dto;

import java.util.List;

/**
 * Ficha ampliada de un anime. Se guarda como JSON en la columna ficha_json
 * para conservar los datos reales de MyAnimeList y AniList sin depender de la red.
 */
public record FichaAnimeDto(
        String tituloJapones,
        String tituloIngles,
        List<String> sinonimos,
        String fechaEstreno,
        String fechaFin,
        String demografia,
        String clasificacion,
        String fuente,
        String duracionTexto,
        String emision,
        List<String> productoras,
        List<String> licenciantes,
        List<String> autores,
        List<String> openings,
        List<String> endings,
        String fondo,
        Integer rankingMal,
        Long miembrosMal,
        Long favoritosMal,
        Double puntuacionMal,
        List<String> etiquetas,
        List<PersonajeDto> personajes,
        List<TemporadaDto> temporadas,
        List<GaleriaItemDto> galeria,
        List<String> curiosidades,
        List<PremioDto> premios,
        List<RelacionDto> relaciones,
        List<RelacionDto> adaptaciones,
        List<RelacionDto> manga,
        List<RelacionDto> franquicia,
        List<RelacionDto> peliculas,
        List<RelacionDto> ovas,
        List<RelacionDto> especiales,
        List<RelacionDto> secuelas,
        List<Long> recomendacionesMalIds
) {
    public FichaAnimeDto {
        sinonimos = lista(sinonimos);
        productoras = lista(productoras);
        licenciantes = lista(licenciantes);
        autores = lista(autores);
        openings = lista(openings);
        endings = lista(endings);
        etiquetas = lista(etiquetas);
        personajes = lista(personajes);
        temporadas = lista(temporadas);
        galeria = lista(galeria);
        curiosidades = lista(curiosidades);
        premios = lista(premios);
        relaciones = lista(relaciones);
        adaptaciones = lista(adaptaciones);
        manga = lista(manga);
        franquicia = lista(franquicia);
        peliculas = lista(peliculas);
        ovas = lista(ovas);
        especiales = lista(especiales);
        secuelas = lista(secuelas);
        recomendacionesMalIds = lista(recomendacionesMalIds);
    }

    public static FichaAnimeDto vacia() {
        return new FichaAnimeDto(null, null, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null, null, null, null, null, null, null);
    }

    private static <T> List<T> lista(List<T> valor) {
        return valor == null ? List.of() : List.copyOf(valor);
    }
}
