package pe.edu.iesptecnojuliaca.animeworld.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.iesptecnojuliaca.animeworld.model.Favorito;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface FavoritoRepository extends JpaRepository<Favorito, Long> {

    @EntityGraph(attributePaths = {"anime", "anime.generos", "anime.estudio"})
    List<Favorito> findByUsuarioIdOrderByFechaDesc(Long usuarioId);

    Optional<Favorito> findByUsuarioIdAndAnimeId(Long usuarioId, Long animeId);

    boolean existsByUsuarioIdAndAnimeId(Long usuarioId, Long animeId);

    long countByUsuarioId(Long usuarioId);

    long countByAnimeId(Long animeId);

    void deleteByUsuarioIdAndAnimeId(Long usuarioId, Long animeId);

    void deleteByAnimeId(Long animeId);

    @Query("select f.anime.id from Favorito f where f.usuario.id = :usuarioId")
    Set<Long> idsFavoritos(@Param("usuarioId") Long usuarioId);
}
