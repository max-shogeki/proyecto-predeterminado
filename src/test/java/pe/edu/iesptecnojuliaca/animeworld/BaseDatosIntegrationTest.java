package pe.edu.iesptecnojuliaca.animeworld;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.iesptecnojuliaca.animeworld.config.DataInitializer;
import pe.edu.iesptecnojuliaca.animeworld.model.Anime;
import pe.edu.iesptecnojuliaca.animeworld.model.Favorito;
import pe.edu.iesptecnojuliaca.animeworld.model.Genero;
import pe.edu.iesptecnojuliaca.animeworld.model.Resena;
import pe.edu.iesptecnojuliaca.animeworld.model.Usuario;
import pe.edu.iesptecnojuliaca.animeworld.repository.AnimeRepository;
import pe.edu.iesptecnojuliaca.animeworld.repository.EntradaListaRepository;
import pe.edu.iesptecnojuliaca.animeworld.repository.EpisodioRepository;
import pe.edu.iesptecnojuliaca.animeworld.repository.EstudioRepository;
import pe.edu.iesptecnojuliaca.animeworld.repository.FavoritoRepository;
import pe.edu.iesptecnojuliaca.animeworld.repository.GeneroRepository;
import pe.edu.iesptecnojuliaca.animeworld.repository.ResenaRepository;
import pe.edu.iesptecnojuliaca.animeworld.repository.UsuarioRepository;
import pe.edu.iesptecnojuliaca.animeworld.service.AnimeService;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas de base de datos: esquema generado por JPA, datos semilla, relaciones,
 * restricciones de integridad e idempotencia del inicializador.
 */
@SpringBootTest
@Transactional
class BaseDatosIntegrationTest {

    @Autowired
    private UsuarioRepository usuarios;
    @Autowired
    private AnimeRepository animes;
    @Autowired
    private GeneroRepository generos;
    @Autowired
    private EstudioRepository estudios;
    @Autowired
    private EpisodioRepository episodios;
    @Autowired
    private FavoritoRepository favoritos;
    @Autowired
    private EntradaListaRepository listas;
    @Autowired
    private ResenaRepository resenas;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private DataInitializer dataInitializer;
    @Autowired
    private AnimeService animeService;

    @Test
    void elEsquemaSeCreaYSembraElCatalogoYLaActividadDemo() {
        assertEquals(2, usuarios.count());
        assertEquals(15, generos.count());
        assertEquals(53, estudios.count(), "Debe haber 53 estudios distintos sembrados");
        assertEquals(125, animes.count());
        assertTrue(episodios.count() >= 1000, "Debe haber episodios sembrados");
        assertEquals(3, favoritos.count());
        assertEquals(6, listas.count());
        assertEquals(4, resenas.count());

        Usuario demo = usuarios.findByUsernameIgnoreCase("demo").orElseThrow();
        assertEquals("USER", demo.getRol().name());
        assertTrue(demo.isActivo());
        assertEquals(3, favoritos.countByUsuarioId(demo.getId()));
        assertEquals(6, listas.countByUsuarioId(demo.getId()));
        assertEquals(2, resenas.countByUsuarioId(demo.getId()));

        Usuario admin = usuarios.findByUsernameIgnoreCase("admin").orElseThrow();
        assertEquals("ADMIN", admin.getRol().name());
    }

    @Test
    void lasContrasenasSeAlmacenanCifradasConBcrypt() {
        Usuario demo = usuarios.findByUsernameIgnoreCase("demo").orElseThrow();
        assertNotEquals("Demo123!", demo.getPassword());
        assertTrue(demo.getPassword().startsWith("$2"), "BCrypt produce hashes que empiezan con $2");
        assertTrue(passwordEncoder.matches("Demo123!", demo.getPassword()));
        assertFalse(passwordEncoder.matches("otra-clave", demo.getPassword()));

        Usuario admin = usuarios.findByUsernameIgnoreCase("admin").orElseThrow();
        assertNotEquals(demo.getPassword(), admin.getPassword(), "Cada hash usa una sal distinta");
        assertTrue(passwordEncoder.matches("Admin123!", admin.getPassword()));
    }

