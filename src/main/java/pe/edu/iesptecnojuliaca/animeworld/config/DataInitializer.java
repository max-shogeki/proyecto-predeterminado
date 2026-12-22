package pe.edu.iesptecnojuliaca.animeworld.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.iesptecnojuliaca.animeworld.dto.FichaAnimeDto;
import pe.edu.iesptecnojuliaca.animeworld.model.Anime;
import pe.edu.iesptecnojuliaca.animeworld.model.EntradaLista;
import pe.edu.iesptecnojuliaca.animeworld.model.Episodio;
import pe.edu.iesptecnojuliaca.animeworld.model.EstadoAnime;
import pe.edu.iesptecnojuliaca.animeworld.model.EstadoLista;
import pe.edu.iesptecnojuliaca.animeworld.model.Estudio;
import pe.edu.iesptecnojuliaca.animeworld.model.Favorito;
import pe.edu.iesptecnojuliaca.animeworld.model.Genero;
import pe.edu.iesptecnojuliaca.animeworld.model.Resena;
import pe.edu.iesptecnojuliaca.animeworld.model.Rol;
import pe.edu.iesptecnojuliaca.animeworld.model.Temporada;
import pe.edu.iesptecnojuliaca.animeworld.model.TipoAnime;
import pe.edu.iesptecnojuliaca.animeworld.model.Usuario;
import pe.edu.iesptecnojuliaca.animeworld.repository.AnimeRepository;
import pe.edu.iesptecnojuliaca.animeworld.repository.EntradaListaRepository;
import pe.edu.iesptecnojuliaca.animeworld.repository.EpisodioRepository;
import pe.edu.iesptecnojuliaca.animeworld.repository.EstudioRepository;
import pe.edu.iesptecnojuliaca.animeworld.repository.FavoritoRepository;
import pe.edu.iesptecnojuliaca.animeworld.repository.GeneroRepository;
import pe.edu.iesptecnojuliaca.animeworld.repository.ResenaRepository;
import pe.edu.iesptecnojuliaca.animeworld.repository.UsuarioRepository;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Carga inicial idempotente de AnimeWorld.
 * Asegura géneros, usuarios y actividad demo, e inserta solo los animes,
 * estudios y episodios que falten; además sincroniza en los animes existentes
 * los géneros y las rutas JPG de portada/banner pendientes, de modo que la base
 * H2 persistente conserva los cambios del usuario entre reinicios.
 */
