package pe.edu.iesptecnojuliaca.animeworld.dto;

public record SesionDto(
        boolean autenticado,
        UsuarioDto usuario
) {
    public static SesionDto anonima() {
        return new SesionDto(false, null);
    }
}
