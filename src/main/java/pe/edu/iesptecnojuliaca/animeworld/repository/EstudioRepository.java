package pe.edu.iesptecnojuliaca.animeworld.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.iesptecnojuliaca.animeworld.model.Estudio;

import java.util.List;
import java.util.Optional;

public interface EstudioRepository extends JpaRepository<Estudio, Long> {

    Optional<Estudio> findByNombreIgnoreCase(String nombre);

    List<Estudio> findAllByOrderByNombreAsc();
}
