package pe.edu.iesptecnojuliaca.animeworld.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.iesptecnojuliaca.animeworld.model.Rol;
import pe.edu.iesptecnojuliaca.animeworld.model.Usuario;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByUsernameIgnoreCase(String username);

    Optional<Usuario> findByEmailIgnoreCase(String email);

    Optional<Usuario> findByUsernameIgnoreCaseOrEmailIgnoreCase(String username, String email);

    boolean existsByUsernameIgnoreCase(String username);

    boolean existsByEmailIgnoreCase(String email);

    List<Usuario> findAllByOrderByFechaRegistroDesc();

    long countByRol(Rol rol);
}