@Component
public class DataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private static final String[] TITULOS_EPISODIOS = {
            "El despertar", "Sombras del pasado", "Un encuentro inesperado", "La decisión",
            "Más allá del límite", "Reencuentro", "La verdad oculta", "Hacia el horizonte",
            "La prueba final", "Un nuevo comienzo", "El precio de la libertad", "Ecos del futuro"
    };

    private final UsuarioRepository usuarios;
    private final GeneroRepository generos;
    private final EstudioRepository estudios;
    private final AnimeRepository animes;
    private final EpisodioRepository episodios;
    private final FavoritoRepository favoritos;
    private final EntradaListaRepository listas;
    private final ResenaRepository resenas;
    private final PasswordEncoder passwordEncoder;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public DataInitializer(UsuarioRepository usuarios,
                           GeneroRepository generos,
                           EstudioRepository estudios,
                           AnimeRepository animes,
                           EpisodioRepository episodios,
                           FavoritoRepository favoritos,
                           EntradaListaRepository listas,
                           ResenaRepository resenas,
                           PasswordEncoder passwordEncoder) {
        this.usuarios = usuarios;
        this.generos = generos;
        this.estudios = estudios;
        this.animes = animes;
        this.episodios = episodios;
        this.favoritos = favoritos;
        this.listas = listas;
        this.resenas = resenas;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        Map<String, Genero> mapaGeneros = asegurarGeneros();
        Map<String, Estudio> mapaEstudios = new HashMap<>();
        List<SeedAnime> catalogo = catalogoSemilla();
        Map<String, FichaSeed> dataset = cargarDataset();
        sembrarCatalogo(catalogo, mapaGeneros, mapaEstudios, dataset);
        actualizarCatalogo(catalogo, mapaGeneros, dataset);

        Usuario admin = usuarios.findByUsernameIgnoreCase("admin")
                .orElseGet(() -> crearUsuario("Administrador AnimeWorld", "admin",
                        "admin@animeworld.pe", "Admin123!", Rol.ADMIN, "Moderador del catálogo y la comunidad"));
        Usuario demo = usuarios.findByUsernameIgnoreCase("demo")
                .orElseGet(() -> crearUsuario("Demo Otaku", "demo",
                        "demo@animeworld.pe", "Demo123!", Rol.USER, "Fan del shonen, el seinen y los clásicos"));

        if (favoritos.count() == 0 && listas.count() == 0 && resenas.count() == 0) {
            sembrarActividadDemo(demo, admin);
        }
    }

    private Map<String, Genero> asegurarGeneros() {
        List<Genero> base = List.of(
                new Genero("Acción", "Combates intensos, héroes y desafíos constantes.", "#ef4444", "⚔️"),
                new Genero("Aventura", "Viajes, descubrimientos y mundos por explorar.", "#f59e0b", "🗺️"),
                new Genero("Comedia", "Situaciones divertidas y personajes carismáticos.", "#eab308", "😂"),
                new Genero("Drama", "Historias emotivas centradas en los personajes.", "#ec4899", "🎭"),
                new Genero("Fantasía", "Magia, criaturas y mundos imaginarios.", "#8b5cf6", "🐉"),
                new Genero("Ciencia Ficción", "Tecnología, futuro y preguntas sobre la humanidad.", "#22d3ee", "🚀"),
                new Genero("Misterio", "Enigmas, pistas y verdades ocultas.", "#6366f1", "🕵️"),
                new Genero("Romance", "Relaciones, sentimientos y encuentros especiales.", "#fb7185", "💘"),
                new Genero("Slice of Life", "El día a día contado con calma y sensibilidad.", "#f472b6", "🌸"),
                new Genero("Sobrenatural", "Espíritus, poderes y fenómenos inexplicables.", "#a855f7", "👻"),
                new Genero("Terror", "Tensión, miedo y amenazas inquietantes.", "#64748b", "💀"),
                new Genero("Psicológico", "Conflictos mentales, dilemas y giros inesperados.", "#14b8a6", "🧠"),
                new Genero("Deportes", "Superación, trabajo en equipo y competencia.", "#22c55e", "⚽"),
                new Genero("Isekai", "Mundos paralelos, reencarnaciones y segundas oportunidades.", "#a78bfa", "🌌"),
                new Genero("Escolar", "Vida estudiantil, clubes y amistades que marcan una etapa.", "#60a5fa", "🏫"),
                new Genero("Histórico", "Historias ambientadas en épocas y civilizaciones del pasado.", "#d97706", "🏯"),
                new Genero("Musical", "Relatos donde la música, las bandas y el escenario son protagonistas.", "#ec4899", "🎵"),
                new Genero("Mecha", "Robots gigantes, tecnología y batallas a gran escala.", "#0ea5e9", "🤖")
        );
        Map<String, Genero> mapa = new HashMap<>();
        for (Genero genero : base) {
            Genero guardado = generos.findByNombreIgnoreCase(genero.getNombre())
                    .orElseGet(() -> generos.save(genero));
            mapa.put(guardado.getNombre(), guardado);
        }
        generos.findByNombreIgnoreCase("Música").ifPresent(genero -> {
            if (genero.getAnimes().isEmpty()) {
                generos.delete(genero);
            }
        });
        return mapa;
    }

    private Estudio asegurarEstudio(Map<String, Estudio> cache, String nombre, String pais, Integer fundacion) {
        return cache.computeIfAbsent(nombre, clave -> estudios.findByNombreIgnoreCase(clave)
                .orElseGet(() -> estudios.save(new Estudio(clave, pais, fundacion))));
    }

    private Usuario crearUsuario(String nombre, String username, String email,
                                 String passwordPlano, Rol rol, String bio) {
        Usuario usuario = new Usuario();
        usuario.setNombre(nombre);
        usuario.setUsername(username);
        usuario.setEmail(email);
        usuario.setPassword(passwordEncoder.encode(passwordPlano));
        usuario.setRol(rol);
        usuario.setActivo(true);
        usuario.setFechaRegistro(Instant.now());
        usuario.setBio(bio);
        return usuarios.save(usuario);
    }

    private List<SeedAnime> catalogoSemilla() {
        List<SeedAnime> catalogo = new ArrayList<>(List.of(
                new SeedAnime("fma-brotherhood", "Fullmetal Alchemist: Brotherhood",
                        "Hagane no Renkinjutsushi: Fullmetal Alchemist",
                        "Dos hermanos alquimistas buscan la Piedra Filosofal para recuperar sus cuerpos y descubren una conspiración que amenaza a todo el país.",
                        2009, Temporada.VERANO, EstadoAnime.FINALIZADO, TipoAnime.TV,
                        64, 24, 9.1, 980_000, "Bones", "Japón", 1998,
                        "Acción", "Aventura", "Drama", "Fantasía"),
                new SeedAnime("attack-on-titan", "Attack on Titan", "Shingeki no Kyojin",
                        "La humanidad sobrevive tras enormes murallas mientras titanes devoran a los humanos. Eren jurará exterminarlos y descubrir la verdad del mundo.",
                        2013, Temporada.PRIMAVERA, EstadoAnime.FINALIZADO, TipoAnime.TV,
                        25, 24, 9.0, 950_000, "Wit Studio", "Japón", 2012,
                        "Acción", "Drama", "Fantasía", "Misterio"),
                new SeedAnime("death-note", "Death Note", "Desu Noto",
                        "Un estudiante brillante encuentra un cuaderno capaz de matar a quien se nombre en él y entra en un duelo intelectual con el detective L.",
                        2006, Temporada.OTONO, EstadoAnime.FINALIZADO, TipoAnime.TV,
                        37, 23, 8.7, 920_000, "Madhouse", "Japón", 1972,
                        "Misterio", "Psicológico", "Sobrenatural"),
                new SeedAnime("one-piece", "One Piece", "Wan Pisu",
                        "Monkey D. Luffy reúne una tripulación y navega por el Grand Line en busca del tesoro legendario que lo convertirá en el Rey de los Piratas.",
                        1999, Temporada.OTONO, EstadoAnime.EN_EMISION, TipoAnime.TV,
                        1100, 24, 8.7, 990_000, "Toei Animation", "Japón", 1948,
                        "Aventura", "Acción", "Comedia", "Fantasía"),
                new SeedAnime("naruto-shippuden", "Naruto Shippuden", "Naruto Shippuden",
                        "Tras entrenar lejos de la aldea, Naruto regresa para enfrentar a la organización Akatsuki y proteger a sus amigos.",
                        2007, Temporada.INVIERNO, EstadoAnime.FINALIZADO, TipoAnime.TV,
                        500, 23, 8.3, 870_000, "Pierrot", "Japón", 1979,
                        "Acción", "Aventura", "Fantasía"),
                new SeedAnime("demon-slayer", "Demon Slayer: Kimetsu no Yaiba", "Kimetsu no Yaiba",
                        "Tanjiro se convierte en cazador de demonios para vengar a su familia y encontrar la cura que devuelva su humanidad a su hermana Nezuko.",
                        2019, Temporada.PRIMAVERA, EstadoAnime.EN_EMISION, TipoAnime.TV,
                        63, 24, 8.6, 930_000, "ufotable", "Japón", 2000,
                        "Acción", "Fantasía", "Sobrenatural"),
                new SeedAnime("jujutsu-kaisen", "Jujutsu Kaisen", "Jujutsu Kaisen",
                        "Yuji Itadori ingiere un dedo maldito y comparte su cuerpo con el rey de las maldiciones. Ahora estudia en una escuela de hechicería para proteger a inocentes.",
                        2020, Temporada.OTONO, EstadoAnime.EN_EMISION, TipoAnime.TV,
                        47, 24, 8.6, 900_000, "MAPPA", "Japón", 2011,
                        "Acción", "Fantasía", "Sobrenatural"),
                new SeedAnime("my-hero-academia", "My Hero Academia", "Boku no Hero Academia",
                        "En un mundo donde casi todos tienen superpoderes, Izuku Midoriya, nacido sin don, sueña con convertirse en el héroe número uno.",
                        2016, Temporada.PRIMAVERA, EstadoAnime.EN_EMISION, TipoAnime.TV,
                        159, 24, 8.0, 840_000, "Bones", "Japón", 1998,
                        "Acción", "Comedia", "Aventura"),
                new SeedAnime("steins-gate", "Steins;Gate", "Shutainzu Geto",
                        "Un autoproclamado científico loco descubre por accidente cómo enviar mensajes al pasado y desata consecuencias que cambiarán el futuro.",
                        2011, Temporada.PRIMAVERA, EstadoAnime.FINALIZADO, TipoAnime.TV,
                        24, 24, 9.0, 800_000, "White Fox", "Japón", 2007,
                        "Ciencia Ficción", "Drama", "Misterio", "Psicológico"),
                new SeedAnime("cowboy-bebop", "Cowboy Bebop", "Kauboi Bibappu",
                        "Una tripulación de cazarrecompensas viaja por el sistema solar a bordo del Bebop, persiguiendo criminales y su propio pasado.",
                        1998, Temporada.PRIMAVERA, EstadoAnime.FINALIZADO, TipoAnime.TV,
                        26, 24, 8.8, 760_000, "Sunrise", "Japón", 1972,
                        "Acción", "Ciencia Ficción", "Drama"),
                new SeedAnime("your-name", "Your Name", "Kimi no Na wa",
                        "Dos adolescentes que no se conocen intercambian cuerpos mientras duermen y se embarcan en una búsqueda que desafía al tiempo y al destino.",
                        2016, Temporada.VERANO, EstadoAnime.FINALIZADO, TipoAnime.PELICULA,
                        1, 106, 8.8, 850_000, "CoMix Wave Films", "Japón", 2007,
                        "Romance", "Drama", "Sobrenatural"),
                new SeedAnime("viaje-de-chihiro", "El viaje de Chihiro", "Sen to Chihiro no Kamikakushi",
                        "Chihiro entra sin querer a un mundo de espíritus y deberá trabajar en una casa de baños mágica para rescatar a sus padres.",
                        2001, Temporada.VERANO, EstadoAnime.FINALIZADO, TipoAnime.PELICULA,
                        1, 125, 8.8, 780_000, "Studio Ghibli", "Japón", 1985,
                        "Aventura", "Fantasía", "Drama"),
                new SeedAnime("chainsaw-man", "Chainsaw Man", "Chenso Man",
                        "Denji vive endeudado y acepta fusionarse con su demonio motosierra para enfrentar amenazas sobrenaturales a cambio de una vida mejor.",
                        2022, Temporada.OTONO, EstadoAnime.EN_EMISION, TipoAnime.TV,
                        12, 24, 8.5, 820_000, "MAPPA", "Japón", 2011,
                        "Acción", "Sobrenatural", "Terror"),
                new SeedAnime("spy-x-family", "Spy x Family", "Supai Famirii",
                        "Un espía debe formar una familia falsa para cumplir su misión, sin saber que su esposa es una asesina y su hija adoptiva puede leer la mente.",
                        2022, Temporada.PRIMAVERA, EstadoAnime.EN_EMISION, TipoAnime.TV,
                        37, 24, 8.4, 790_000, "Wit Studio", "Japón", 2012,
                        "Comedia", "Acción", "Slice of Life"),
                new SeedAnime("vinland-saga", "Vinland Saga", "Vinland Saga",
                        "Thorfinn busca venganza contra el hombre que mató a su padre, pero el viaje lo llevará a cuestionar el verdadero significado de ser un guerrero.",
                        2019, Temporada.VERANO, EstadoAnime.FINALIZADO, TipoAnime.TV,
                        48, 24, 8.8, 720_000, "Wit Studio", "Japón", 2012,
                        "Acción", "Aventura", "Drama"),
                new SeedAnime("frieren", "Frieren: Beyond Journey's End", "Sousou no Frieren",
                        "Después de derrotar al Rey Demonio, la elfa Frieren inicia un nuevo viaje para comprender los sentimientos de los humanos que la acompañaron.",
                        2023, Temporada.OTONO, EstadoAnime.FINALIZADO, TipoAnime.TV,
                        28, 24, 9.0, 880_000, "Madhouse", "Japón", 1972,
                        "Aventura", "Fantasía", "Drama", "Slice of Life"),
                new SeedAnime("mushoku-tensei", "Mushoku Tensei", "Mushoku Tensei: Isekai Ittara Honki Dasu",
                        "Un hombre reencarna en un mundo de magia y decide vivir esta segunda oportunidad sin arrepentimientos, formándose como mago desde niño.",
                        2021, Temporada.INVIERNO, EstadoAnime.FINALIZADO, TipoAnime.TV,
                        23, 24, 8.3, 700_000, "Studio Bind", "Japón", 2018,
                        "Isekai", "Fantasía", "Aventura", "Drama"),
                new SeedAnime("haikyuu", "Haikyuu!!", "Haikyuu!!",
                        "Shoyo Hinata, un estudiante de baja estatura, se une al equipo de voleibol de su preparatoria para demostrar que puede volar.",
                        2014, Temporada.PRIMAVERA, EstadoAnime.FINALIZADO, TipoAnime.TV,
                        25, 24, 8.7, 710_000, "Production I.G", "Japón", 1987,
                        "Deportes", "Comedia", "Drama", "Slice of Life"),
                new SeedAnime("chainsaw-man-reze", "Chainsaw Man: Arco del Reze", "Chainsaw Man: Reze-hen",
                        "El arco de la bomba lleva a Denji y a la misteriosa Reze a un enfrentamiento donde los sentimientos y la lealtad chocan.",
                        2026, Temporada.OTONO, EstadoAnime.EN_EMISION, TipoAnime.PELICULA,
                        1, 100, 8.7, 600_000, "MAPPA", "Japón", 2011,
                        "Acción", "Sobrenatural", "Terror"),
                new SeedAnime("frieren-t2", "Frieren: Temporada 2", "Sousou no Frieren 2nd Season",
                        "La travesía de Frieren continúa hacia el norte, con nuevos encuentros y recuerdos que dan forma a su relación con los humanos.",
                        2026, Temporada.OTONO, EstadoAnime.EN_EMISION, TipoAnime.TV,
                        12, 24, 8.9, 750_000, "Madhouse", "Japón", 1972,
                        "Aventura", "Fantasía", "Drama"),
                new SeedAnime("spy-x-family-t3", "Spy x Family: Temporada 3", "Spy x Family Season 3",
                        "La familia Forger regresa con nuevas misiones que ponen a prueba el equilibrio entre el deber y los lazos que han construido.",
                        2026, Temporada.OTONO, EstadoAnime.EN_EMISION, TipoAnime.TV,
                        12, 24, 8.5, 650_000, "Wit Studio", "Japón", 2012,
                        "Comedia", "Acción", "Slice of Life")
        ));
        catalogo.addAll(CatalogoAmpliado.lista());
        return catalogo;
    }

    private void sembrarCatalogo(List<SeedAnime> catalogo, Map<String, Genero> mapaGeneros,
                                 Map<String, Estudio> mapaEstudios, Map<String, FichaSeed> dataset) {
        for (SeedAnime datos : catalogo) {
            if (animes.findByTituloIgnoreCase(datos.titulo()).isPresent()) {
                continue;
            }
            Anime anime = new Anime();
            anime.setTitulo(datos.titulo());
            anime.setTituloOriginal(datos.tituloOriginal());
            anime.setSinopsis(datos.sinopsis());
            anime.setImagenUrl("/img/portadas/" + datos.slug() + ".jpg");
            anime.setBannerUrl("/img/banners/" + datos.slug() + ".jpg");
            anime.setAnio(datos.anio());
            anime.setTemporada(datos.temporada());
            anime.setEstado(datos.estado());
            anime.setTipo(datos.tipo());
            anime.setEpisodios(datos.episodios());
            anime.setDuracionMin(datos.duracion());
            anime.setPuntuacion(datos.puntuacion());
            anime.setPopularidad(datos.popularidad());
            anime.setEstudio(asegurarEstudio(mapaEstudios, datos.estudio(), datos.paisEstudio(), datos.fundacionEstudio()));
            anime.setFechaCreacion(Instant.now().minusSeconds((catalogo.size() - catalogo.indexOf(datos)) * 3600L));

            HashSet<Genero> generosAnime = new HashSet<>();
            for (String nombreGenero : datos.generos()) {
                generosAnime.add(mapaGeneros.get(nombreGenero));
            }
            anime.setGeneros(generosAnime);
            anime = animes.save(anime);

            FichaSeed ficha = dataset.get(datos.slug());
            if (ficha != null && ficha.episodios() != null && !ficha.episodios().isEmpty()) {
                aplicarFicha(anime, ficha, mapaGeneros);
            } else {
                generarEpisodiosSinteticos(anime, datos);
                if (ficha != null) {
                    aplicarFicha(anime, ficha, mapaGeneros);
                }
            }
        }
    }

    private void generarEpisodiosSinteticos(Anime anime, SeedAnime datos) {
        int totalEpisodios = Math.min(datos.episodios(), 12);
        LocalDate inicio = LocalDate.of(datos.anio(), mesInicio(datos.temporada()), 1);
        List<Episodio> lista = new ArrayList<>();
        for (int numero = 1; numero <= totalEpisodios; numero++) {
            Episodio episodio = new Episodio();
            episodio.setAnime(anime);
            episodio.setNumero(numero);
            episodio.setTitulo(datos.tipo() == TipoAnime.PELICULA
                    ? datos.titulo()
                    : "Episodio " + numero + ": " + TITULOS_EPISODIOS[(numero - 1) % TITULOS_EPISODIOS.length]);
            episodio.setSinopsis("Episodio " + numero + " de " + datos.titulo() + ".");
            episodio.setDuracionMin(datos.duracion());
            episodio.setFechaEmision(inicio.plusWeeks(numero - 1L));
            episodio.setImagenUrl("/img/banners/" + datos.slug() + ".jpg");
            lista.add(episodio);
        }
        episodios.saveAll(lista);
    }

    private void actualizarCatalogo(List<SeedAnime> catalogo, Map<String, Genero> mapaGeneros,
                                    Map<String, FichaSeed> dataset) {
        for (SeedAnime datos : catalogo) {
            animes.findByTituloIgnoreCase(datos.titulo()).ifPresent(anime -> {
                String portada = "/img/portadas/" + datos.slug() + ".jpg";
                String portadaAnterior = "/img/portadas/" + datos.slug() + ".svg";
                String banner = "/img/banners/" + datos.slug() + ".jpg";
                String bannerAnterior = "/img/banners/" + datos.slug() + ".svg";

                boolean cambios = false;
                if (anime.getImagenUrl() == null || anime.getImagenUrl().isBlank()
                        || anime.getImagenUrl().equals(portadaAnterior)) {
                    anime.setImagenUrl(portada);
                    cambios = true;
                }
                if (anime.getBannerUrl() == null || anime.getBannerUrl().isBlank()
                        || anime.getBannerUrl().equals(bannerAnterior)) {
                    anime.setBannerUrl(banner);
                    cambios = true;
                }
                if (anime.getGeneros() == null) {
                    anime.setGeneros(new HashSet<>());
                }
                for (String nombreGenero : datos.generos()) {
                    Genero genero = mapaGeneros.get(nombreGenero);
                    if (genero != null && anime.getGeneros().add(genero)) {
                        cambios = true;
                    }
                }

                FichaSeed ficha = dataset.get(datos.slug());
                if (ficha != null) {
                    if (ficha.malId() != null && !ficha.malId().equals(anime.getMalId())) {
                        anime.setMalId(ficha.malId());
                        cambios = true;
                    }
                    if (ficha.generosNuevos() != null) {
                        for (String nombreGenero : ficha.generosNuevos()) {
                            Genero genero = mapaGeneros.get(nombreGenero);
                            if (genero != null && anime.getGeneros().add(genero)) {
                                cambios = true;
                            }
                        }
                    }
                    String json = escribirJson(ficha.ficha());
                    if (json != null && !json.equals(anime.getFichaJson())) {
                        anime.setFichaJson(json);
                        cambios = true;
                    }
                }
                if (cambios) {
                    animes.save(anime);
                }

                if (ficha != null && ficha.episodios() != null && !ficha.episodios().isEmpty()) {
                    sincronizarEpisodios(anime, ficha.episodios());
                } else {
                    List<Episodio> lista = episodios.findByAnimeIdOrderByNumeroAsc(anime.getId());
                    boolean cambiosEpisodios = false;
                    for (Episodio episodio : lista) {
                        if (episodio.getImagenUrl() == null || episodio.getImagenUrl().isBlank()
                                || episodio.getImagenUrl().equals(bannerAnterior)) {
                            episodio.setImagenUrl(banner);
                            cambiosEpisodios = true;
                        }
                    }
                    if (cambiosEpisodios) {
                        episodios.saveAll(lista);
                    }
                }
            });
        }
    }

    private void aplicarFicha(Anime anime, FichaSeed datos, Map<String, Genero> mapaGeneros) {
        boolean cambios = false;
        if (datos.malId() != null && !datos.malId().equals(anime.getMalId())) {
            anime.setMalId(datos.malId());
            cambios = true;
        }
        if (datos.generosNuevos() != null) {
            for (String nombreGenero : datos.generosNuevos()) {
                Genero genero = mapaGeneros.get(nombreGenero);
                if (genero != null && anime.getGeneros().add(genero)) {
                    cambios = true;
                }
            }
        }
        String json = escribirJson(datos.ficha());
        if (json != null && !json.equals(anime.getFichaJson())) {
            anime.setFichaJson(json);
            cambios = true;
        }
        if (cambios) {
            animes.save(anime);
        }
        if (datos.episodios() != null && !datos.episodios().isEmpty()) {
            sincronizarEpisodios(anime, datos.episodios());
        }
    }

    /**
     * Sincroniza los episodios reales del dataset sin duplicar filas: actualiza los
     * existentes por número, inserta los que falten y elimina los sobrantes.
     */
    private void sincronizarEpisodios(Anime anime, List<EpisodioSeed> semilla) {
        List<Episodio> actuales = episodios.findByAnimeIdOrderByNumeroAsc(anime.getId());
        Map<Integer, Episodio> porNumero = new HashMap<>();
        for (Episodio episodio : actuales) {
            porNumero.put(episodio.getNumero(), episodio);
        }
        Set<Integer> numerosSemilla = new HashSet<>();
        List<Episodio> guardar = new ArrayList<>();
        for (EpisodioSeed dato : semilla) {
            if (dato.numero() == null || dato.numero() < 1 || !numerosSemilla.add(dato.numero())) {
                continue;
            }
            Episodio episodio = porNumero.get(dato.numero());
            boolean cambio = false;
            if (episodio == null) {
                episodio = new Episodio();
                episodio.setAnime(anime);
                episodio.setNumero(dato.numero());
                cambio = true;
            }
            String titulo = dato.titulo() == null || dato.titulo().isBlank()
                    ? "Episodio " + dato.numero() : recortar(dato.titulo(), 160);
            if (!Objects.equals(episodio.getTitulo(), titulo)) {
                episodio.setTitulo(titulo);
                cambio = true;
            }
            String sinopsis = dato.sinopsis() == null ? null : recortar(dato.sinopsis(), 1000);
            if (!Objects.equals(episodio.getSinopsis(), sinopsis)) {
                episodio.setSinopsis(sinopsis);
                cambio = true;
            }
            Integer duracion = dato.duracionMin() == null ? anime.getDuracionMin() : dato.duracionMin();
            if (!Objects.equals(episodio.getDuracionMin(), duracion)) {
                episodio.setDuracionMin(duracion);
                cambio = true;
            }
            LocalDate fecha = parsearFecha(dato.fechaEmision());
            if (!Objects.equals(episodio.getFechaEmision(), fecha)) {
                episodio.setFechaEmision(fecha);
                cambio = true;
            }
            String imagen = dato.imagenUrl() == null || dato.imagenUrl().isBlank()
                    ? anime.getBannerUrl() : dato.imagenUrl();
            if (!Objects.equals(episodio.getImagenUrl(), imagen)) {
                episodio.setImagenUrl(imagen);
                cambio = true;
            }
            if (cambio) {
                guardar.add(episodio);
            }
        }
        List<Episodio> eliminar = actuales.stream()
                .filter(e -> !numerosSemilla.contains(e.getNumero()))
                .toList();
        if (!eliminar.isEmpty()) {
            episodios.deleteAll(eliminar);
            episodios.flush();
        }
        if (!guardar.isEmpty()) {
            episodios.saveAll(guardar);
        }
    }

    private LocalDate parsearFecha(String fecha) {
        if (fecha == null || fecha.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(fecha.trim());
        } catch (Exception ex) {
            return null;
        }
    }

    private String recortar(String texto, int maximo) {
        String limpio = texto.trim();
        return limpio.length() <= maximo ? limpio : limpio.substring(0, maximo - 1).stripTrailing() + "…";
    }

    private String escribirJson(FichaAnimeDto ficha) {
        if (ficha == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(ficha);
        } catch (Exception ex) {
            log.warn("No se pudo serializar la ficha de anime: {}", ex.getMessage());
            return null;
        }
    }

    private Map<String, FichaSeed> cargarDataset() {
        ClassPathResource recurso = new ClassPathResource("datos/fichas.json");
        if (!recurso.exists()) {
            return Map.of();
        }
        try (var entrada = recurso.getInputStream()) {
            String contenido = new String(entrada.readAllBytes(), StandardCharsets.UTF_8);
            DatasetFichas dataset = objectMapper.readValue(contenido, DatasetFichas.class);
            if (dataset == null || dataset.animes() == null) {
                return Map.of();
            }
            return dataset.animes();
        } catch (Exception ex) {
            log.warn("No se pudo leer datos/fichas.json: {}", ex.getMessage());
            return Map.of();
        }
    }

    record DatasetFichas(Map<String, FichaSeed> animes) {
    }

    record FichaSeed(
            String titulo,
            Long malId,
            List<String> generosNuevos,
            FichaAnimeDto ficha,
            List<EpisodioSeed> episodios
    ) {
    }

    record EpisodioSeed(
            Integer numero,
            String titulo,
            String sinopsis,
            Integer duracionMin,
            String fechaEmision,
            String imagenUrl
    ) {
    }

    private void sembrarActividadDemo(Usuario demo, Usuario admin) {
        Anime fma = anime("Fullmetal Alchemist: Brotherhood");
        Anime frieren = anime("Frieren: Beyond Journey's End");
        Anime steins = anime("Steins;Gate");
        Anime deathNote = anime("Death Note");
        Anime onePiece = anime("One Piece");
        Anime demonSlayer = anime("Demon Slayer: Kimetsu no Yaiba");
        Anime attack = anime("Attack on Titan");
        Anime chainsaw = anime("Chainsaw Man");
        Anime jujutsu = anime("Jujutsu Kaisen");

        favoritos.saveAll(List.of(
                new Favorito(demo, fma),
                new Favorito(demo, frieren),
                new Favorito(demo, steins)));

        listas.saveAll(List.of(
                entrada(demo, onePiece, EstadoLista.VIENDO, 1050, null),
                entrada(demo, demonSlayer, EstadoLista.VIENDO, 45, null),
                entrada(demo, frieren, EstadoLista.COMPLETADO, 28, 10),
                entrada(demo, attack, EstadoLista.COMPLETADO, 25, 9),
                entrada(demo, chainsaw, EstadoLista.PENDIENTE, 0, null),
                entrada(demo, jujutsu, EstadoLista.EN_PAUSA, 20, 8)));

        resenas.saveAll(List.of(
                resena(demo, fma, 10,
                        "Una obra maestra. Cada personaje tiene motivaciones claras y el final cierra todas las tramas con enorme coherencia."),
                resena(demo, frieren, 10,
                        "Un viaje tranquilo y profundamente emotivo sobre el paso del tiempo y el valor de los vínculos."),
                resena(admin, deathNote, 9,
                        "El duelo entre Light y L mantiene una tensión extraordinaria durante toda la primera mitad."),
                resena(admin, steins, 10,
                        "Ciencia ficción con corazón: los viajes en el tiempo se usan para poner a prueba a los personajes, no solo como truco.")));
    }

    private Anime anime(String titulo) {
        return animes.findByTituloIgnoreCase(titulo)
                .orElseThrow(() -> new IllegalStateException("Anime semilla no encontrado: " + titulo));
    }

    private EntradaLista entrada(Usuario usuario, Anime anime, EstadoLista estado,
                                 int progreso, Integer puntuacionPersonal) {
        EntradaLista entrada = new EntradaLista();
        entrada.setUsuario(usuario);
        entrada.setAnime(anime);
        entrada.setEstado(estado);
        entrada.setProgreso(progreso);
        entrada.setPuntuacionPersonal(puntuacionPersonal);
        entrada.setFechaActualizacion(Instant.now());
        return entrada;
    }

    private Resena resena(Usuario usuario, Anime anime, int puntuacion, String comentario) {
        Resena resena = new Resena();
        resena.setUsuario(usuario);
        resena.setAnime(anime);
        resena.setPuntuacion(puntuacion);
        resena.setComentario(comentario);
        resena.setFecha(Instant.now());
        return resena;
    }

    private int mesInicio(Temporada temporada) {
        return switch (temporada) {
            case INVIERNO -> 1;
            case PRIMAVERA -> 4;
            case VERANO -> 7;
            case OTONO -> 10;
        };
    }
}
