package pe.edu.iesptecnojuliaca.animeworld.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.iesptecnojuliaca.animeworld.model.Resena;

import java.util.List;
import java.util.Optional;

public interface ResenaRepository extends JpaRepository<Resena, Long> {

    @EntityGraph(attributePaths = {"usuario"})
    List<Resena> findByAnimeIdOrderByFechaDesc(Long animeId);

    Optional<Resena> findByUsuarioIdAndAnimeId(Long usuarioId, Long animeId);

    long countByAnimeId(Long animeId);

    void deleteByAnimeId(Long animeId);

    @EntityGraph(attributePaths = {"usuario", "anime"})
    List<Resena> findAllByOrderByFechaDesc();

    long countByUsuarioId(Long usuarioId);

    @Query("select avg(r.puntuacion) from Resena r where r.anime.id = :animeId")
    Double promedioPorAnime(@Param("animeId") Long animeId);
}
