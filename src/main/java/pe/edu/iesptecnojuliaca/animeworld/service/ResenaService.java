package pe.edu.iesptecnojuliaca.animeworld.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.iesptecnojuliaca.animeworld.dto.ResenaAdminDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.ResenaDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.ResenaRequest;
import pe.edu.iesptecnojuliaca.animeworld.exception.RecursoNoEncontradoException;
import pe.edu.iesptecnojuliaca.animeworld.model.Anime;
import pe.edu.iesptecnojuliaca.animeworld.model.Resena;
import pe.edu.iesptecnojuliaca.animeworld.repository.ResenaRepository;
import pe.edu.iesptecnojuliaca.animeworld.repository.UsuarioRepository;

import java.time.Instant;
import java.util.List;

@Service
public class ResenaService {

    private final ResenaRepository resenas;
    private final UsuarioRepository usuarios;
    private final AnimeService animeService;

    public ResenaService(ResenaRepository resenas,
                         UsuarioRepository usuarios,
                         AnimeService animeService) {
        this.resenas = resenas;
        this.usuarios = usuarios;
        this.animeService = animeService;
    }

    @Transactional(readOnly = true)
    public List<ResenaDto> listarPorAnime(Long animeId, Long usuarioId) {
        animeService.obtenerEntidad(animeId);
        return resenas.findByAnimeIdOrderByFechaDesc(animeId).stream()
                .map(r -> aDto(r, usuarioId))
                .toList();
    }

    @Transactional
    public ResenaDto crearOActualizar(Long usuarioId, Long animeId, ResenaRequest request) {
        Anime anime = animeService.obtenerEntidad(animeId);
        Resena resena = resenas.findByUsuarioIdAndAnimeId(usuarioId, animeId)
                .orElseGet(() -> {
                    Resena nueva = new Resena();
                    nueva.setUsuario(usuarios.getReferenceById(usuarioId));
                    nueva.setAnime(anime);
                    return nueva;
                });
        resena.setPuntuacion(request.puntuacion());
        resena.setComentario(request.comentario().trim());
        resena.setFecha(Instant.now());
        resena = resenas.save(resena);
        return aDto(resena, usuarioId);
    }

    @Transactional
    public void eliminarPropia(Long usuarioId, Long animeId) {
        Resena resena = resenas.findByUsuarioIdAndAnimeId(usuarioId, animeId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No tienes una reseña registrada para este anime"));
        resenas.delete(resena);
    }

    @Transactional(readOnly = true)
    public List<ResenaAdminDto> listarTodas() {
        return resenas.findAllByOrderByFechaDesc().stream()
                .map(r -> new ResenaAdminDto(
                        r.getId(),
                        r.getAnime().getId(),
                        r.getAnime().getTitulo(),
                        r.getUsuario().getId(),
                        r.getUsuario().getNombre(),
                        r.getUsuario().getUsername(),
                        r.getPuntuacion(),
                        r.getComentario(),
                        r.getFecha()))
                .toList();
    }

    @Transactional
    public void eliminarComoAdmin(Long id) {
        Resena resena = resenas.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Reseña no encontrada: " + id));
        resenas.delete(resena);
    }

    private ResenaDto aDto(Resena resena, Long usuarioId) {
        return new ResenaDto(
                resena.getId(),
                resena.getUsuario().getId(),
                resena.getUsuario().getNombre(),
                resena.getUsuario().getUsername(),
                resena.getUsuario().getAvatarUrl(),
                resena.getPuntuacion(),
                resena.getComentario(),
                resena.getFecha(),
                usuarioId != null && usuarioId.equals(resena.getUsuario().getId()));
    }
}
