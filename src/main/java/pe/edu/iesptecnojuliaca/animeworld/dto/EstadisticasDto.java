package pe.edu.iesptecnojuliaca.animeworld.dto;

public record EstadisticasDto(
        long totalAnimes,
        long totalGeneros,
        long totalUsuarios,
        long totalResenas,
        long totalFavoritos,
        long animesEnEmision,
        long totalEpisodios
) {
}
