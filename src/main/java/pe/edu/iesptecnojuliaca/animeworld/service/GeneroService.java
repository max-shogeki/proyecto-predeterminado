package pe.edu.iesptecnojuliaca.animeworld.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.iesptecnojuliaca.animeworld.dto.GeneroAdminRequest;
import pe.edu.iesptecnojuliaca.animeworld.dto.GeneroDto;
import pe.edu.iesptecnojuliaca.animeworld.exception.RecursoNoEncontradoException;
import pe.edu.iesptecnojuliaca.animeworld.exception.ReglaNegocioException;
import pe.edu.iesptecnojuliaca.animeworld.model.Genero;
import pe.edu.iesptecnojuliaca.animeworld.repository.AnimeRepository;
import pe.edu.iesptecnojuliaca.animeworld.repository.GeneroRepository;

import java.util.List;

@Service
public class GeneroService {

    private final GeneroRepository generos;
    private final AnimeRepository animes;

    public GeneroService(GeneroRepository generos, AnimeRepository animes) {
        this.generos = generos;
        this.animes = animes;
    }

    @Transactional(readOnly = true)
    public List<GeneroDto> listar() {
        return generos.listarConTotal().stream()
                .map(g -> new GeneroDto(
                        g.getId(),
                        g.getNombre(),
                        g.getDescripcion(),
                        g.getColor(),
                        g.getIcono(),
                        g.getTotalAnimes() == null ? 0 : g.getTotalAnimes()))
                .toList();
    }

    @Transactional(readOnly = true)
    public Genero obtenerEntidad(Long id) {
        return generos.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Género no encontrado: " + id));
    }

    @Transactional
    public GeneroDto crear(GeneroAdminRequest request) {
        String nombre = request.nombre().trim();
        if (generos.existsByNombreIgnoreCase(nombre)) {
            throw new ReglaNegocioException("Ya existe un género con ese nombre");
        }
        Genero genero = new Genero();
        aplicar(genero, request, nombre);
        generos.save(genero);
        return new GeneroDto(genero.getId(), genero.getNombre(), genero.getDescripcion(),
                genero.getColor(), genero.getIcono(), 0);
    }

    @Transactional
    public GeneroDto actualizar(Long id, GeneroAdminRequest request) {
        Genero genero = obtenerEntidad(id);
        String nombre = request.nombre().trim();
        generos.findByNombreIgnoreCase(nombre).ifPresent(otro -> {
            if (!otro.getId().equals(id)) {
                throw new ReglaNegocioException("Ya existe otro género con ese nombre");
            }
        });
        aplicar(genero, request, nombre);
        generos.save(genero);
        return new GeneroDto(genero.getId(), genero.getNombre(), genero.getDescripcion(),
                genero.getColor(), genero.getIcono(), animes.contarPorGenero(genero.getId()));
    }

    @Transactional
    public void eliminar(Long id) {
        Genero genero = obtenerEntidad(id);
        long asociados = animes.contarPorGenero(id);
        if (asociados > 0) {
            throw new ReglaNegocioException(
                    "No se puede eliminar el género porque está asociado a " + asociados + " anime(s)");
        }
        generos.delete(genero);
    }

    private void aplicar(Genero genero, GeneroAdminRequest request, String nombre) {
        genero.setNombre(nombre);
        genero.setDescripcion(valorOpcional(request.descripcion()));
        genero.setColor(valorOpcional(request.color()) == null ? "#8b5cf6" : request.color().trim());
        genero.setIcono(valorOpcional(request.icono()) == null ? "✨" : request.icono().trim());
    }

    private String valorOpcional(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
