package pe.edu.iesptecnojuliaca.animeworld.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.iesptecnojuliaca.animeworld.dto.AnimeDetalleDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.AnimeResumenDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.EstadisticasDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.FiltrosCatalogoDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.InicioDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.PaginaDto;
import pe.edu.iesptecnojuliaca.animeworld.service.AnimeService;
import pe.edu.iesptecnojuliaca.animeworld.service.UsuarioService;

import java.util.List;

@RestController
@RequestMapping("/api/animes")
public class AnimeController {

    private final AnimeService animeService;
    private final UsuarioService usuarioService;

    public AnimeController(AnimeService animeService, UsuarioService usuarioService) {
        this.animeService = animeService;
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public PaginaDto<AnimeResumenDto> buscar(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long genero,
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false) Integer anio,
            @RequestParam(required = false) String temporada,
            @RequestParam(required = false) Long estudio,
            @RequestParam(required = false) Double puntuacionMin,
            @RequestParam(required = false) Long popularidadMin,
            @RequestParam(required = false, defaultValue = "popularidad") String orden,
            @RequestParam(required = false, defaultValue = "0") int pagina,
            @RequestParam(required = false, defaultValue = "12") int tamano) {
        return animeService.buscar(q, genero, estado, tipo, anio, temporada, estudio,
                puntuacionMin, popularidadMin, orden, pagina, tamano, usuarioActual());
    }

    @GetMapping("/inicio")
    public InicioDto inicio() {
        return animeService.inicio(usuarioActual());
    }

    @GetMapping("/temporada")
    public List<AnimeResumenDto> temporada() {
        return animeService.temporadaActual(usuarioActual());
    }

    @GetMapping("/estadisticas")
    public EstadisticasDto estadisticas() {
        return animeService.estadisticas();
    }

    @GetMapping("/filtros")
    public FiltrosCatalogoDto filtros() {
        return animeService.filtros();
    }

    @GetMapping("/{id}")
    public AnimeDetalleDto detalle(@PathVariable Long id) {
        return animeService.detalle(id, usuarioActual());
    }

    private Long usuarioActual() {
        return usuarioService.idActual().orElse(null);
    }
}
