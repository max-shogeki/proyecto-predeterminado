package pe.edu.iesptecnojuliaca.animeworld.controller;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.iesptecnojuliaca.animeworld.dto.AnimeResumenDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.FavoritoEstadoDto;
import pe.edu.iesptecnojuliaca.animeworld.service.FavoritoService;
import pe.edu.iesptecnojuliaca.animeworld.service.UsuarioService;

import java.util.List;

@RestController
@RequestMapping("/api/favoritos")
public class FavoritoController {

    private final FavoritoService favoritoService;
    private final UsuarioService usuarioService;

    public FavoritoController(FavoritoService favoritoService, UsuarioService usuarioService) {
        this.favoritoService = favoritoService;
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public List<AnimeResumenDto> listar() {
        return favoritoService.listar(usuarioRequerido());
    }

    @PostMapping("/{animeId}")
    public FavoritoEstadoDto alternar(@PathVariable Long animeId) {
        return favoritoService.alternar(usuarioRequerido(), animeId);
    }

    @DeleteMapping("/{animeId}")
    public FavoritoEstadoDto eliminar(@PathVariable Long animeId) {
        return favoritoService.eliminar(usuarioRequerido(), animeId);
    }

    private Long usuarioRequerido() {
        return usuarioService.idActual()
                .orElseThrow(() -> new AccessDeniedException("Debes iniciar sesión"));
    }
}
