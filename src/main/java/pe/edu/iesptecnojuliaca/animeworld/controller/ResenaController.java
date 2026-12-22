package pe.edu.iesptecnojuliaca.animeworld.controller;

import jakarta.validation.Valid;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.iesptecnojuliaca.animeworld.dto.MensajeDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.ResenaAdminDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.ResenaDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.ResenaRequest;
import pe.edu.iesptecnojuliaca.animeworld.service.ResenaService;
import pe.edu.iesptecnojuliaca.animeworld.service.UsuarioService;

import java.util.List;

@RestController
@RequestMapping("/api/resenas")
public class ResenaController {

    private final ResenaService resenaService;
    private final UsuarioService usuarioService;

    public ResenaController(ResenaService resenaService, UsuarioService usuarioService) {
        this.resenaService = resenaService;
        this.usuarioService = usuarioService;
    }

    @GetMapping("/recientes")
    public List<ResenaAdminDto> listarRecientes() {
        return resenaService.listarTodas();
    }

    @GetMapping("/anime/{animeId}")
    public List<ResenaDto> listarPorAnime(@PathVariable Long animeId) {
        return resenaService.listarPorAnime(animeId, usuarioService.idActual().orElse(null));
    }

    @PostMapping("/anime/{animeId}")
    public ResenaDto guardar(@PathVariable Long animeId,
                             @Valid @RequestBody ResenaRequest request) {
        return resenaService.crearOActualizar(usuarioRequerido(), animeId, request);
    }

    @DeleteMapping("/anime/{animeId}")
    public MensajeDto eliminar(@PathVariable Long animeId) {
        resenaService.eliminarPropia(usuarioRequerido(), animeId);
        return new MensajeDto("Reseña eliminada");
    }

    private Long usuarioRequerido() {
        return usuarioService.idActual()
                .orElseThrow(() -> new AccessDeniedException("Debes iniciar sesión"));
    }
}
