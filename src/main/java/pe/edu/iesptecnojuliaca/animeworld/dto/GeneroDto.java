package pe.edu.iesptecnojuliaca.animeworld.dto;

public record GeneroDto(
        Long id,
        String nombre,
        String descripcion,
        String color,
        String icono,
        long totalAnimes
) {
}
