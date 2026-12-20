package pe.edu.iesptecnojuliaca.biblio.service;

import org.springframework.stereotype.Service;
import pe.edu.iesptecnojuliaca.biblio.model.CategoriaResumen;
import pe.edu.iesptecnojuliaca.biblio.model.Estudiante;
import pe.edu.iesptecnojuliaca.biblio.model.Libro;
import pe.edu.iesptecnojuliaca.biblio.model.ResumenCatalogo;
import pe.edu.iesptecnojuliaca.biblio.repository.EstudianteRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Calcula indicadores agregados del catálogo para la interfaz principal.
 */
@Service
public class CatalogoService {

    private final LibroService libroService;
    private final EstudianteRepository estudianteRepository;

    public CatalogoService(LibroService libroService, EstudianteRepository estudianteRepository) {
        this.libroService = libroService;
        this.estudianteRepository = estudianteRepository;
    }

    public ResumenCatalogo obtenerResumen() {
        List<Libro> libros = libroService.listarLibros();

        Map<String, List<Libro>> agrupados = new LinkedHashMap<>();
        for (Libro libro : libros) {
            agrupados.computeIfAbsent(libro.getCategoria(), clave -> new ArrayList<>()).add(libro);
        }

        List<CategoriaResumen> categorias = agrupados.entrySet().stream()
                .map(entrada -> {
                    List<Libro> librosCategoria = entrada.getValue();
                    int ejemplares = librosCategoria.stream().mapToInt(Libro::getStock).sum();
                    int disponibles = librosCategoria.stream()
                            .filter(Libro::isDisponible)
                            .mapToInt(Libro::getStock)
                            .sum();
                    return new CategoriaResumen(entrada.getKey(), librosCategoria.size(),
                            ejemplares, disponibles);
                })
                .toList();

        int totalEjemplares = libros.stream().mapToInt(Libro::getStock).sum();
        int disponibles = libros.stream()
                .filter(Libro::isDisponible)
                .mapToInt(Libro::getStock)
                .sum();
        int titulosDisponibles = (int) libros.stream().filter(Libro::isDisponible).count();
        int anioMin = libros.stream().mapToInt(Libro::getAnio).min().orElse(0);
        int anioMax = libros.stream().mapToInt(Libro::getAnio).max().orElse(0);
        String masReciente = libros.stream()
                .max(Comparator.comparingInt(Libro::getAnio).thenComparing(Libro::getTitulo))
                .map(Libro::getTitulo)
                .orElse("");

        List<Estudiante> estudiantes = estudianteRepository.listar();
        int estudiantesActivos = (int) estudiantes.stream().filter(Estudiante::isActivo).count();

        return new ResumenCatalogo(
                libros.size(),
                totalEjemplares,
                disponibles,
                titulosDisponibles,
                categorias.size(),
                categorias,
                anioMin,
                anioMax,
                estudiantes.size(),
                estudiantesActivos,
                masReciente);
    }
}
