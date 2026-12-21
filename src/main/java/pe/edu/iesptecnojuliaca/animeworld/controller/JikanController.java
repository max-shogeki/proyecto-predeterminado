package pe.edu.iesptecnojuliaca.animeworld.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.iesptecnojuliaca.animeworld.dto.JikanRespuestaDto;
import pe.edu.iesptecnojuliaca.animeworld.service.JikanService;

@RestController
@RequestMapping("/api/jikan")
public class JikanController {

    private final JikanService jikanService;

    public JikanController(JikanService jikanService) {
        this.jikanService = jikanService;
    }

    @GetMapping("/buscar")
    public JikanRespuestaDto buscar(@RequestParam(required = false) String q,
                                    @RequestParam(required = false, defaultValue = "12") int limite) {
        return jikanService.buscar(q, limite);
    }
}
