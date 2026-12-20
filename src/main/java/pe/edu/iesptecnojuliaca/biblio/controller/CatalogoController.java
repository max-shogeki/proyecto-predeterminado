package pe.edu.iesptecnojuliaca.biblio.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.iesptecnojuliaca.biblio.model.ResumenCatalogo;
import pe.edu.iesptecnojuliaca.biblio.service.CatalogoService;

@RestController
@RequestMapping("/api/catalogo")
public class CatalogoController {

    private final CatalogoService catalogoService;

    public CatalogoController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    @GetMapping("/resumen")
    public ResumenCatalogo resumen() {
        return catalogoService.obtenerResumen();
    }
}
