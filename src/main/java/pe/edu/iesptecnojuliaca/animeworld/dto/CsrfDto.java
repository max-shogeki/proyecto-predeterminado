package pe.edu.iesptecnojuliaca.animeworld.dto;

public record CsrfDto(
        String headerName,
        String parameterName,
        String token
) {
}
