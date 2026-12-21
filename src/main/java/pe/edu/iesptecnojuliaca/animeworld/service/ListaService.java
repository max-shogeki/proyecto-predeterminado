package pe.edu.iesptecnojuliaca.animeworld.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.iesptecnojuliaca.animeworld.dto.AnimeResumenDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.EntradaListaDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.ListaRequest;
import pe.edu.iesptecnojuliaca.animeworld.exception.RecursoNoEncontradoException;
import pe.edu.iesptecnojuliaca.animeworld.model.Anime;
import pe.edu.iesptecnojuliaca.animeworld.model.EntradaLista;
import pe.edu.iesptecnojuliaca.animeworld.model.EstadoLista;
import pe.edu.iesptecnojuliaca.animeworld.repository.EntradaListaRepository;
import pe.edu.iesptecnojuliaca.animeworld.repository.UsuarioRepository;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ListaService {

    private final EntradaListaRepository entradas;
    private final UsuarioRepository usuarios;
    private final AnimeService animeService;

    public ListaService(EntradaListaRepository entradas,
                        UsuarioRepository usuarios,
                        AnimeService animeService) {
        this.entradas = entradas;
        this.usuarios = usuarios;
        this.animeService = animeService;
    }

    @Transactional(readOnly = true)
    public List<EntradaListaDto> listar(Long usuarioId) {
        List<EntradaLista> lista = entradas.findByUsuarioIdOrderByFechaActualizacionDesc(usuarioId);
        if (lista.isEmpty()) {
            return List.of();
        }
        List<Anime> animes = lista.stream().map(EntradaLista::getAnime).toList();
        Map<Long, AnimeResumenDto> resumenes = animeService.resumenes(animes, usuarioId).stream()
                .collect(Collectors.toMap(AnimeResumenDto::id, Function.identity()));
        return lista.stream()
                .map(entrada -> aDto(entrada, resumenes.get(entrada.getAnime().getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public EntradaListaDto obtener(Long usuarioId, Long animeId) {
        EntradaLista entrada = entradas.findByUsuarioIdAndAnimeId(usuarioId, animeId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "El anime no está en tu lista"));
        AnimeResumenDto resumen = animeService.resumen(entrada.getAnime(), usuarioId);
        return aDto(entrada, resumen);
    }

    @Transactional
    public EntradaListaDto guardar(Long usuarioId, Long animeId, ListaRequest request) {
        Anime anime = animeService.obtenerEntidad(animeId);
        EntradaLista entrada = entradas.findByUsuarioIdAndAnimeId(usuarioId, animeId)
                .orElseGet(() -> {
                    EntradaLista nueva = new EntradaLista();
                    nueva.setUsuario(usuarios.getReferenceById(usuarioId));
                    nueva.setAnime(anime);
                    return nueva;
                });

        int maximo = anime.getEpisodios() == null ? 0 : anime.getEpisodios();
        int progreso = request.progreso() != null
                ? request.progreso()
                : (entrada.getProgreso() == null ? 0 : entrada.getProgreso());
        if (request.estado() == EstadoLista.COMPLETADO && request.progreso() == null) {
            progreso = maximo;
        }
        if (request.estado() == EstadoLista.PENDIENTE && request.progreso() == null) {
            progreso = 0;
        }
        progreso = Math.max(0, Math.min(progreso, maximo));

        entrada.setEstado(request.estado());
        entrada.setProgreso(progreso);
        if (request.puntuacionPersonal() != null) {
            entrada.setPuntuacionPersonal(request.puntuacionPersonal());
        }
        entrada.setFechaActualizacion(Instant.now());

        entrada = entradas.save(entrada);
        AnimeResumenDto resumen = animeService.resumen(anime, usuarioId);
        return aDto(entrada, resumen);
    }

    @Transactional
    public void eliminar(Long usuarioId, Long animeId) {
        EntradaLista entrada = entradas.findByUsuarioIdAndAnimeId(usuarioId, animeId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "El anime no está en tu lista"));
        entradas.delete(entrada);
    }

    private EntradaListaDto aDto(EntradaLista entrada, AnimeResumenDto resumen) {
        return new EntradaListaDto(
                entrada.getId(),
                entrada.getEstado().name(),
                entrada.getProgreso() == null ? 0 : entrada.getProgreso(),
                entrada.getPuntuacionPersonal(),
                entrada.getFechaActualizacion(),
                resumen);
    }
}
