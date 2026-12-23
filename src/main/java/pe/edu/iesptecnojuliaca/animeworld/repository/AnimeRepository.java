package pe.edu.iesptecnojuliaca.animeworld.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.iesptecnojuliaca.animeworld.model.Anime;
import pe.edu.iesptecnojuliaca.animeworld.model.EstadoAnime;
import pe.edu.iesptecnojuliaca.animeworld.model.Temporada;

import java.util.List;
import java.util.Optional;

public interface AnimeRepository extends JpaRepository<Anime, Long>, JpaSpecificationExecutor<Anime> {

    Optional<Anime> findByTituloIgnoreCase(String titulo);

    boolean existsByTituloIgnoreCase(String titulo);

    @EntityGraph(attributePaths = {"generos", "estudio"})
    @Override
    Page<Anime> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"generos", "estudio"})
    List<Anime> findTop6ByOrderByPopularidadDesc();

    @EntityGraph(attributePaths = {"generos", "estudio"})
    List<Anime> findTop6ByOrderByPuntuacionDesc();

    @EntityGraph(attributePaths = {"generos", "estudio"})
    List<Anime> findTop6ByOrderByFechaCreacionDesc();

    @EntityGraph(attributePaths = {"generos", "estudio"})
    List<Anime> findByTemporadaAndAnioOrderByPopularidadDesc(Temporada temporada, Integer anio, Pageable pageable);

    @EntityGraph(attributePaths = {"generos", "estudio"})
    @Query("select a from Anime a where a.estado = :estado order by a.puntuacion desc")
    List<Anime> listarPorEstado(@Param("estado") EstadoAnime estado, Pageable pageable);

    @EntityGraph(attributePaths = {"generos", "estudio"})
    @Query("""
            select distinct a from Anime a join a.generos g
            where g.id = :generoId and a.id <> :excluirId
            order by a.puntuacion desc
            """)
    List<Anime> similares(@Param("generoId") Long generoId,
                          @Param("excluirId") Long excluirId,
                          Pageable pageable);

    long countByEstado(EstadoAnime estado);

    Optional<Anime> findByMalId(Long malId);

    @EntityGraph(attributePaths = {"generos", "estudio"})
    @Query("select distinct a from Anime a join a.generos g where g.id = :generoId order by a.popularidad desc, a.puntuacion desc")
    List<Anime> porGenero(@Param("generoId") Long generoId, Pageable pageable);

    @EntityGraph(attributePaths = {"generos", "estudio"})
    @Query("""
            select a from Anime a
            where a.estado = pe.edu.iesptecnojuliaca.animeworld.model.EstadoAnime.PROXIMAMENTE
               or a.anio >= :anio
            order by a.anio desc, a.popularidad desc
            """)
    List<Anime> proximosEstrenos(@Param("anio") Integer anio, Pageable pageable);

    @Query("select coalesce(max(a.puntuacion), 10.0) from Anime a")
    Double puntuacionMaxima();

    @Query("select coalesce(max(a.popularidad), 0) from Anime a")
    Long popularidadMaxima();

    @Query("select coalesce(sum(a.episodios), 0) from Anime a")
    long sumarEpisodios();

    @Query("select distinct a.anio from Anime a order by a.anio desc")
    List<Integer> aniosDisponibles();

    @Query("select count(a) from Anime a join a.generos g where g.id = :generoId")
    long contarPorGenero(@Param("generoId") Long generoId);

    @Query("select max(a.anio) from Anime a")
    Integer anioMaximo();
}
