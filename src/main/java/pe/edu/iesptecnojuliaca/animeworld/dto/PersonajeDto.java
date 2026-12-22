package pe.edu.iesptecnojuliaca.animeworld.dto;

/**
 * Personaje principal o secundario de un anime con datos reales de la ficha.
 */
public record PersonajeDto(
        Long id,
        String nombre,
        String nombreJapones,
        String imagenUrl,
        String descripcion,
        String personalidad,
        String papel,
        String actorVoz,
        Long favoritos
) {
}
