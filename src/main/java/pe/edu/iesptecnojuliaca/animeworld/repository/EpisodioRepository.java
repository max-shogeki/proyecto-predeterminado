package pe.edu.iesptecnojuliaca.animeworld.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.iesptecnojuliaca.animeworld.model.Episodio;

import java.util.List;

public interface EpisodioRepository extends JpaRepository<Episodio, Long> {

    List<Episodio> findByAnimeIdOrderByNumeroAsc(Long animeId);

    long countByAnimeId(Long animeId);

    void deleteByAnimeId(Long animeId);
}
