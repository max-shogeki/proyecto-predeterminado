package pe.edu.iesptecnojuliaca.animeworld.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.iesptecnojuliaca.animeworld.dto.GeneroDto;
import pe.edu.iesptecnojuliaca.animeworld.service.GeneroService;

import java.util.List;

@RestController
@RequestMapping("/api/generos")
public class GeneroController {

    private final GeneroService generoService;

    public GeneroController(GeneroService generoService) {
        this.generoService = generoService;
    }

    @GetMapping
    public List<GeneroDto> listar() {
        return generoService.listar();
    }
}
