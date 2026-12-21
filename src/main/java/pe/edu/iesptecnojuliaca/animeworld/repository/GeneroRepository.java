package pe.edu.iesptecnojuliaca.animeworld.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import pe.edu.iesptecnojuliaca.animeworld.model.Genero;

import java.util.List;
import java.util.Optional;

public interface GeneroRepository extends JpaRepository<Genero, Long> {

    Optional<Genero> findByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCase(String nombre);

    List<Genero> findAllByOrderByNombreAsc();

    @Query("""
            select g.id as id, g.nombre as nombre, g.descripcion as descripcion,
                   g.color as color, g.icono as icono, count(a.id) as totalAnimes
            from Genero g left join g.animes a
            group by g.id, g.nombre, g.descripcion, g.color, g.icono
            order by g.nombre asc
            """)
    List<GeneroResumenProjection> listarConTotal();

    interface GeneroResumenProjection {
        Long getId();

        String getNombre();

        String getDescripcion();

        String getColor();

        String getIcono();

        Long getTotalAnimes();
    }
}
