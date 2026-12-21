package pe.edu.iesptecnojuliaca.animeworld.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.iesptecnojuliaca.animeworld.dto.AnimeAdminRequest;
import pe.edu.iesptecnojuliaca.animeworld.dto.AnimeDetalleDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.EstadisticasDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.GeneroAdminRequest;
import pe.edu.iesptecnojuliaca.animeworld.dto.GeneroDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.MensajeDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.ResenaAdminDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.UsuarioAdminRequest;
import pe.edu.iesptecnojuliaca.animeworld.dto.UsuarioDto;
import pe.edu.iesptecnojuliaca.animeworld.service.AnimeService;
import pe.edu.iesptecnojuliaca.animeworld.service.GeneroService;
import pe.edu.iesptecnojuliaca.animeworld.service.ResenaService;
import pe.edu.iesptecnojuliaca.animeworld.service.UsuarioService;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AnimeService animeService;
    private final GeneroService generoService;
    private final UsuarioService usuarioService;
    private final ResenaService resenaService;

    public AdminController(AnimeService animeService,
                           GeneroService generoService,
                           UsuarioService usuarioService,
                           ResenaService resenaService) {
        this.animeService = animeService;
        this.generoService = generoService;
        this.usuarioService = usuarioService;
        this.resenaService = resenaService;
    }

    @GetMapping("/estadisticas")
    public EstadisticasDto estadisticas() {
        return animeService.estadisticas();
    }

    @PostMapping("/animes")
    @ResponseStatus(HttpStatus.CREATED)
    public AnimeDetalleDto crearAnime(@Valid @RequestBody AnimeAdminRequest request) {
        return animeService.crear(request);
    }

    @PutMapping("/animes/{id}")
    public AnimeDetalleDto actualizarAnime(@PathVariable Long id,
                                           @Valid @RequestBody AnimeAdminRequest request) {
        return animeService.actualizar(id, request);
    }

    @DeleteMapping("/animes/{id}")
    public MensajeDto eliminarAnime(@PathVariable Long id) {
        animeService.eliminar(id);
        return new MensajeDto("Anime eliminado del catálogo");
    }

    @PostMapping("/generos")
    @ResponseStatus(HttpStatus.CREATED)
    public GeneroDto crearGenero(@Valid @RequestBody GeneroAdminRequest request) {
        return generoService.crear(request);
    }

    @PutMapping("/generos/{id}")
    public GeneroDto actualizarGenero(@PathVariable Long id,
                                      @Valid @RequestBody GeneroAdminRequest request) {
        return generoService.actualizar(id, request);
    }

    @DeleteMapping("/generos/{id}")
    public MensajeDto eliminarGenero(@PathVariable Long id) {
        generoService.eliminar(id);
        return new MensajeDto("Género eliminado");
    }

    @GetMapping("/usuarios")
    public List<UsuarioDto> listarUsuarios() {
        return usuarioService.listar();
    }

    @PutMapping("/usuarios/{id}")
    public UsuarioDto actualizarUsuario(@PathVariable Long id,
                                        @Valid @RequestBody UsuarioAdminRequest request) {
        Long adminId = usuarioService.idActual()
                .orElseThrow(() -> new AccessDeniedException("Debes iniciar sesión"));
        return usuarioService.actualizarComoAdmin(id, request, adminId);
    }

    @GetMapping("/resenas")
    public List<ResenaAdminDto> listarResenas() {
        return resenaService.listarTodas();
    }

    @DeleteMapping("/resenas/{id}")
    public MensajeDto eliminarResena(@PathVariable Long id) {
        resenaService.eliminarComoAdmin(id);
        return new MensajeDto("Reseña eliminada por moderación");
    }
}
