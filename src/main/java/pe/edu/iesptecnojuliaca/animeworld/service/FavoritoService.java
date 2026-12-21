package pe.edu.iesptecnojuliaca.animeworld.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.iesptecnojuliaca.animeworld.dto.AnimeResumenDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.FavoritoEstadoDto;
import pe.edu.iesptecnojuliaca.animeworld.model.Anime;
import pe.edu.iesptecnojuliaca.animeworld.model.Favorito;
import pe.edu.iesptecnojuliaca.animeworld.repository.FavoritoRepository;
import pe.edu.iesptecnojuliaca.animeworld.repository.UsuarioRepository;

import java.util.List;
import java.util.Optional;

@Service
public class FavoritoService {

    private final FavoritoRepository favoritos;
    private final UsuarioRepository usuarios;
    private final AnimeService animeService;

    public FavoritoService(FavoritoRepository favoritos,
                           UsuarioRepository usuarios,
                           AnimeService animeService) {
        this.favoritos = favoritos;
        this.usuarios = usuarios;
        this.animeService = animeService;
    }

    @Transactional(readOnly = true)
    public List<AnimeResumenDto> listar(Long usuarioId) {
        List<Anime> animes = favoritos.findByUsuarioIdOrderByFechaDesc(usuarioId).stream()
                .map(Favorito::getAnime)
                .toList();
        return animeService.resumenes(animes, usuarioId);
    }

    @Transactional
    public FavoritoEstadoDto alternar(Long usuarioId, Long animeId) {
        Anime anime = animeService.obtenerEntidad(animeId);
        Optional<Favorito> existente = favoritos.findByUsuarioIdAndAnimeId(usuarioId, animeId);
        if (existente.isPresent()) {
            favoritos.delete(existente.get());
            favoritos.flush();
            return new FavoritoEstadoDto(false, favoritos.countByAnimeId(animeId));
        }
        Favorito favorito = new Favorito(usuarios.getReferenceById(usuarioId), anime);
        favoritos.save(favorito);
        return new FavoritoEstadoDto(true, favoritos.countByAnimeId(animeId));
    }

    @Transactional
    public FavoritoEstadoDto eliminar(Long usuarioId, Long animeId) {
        animeService.obtenerEntidad(animeId);
        favoritos.deleteByUsuarioIdAndAnimeId(usuarioId, animeId);
        favoritos.flush();
        return new FavoritoEstadoDto(false, favoritos.countByAnimeId(animeId));
    }
}
