package pe.edu.iesptecnojuliaca.animeworld.controller;

import jakarta.validation.Valid;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.iesptecnojuliaca.animeworld.dto.EntradaListaDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.ListaRequest;
import pe.edu.iesptecnojuliaca.animeworld.dto.MensajeDto;
import pe.edu.iesptecnojuliaca.animeworld.service.ListaService;
import pe.edu.iesptecnojuliaca.animeworld.service.UsuarioService;

import java.util.List;

@RestController
@RequestMapping("/api/lista")
public class ListaController {

    private final ListaService listaService;
    private final UsuarioService usuarioService;

    public ListaController(ListaService listaService, UsuarioService usuarioService) {
        this.listaService = listaService;
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public List<EntradaListaDto> listar() {
        return listaService.listar(usuarioRequerido());
    }

    @GetMapping("/{animeId}")
    public EntradaListaDto obtener(@PathVariable Long animeId) {
        return listaService.obtener(usuarioRequerido(), animeId);
    }

    @PutMapping("/{animeId}")
    public EntradaListaDto guardar(@PathVariable Long animeId,
                                   @Valid @RequestBody ListaRequest request) {
        return listaService.guardar(usuarioRequerido(), animeId, request);
    }

    @DeleteMapping("/{animeId}")
    public MensajeDto eliminar(@PathVariable Long animeId) {
        listaService.eliminar(usuarioRequerido(), animeId);
        return new MensajeDto("Anime eliminado de tu lista");
    }

    private Long usuarioRequerido() {
        return usuarioService.idActual()
                .orElseThrow(() -> new AccessDeniedException("Debes iniciar sesión"));
    }
}
