package pe.edu.iesptecnojuliaca.animeworld.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.iesptecnojuliaca.animeworld.model.EntradaLista;
import pe.edu.iesptecnojuliaca.animeworld.model.EstadoLista;

import java.util.List;
import java.util.Optional;

public interface EntradaListaRepository extends JpaRepository<EntradaLista, Long> {

    @EntityGraph(attributePaths = {"anime", "anime.generos", "anime.estudio"})
    List<EntradaLista> findByUsuarioIdOrderByFechaActualizacionDesc(Long usuarioId);

    List<EntradaLista> findByUsuarioId(Long usuarioId);

    Optional<EntradaLista> findByUsuarioIdAndAnimeId(Long usuarioId, Long animeId);

    long countByUsuarioId(Long usuarioId);

    long countByUsuarioIdAndEstado(Long usuarioId, EstadoLista estado);

    long countByAnimeId(Long animeId);

    void deleteByAnimeId(Long animeId);
}
