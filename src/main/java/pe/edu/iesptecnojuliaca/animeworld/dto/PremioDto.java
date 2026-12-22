package pe.edu.iesptecnojuliaca.animeworld.dto;

/**
 * Premio o reconocimiento real obtenido por un anime.
 */
public record PremioDto(
        String nombre,
        String descripcion,
        String fuente,
        Integer posicion,
        Integer anio
) {
}
