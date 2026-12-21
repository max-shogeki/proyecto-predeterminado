package pe.edu.iesptecnojuliaca.animeworld.dto;

import java.util.List;

public record PaginaDto<T>(
        List<T> contenido,
        int pagina,
        int tamano,
        long totalElementos,
        int totalPaginas,
        boolean primera,
        boolean ultima
) {
    public static <T> PaginaDto<T> desde(org.springframework.data.domain.Page<T> page) {
        return new PaginaDto<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast());
    }
}