    @Test
    void lasRelacionesEntreEntidadesSeRecuperanCorrectamente() {
        Anime frieren = animes.findByTituloIgnoreCase("Frieren: Beyond Journey's End").orElseThrow();
        assertEquals("Madhouse", frieren.getEstudio().getNombre());
        assertEquals(4, frieren.getGeneros().size());
        assertEquals(12, episodios.findByAnimeIdOrderByNumeroAsc(frieren.getId()).size());
        assertEquals("OTONO", frieren.getTemporada().name());

        Usuario demo = usuarios.findByUsernameIgnoreCase("demo").orElseThrow();
        assertTrue(favoritos.existsByUsuarioIdAndAnimeId(demo.getId(), frieren.getId()));
        assertTrue(listas.findByUsuarioIdAndAnimeId(demo.getId(), frieren.getId()).isPresent());
        assertTrue(resenas.findByUsuarioIdAndAnimeId(demo.getId(), frieren.getId()).isPresent());
        assertEquals(1, resenas.promedioPorAnime(frieren.getId()) == null ? 0 : 1);

        Genero aventura = generos.findByNombreIgnoreCase("Aventura").orElseThrow();
        assertTrue(aventura.getAnimes().stream().anyMatch(a -> a.getId().equals(frieren.getId())));
    }

    @Test
    void elInicializadorEsIdempotenteYNoDuplicaDatos() {
        long usuariosAntes = usuarios.count();
        long animesAntes = animes.count();
        long generosAntes = generos.count();
        long resenasAntes = resenas.count();
        long favoritosAntes = favoritos.count();

        dataInitializer.run(new DefaultApplicationArguments(new String[0]));

        assertEquals(usuariosAntes, usuarios.count());
        assertEquals(animesAntes, animes.count());
        assertEquals(generosAntes, generos.count());
        assertEquals(resenasAntes, resenas.count());
        assertEquals(favoritosAntes, favoritos.count());
    }

    @Test
    void noSePuedenDuplicarNombresDeUsuario() {
        Usuario duplicado = new Usuario();
        duplicado.setNombre("Otro Demo");
        duplicado.setUsername("demo");
        duplicado.setEmail("unico@animeworld.pe");
        duplicado.setPassword(passwordEncoder.encode("Clave12345!"));
        duplicado.setRol(pe.edu.iesptecnojuliaca.animeworld.model.Rol.USER);
        duplicado.setActivo(true);
        duplicado.setFechaRegistro(Instant.now());

        assertThrows(DataIntegrityViolationException.class, () -> usuarios.saveAndFlush(duplicado));
    }

    @Test
    void noSePuedeRepetirUnFavoritoParaElMismoUsuarioYAnime() {
        Usuario demo = usuarios.findByUsernameIgnoreCase("demo").orElseThrow();
        Anime anime = animes.findByTituloIgnoreCase("Fullmetal Alchemist: Brotherhood").orElseThrow();

        Favorito repetido = new Favorito(demo, anime);
        assertThrows(DataIntegrityViolationException.class, () -> favoritos.saveAndFlush(repetido));
    }

    @Test
    void noSePuedeRepetirUnaResenaDelMismoUsuarioParaElMismoAnime() {
        Usuario demo = usuarios.findByUsernameIgnoreCase("demo").orElseThrow();
        Anime anime = animes.findByTituloIgnoreCase("Fullmetal Alchemist: Brotherhood").orElseThrow();

        Resena repetida = new Resena();
        repetida.setUsuario(demo);
        repetida.setAnime(anime);
        repetida.setPuntuacion(9);
        repetida.setComentario("Reseña duplicada para probar la restricción única.");
        repetida.setFecha(Instant.now());

        assertThrows(DataIntegrityViolationException.class, () -> resenas.saveAndFlush(repetida));
    }

    @Test
    void eliminarUnAnimeLimpiaSuActividadRelacionada() {
        Anime onePiece = animes.findByTituloIgnoreCase("One Piece").orElseThrow();
        long id = onePiece.getId();
        assertTrue(listas.countByAnimeId(id) > 0, "La actividad demo debe incluir One Piece en una lista");

        animeService.eliminar(id);

        assertTrue(animes.findById(id).isEmpty());
        assertEquals(0, listas.countByAnimeId(id));
        assertEquals(0, favoritos.countByAnimeId(id));
        assertEquals(0, resenas.countByAnimeId(id));
        assertEquals(0, episodios.countByAnimeId(id));
    }
}
