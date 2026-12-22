package pe.edu.iesptecnojuliaca.animeworld.service;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.iesptecnojuliaca.animeworld.dto.AnimeAdminRequest;
import pe.edu.iesptecnojuliaca.animeworld.dto.AnimeDetalleDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.AnimeResumenDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.EntradaListaDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.EpisodioDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.EstadisticasDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.EstudioDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.FichaAnimeDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.FiltrosCatalogoDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.GeneroDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.GeneroSeccionDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.InicioDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.PaginaDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.RelacionDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.ResenaDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.TemporadaDto;
import pe.edu.iesptecnojuliaca.animeworld.exception.RecursoNoEncontradoException;
import pe.edu.iesptecnojuliaca.animeworld.exception.ReglaNegocioException;
import pe.edu.iesptecnojuliaca.animeworld.model.Anime;
import pe.edu.iesptecnojuliaca.animeworld.model.EntradaLista;
import pe.edu.iesptecnojuliaca.animeworld.model.Episodio;
import pe.edu.iesptecnojuliaca.animeworld.model.EstadoAnime;
import pe.edu.iesptecnojuliaca.animeworld.model.Estudio;
import pe.edu.iesptecnojuliaca.animeworld.model.Genero;
import pe.edu.iesptecnojuliaca.animeworld.model.Resena;
import pe.edu.iesptecnojuliaca.animeworld.model.Temporada;
import pe.edu.iesptecnojuliaca.animeworld.model.TipoAnime;
import pe.edu.iesptecnojuliaca.animeworld.repository.AnimeRepository;
import pe.edu.iesptecnojuliaca.animeworld.repository.EntradaListaRepository;
import pe.edu.iesptecnojuliaca.animeworld.repository.EpisodioRepository;
import pe.edu.iesptecnojuliaca.animeworld.repository.EstudioRepository;
import pe.edu.iesptecnojuliaca.animeworld.repository.FavoritoRepository;
import pe.edu.iesptecnojuliaca.animeworld.repository.GeneroRepository;
import pe.edu.iesptecnojuliaca.animeworld.repository.ResenaRepository;
import pe.edu.iesptecnojuliaca.animeworld.repository.UsuarioRepository;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class AnimeService {

    private static final int TAMANO_MAXIMO = 48;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private final AnimeRepository animes;
    private final FavoritoRepository favoritos;
    private final EntradaListaRepository listas;
    private final ResenaRepository resenas;
    private final EpisodioRepository episodios;
    private final EstudioRepository estudios;
    private final GeneroRepository generos;
    private final UsuarioRepository usuarios;
    private final GeneroService generoService;

    public AnimeService(AnimeRepository animes,
                        FavoritoRepository favoritos,
                        EntradaListaRepository listas,
                        ResenaRepository resenas,
                        EpisodioRepository episodios,
                        EstudioRepository estudios,
                        GeneroRepository generos,
                        UsuarioRepository usuarios,
                        GeneroService generoService) {
        this.animes = animes;
        this.favoritos = favoritos;
        this.listas = listas;
        this.resenas = resenas;
        this.episodios = episodios;
        this.estudios = estudios;
        this.generos = generos;
        this.usuarios = usuarios;
        this.generoService = generoService;
    }

    /**
     * Firma histórica usada por JikanService y sus pruebas.
     */
    @Transactional(readOnly = true)
    public PaginaDto<AnimeResumenDto> buscar(String q, Long generoId, String estado, String tipo,
                                             Integer anio, String orden, int pagina, int tamano,
                                             Long usuarioId) {
        return buscar(q, generoId, estado, tipo, anio, null, null, null, null,
                orden, pagina, tamano, usuarioId);
    }

    @Transactional(readOnly = true)
    public PaginaDto<AnimeResumenDto> buscar(String q, Long generoId, String estado, String tipo,
                                             Integer anio, String temporada, Long estudioId,
                                             Double puntuacionMin, Long popularidadMin,
                                             String orden, int pagina, int tamano,
                                             Long usuarioId) {
        EstadoAnime estadoFiltro = parsearEnum(EstadoAnime.class, estado, "estado");
        TipoAnime tipoFiltro = parsearEnum(TipoAnime.class, tipo, "tipo");
        Temporada temporadaFiltro = parsearEnum(Temporada.class, temporada, "temporada");

        int paginaSegura = Math.max(0, pagina);
        int tamanoSeguro = Math.min(TAMANO_MAXIMO, Math.max(1, tamano));

        Specification<Anime> especificacion = (root, query, cb) -> {
            List<Predicate> condiciones = new ArrayList<>();
            if (q != null && !q.isBlank()) {
                String patron = "%" + q.trim().toLowerCase(Locale.ROOT) + "%";
                condiciones.add(cb.or(
                        cb.like(cb.lower(root.get("titulo")), patron),
                        cb.like(cb.lower(cb.coalesce(root.get("tituloOriginal"), "")), patron),
                        cb.like(cb.lower(cb.coalesce(root.get("sinopsis"), "")), patron)));
            }
            if (generoId != null) {
                Join<Anime, Genero> joinGeneros = root.join("generos");
                condiciones.add(cb.equal(joinGeneros.get("id"), generoId));
                if (query != null) {
                    query.distinct(true);
                }
            }
            if (estadoFiltro != null) {
                condiciones.add(cb.equal(root.get("estado"), estadoFiltro));
            }
            if (tipoFiltro != null) {
                condiciones.add(cb.equal(root.get("tipo"), tipoFiltro));
            }
            if (temporadaFiltro != null) {
                condiciones.add(cb.equal(root.get("temporada"), temporadaFiltro));
            }
            if (anio != null) {
                condiciones.add(cb.equal(root.get("anio"), anio));
            }
            if (estudioId != null) {
                condiciones.add(cb.equal(root.get("estudio").get("id"), estudioId));
            }
            if (puntuacionMin != null) {
                condiciones.add(cb.greaterThanOrEqualTo(root.get("puntuacion"), puntuacionMin));
            }
            if (popularidadMin != null) {
                condiciones.add(cb.greaterThanOrEqualTo(root.get("popularidad"), popularidadMin));
            }
            return cb.and(condiciones.toArray(new Predicate[0]));
        };

        Page<Anime> page = animes.findAll(especificacion,
                PageRequest.of(paginaSegura, tamanoSeguro, resolverOrden(orden)));
        List<AnimeResumenDto> contenido = resumenes(page.getContent(), usuarioId);
        return new PaginaDto<>(contenido, page.getNumber(), page.getSize(), page.getTotalElements(),
                page.getTotalPages(), page.isFirst(), page.isLast());
    }

    @Transactional(readOnly = true)
    public AnimeDetalleDto detalle(Long id, Long usuarioId) {
        Anime anime = obtenerEntidad(id);
        FichaAnimeDto ficha = leerFicha(anime);

        boolean favorito = usuarioId != null
                && favoritos.existsByUsuarioIdAndAnimeId(usuarioId, id);
        EntradaLista entrada = usuarioId == null ? null
                : listas.findByUsuarioIdAndAnimeId(usuarioId, id).orElse(null);

        List<Resena> resenasAnime = resenas.findByAnimeIdOrderByFechaDesc(id);
        List<ResenaDto> resenasDto = resenasAnime.stream()
                .map(r -> aResenaDto(r, usuarioId))
                .toList();

        Double promedio = promedioRedondeado(resenas.promedioPorAnime(id));
        long totalFavoritos = favoritos.countByAnimeId(id);

        List<GeneroDto> generosDto = anime.getGeneros().stream()
                .sorted(Comparator.comparing(Genero::getNombre))
                .map(g -> new GeneroDto(g.getId(), g.getNombre(), g.getDescripcion(), g.getColor(),
                        g.getIcono(), animes.contarPorGenero(g.getId())))
                .toList();

        List<EpisodioDto> episodiosDto = episodios.findByAnimeIdOrderByNumeroAsc(id).stream()
                .map(this::aEpisodioDto)
                .toList();

        List<AnimeResumenDto> similares = List.of();
        Long generoPrincipal = anime.getGeneros().stream()
                .map(Genero::getId)
                .min(Long::compareTo)
                .orElse(null);
        if (generoPrincipal != null) {
            similares = resumenes(animes.similares(generoPrincipal, id, PageRequest.of(0, 6)), usuarioId);
        }

        List<AnimeResumenDto> recomendaciones = recomendacionesDeFicha(ficha, anime, similares, usuarioId);
        Map<Long, Long> mapaMalId = mapaMalIdAAnimeId();
        List<TemporadaDto> temporadas = ficha.temporadas().stream()
                .map(t -> resolverTemporada(t, mapaMalId)).toList();
        List<RelacionDto> relaciones = resolverRelaciones(ficha.relaciones(), mapaMalId);
        List<RelacionDto> adaptaciones = resolverRelaciones(ficha.adaptaciones(), mapaMalId);
        List<RelacionDto> manga = resolverRelaciones(ficha.manga(), mapaMalId);
        List<RelacionDto> franquicia = resolverRelaciones(ficha.franquicia(), mapaMalId);
        List<RelacionDto> peliculas = resolverRelaciones(ficha.peliculas(), mapaMalId);
        List<RelacionDto> ovas = resolverRelaciones(ficha.ovas(), mapaMalId);
        List<RelacionDto> especiales = resolverRelaciones(ficha.especiales(), mapaMalId);
        List<RelacionDto> secuelas = resolverRelaciones(ficha.secuelas(), mapaMalId);

        EstudioDto estudioDto = anime.getEstudio() == null ? null
                : new EstudioDto(anime.getEstudio().getId(), anime.getEstudio().getNombre(),
                        anime.getEstudio().getPais(), anime.getEstudio().getFundacion());

        return new AnimeDetalleDto(
                anime.getId(),
                anime.getTitulo(),
                anime.getTituloOriginal(),
                anime.getSinopsis(),
                anime.getImagenUrl(),
                anime.getBannerUrl(),
                anime.getAnio(),
                anime.getTemporada().name(),
                anime.getEstado().name(),
                anime.getTipo().name(),
                anime.getEpisodios(),
                anime.getDuracionMin(),
                anime.getPuntuacion(),
                anime.getPopularidad(),
                estudioDto,
                generosDto,
                episodiosDto,
                anime.getTrailerUrl(),
                anime.getMalId(),
                favorito,
                entrada == null ? null : entrada.getEstado().name(),
                entrada == null ? null : entrada.getProgreso(),
                entrada == null ? null : entrada.getPuntuacionPersonal(),
                totalFavoritos,
                resenasDto.size(),
                promedio,
                resenasDto,
                similares,
                ficha.tituloJapones(),
                ficha.tituloIngles(),
                ficha.sinonimos(),
                ficha.fechaEstreno(),
                ficha.fechaFin(),
                ficha.demografia(),
                ficha.clasificacion(),
                ficha.fuente(),
                ficha.duracionTexto(),
                ficha.emision(),
                ficha.productoras(),
                ficha.licenciantes(),
                ficha.autores(),
                ficha.openings(),
                ficha.endings(),
                ficha.fondo(),
                ficha.rankingMal(),
                ficha.miembrosMal(),
                ficha.favoritosMal(),
                ficha.puntuacionMal(),
                ficha.etiquetas(),
                ficha.personajes(),
                temporadas,
                ficha.galeria(),
                ficha.curiosidades(),
                ficha.premios(),
                relaciones,
                adaptaciones,
                manga,
                franquicia,
                peliculas,
                ovas,
                especiales,
                secuelas,
                recomendaciones);
    }

    private Map<Long, Long> mapaMalIdAAnimeId() {
        Map<Long, Long> mapa = new HashMap<>();
        for (Anime anime : animes.findAll()) {
            if (anime.getMalId() != null) {
                mapa.put(anime.getMalId(), anime.getId());
            }
        }
        return mapa;
    }

    private RelacionDto resolverRelacion(RelacionDto relacion, Map<Long, Long> mapaMalId) {
        Long animeId = relacion.malId() == null ? relacion.animeId() : mapaMalId.get(relacion.malId());
        return new RelacionDto(relacion.tipo(), relacion.titulo(), relacion.tituloJapones(),
                relacion.formato(), relacion.anio(), relacion.episodios(), relacion.imagenUrl(),
                animeId, relacion.malId());
    }

    private List<RelacionDto> resolverRelaciones(List<RelacionDto> relaciones, Map<Long, Long> mapaMalId) {
        return relaciones.stream().map(r -> resolverRelacion(r, mapaMalId)).toList();
    }

    private TemporadaDto resolverTemporada(TemporadaDto temporada, Map<Long, Long> mapaMalId) {
        Long animeId = temporada.malId() == null ? temporada.animeId() : mapaMalId.get(temporada.malId());
        return new TemporadaDto(temporada.numero(), temporada.titulo(), temporada.tituloJapones(),
                temporada.anio(), temporada.formato(), temporada.episodios(), temporada.estado(),
                temporada.relacion(), temporada.sinopsis(), temporada.imagenUrl(),
                animeId, temporada.malId());
    }

    @Transactional(readOnly = true)
    public InicioDto inicio(Long usuarioId) {
        List<Anime> topPopularidad = animes.findAll(
                PageRequest.of(0, 10, Sort.by(Sort.Order.desc("popularidad"), Sort.Order.desc("puntuacion"))))
                .getContent();
        List<AnimeResumenDto> popularesHistoricos = resumenes(topPopularidad, usuarioId);
        List<AnimeResumenDto> populares = popularesHistoricos.stream().limit(6).toList();
        List<AnimeResumenDto> hero = popularesHistoricos.stream().limit(5).toList();
        List<AnimeResumenDto> tendencias = popularesHistoricos.stream().limit(8).toList();

        List<AnimeResumenDto> mejorValorados = resumenes(
                animes.findTop6ByOrderByPuntuacionDesc(), usuarioId);

        LocalDate hoy = LocalDate.now();
        List<Anime> entidadesTemporada = animes.findByTemporadaAndAnioOrderByPopularidadDesc(
                temporadaDe(hoy), hoy.getYear(), PageRequest.of(0, 6));
        if (entidadesTemporada.isEmpty()) {
            entidadesTemporada = animes.listarPorEstado(EstadoAnime.EN_EMISION, PageRequest.of(0, 6));
        }
        List<AnimeResumenDto> temporada = resumenes(entidadesTemporada, usuarioId);

        List<AnimeResumenDto> recientes = resumenes(
                animes.findTop6ByOrderByFechaCreacionDesc(), usuarioId);

        List<Anime> entidadesProximas = animes.proximosEstrenos(hoy.getYear(), PageRequest.of(0, 8));
        if (entidadesProximas.isEmpty()) {
            entidadesProximas = animes.listarPorEstado(EstadoAnime.EN_EMISION, PageRequest.of(0, 8));
        }
        List<AnimeResumenDto> proximosEstrenos = resumenes(entidadesProximas, usuarioId);

        List<AnimeResumenDto> recomendados = recomendados(usuarioId, 8);

        List<GeneroSeccionDto> generosDestacados = new ArrayList<>();
        for (GeneroDto genero : generoService.listar()) {
            List<Anime> delGenero = animes.porGenero(genero.id(), PageRequest.of(0, 6));
            generosDestacados.add(new GeneroSeccionDto(genero, resumenes(delGenero, usuarioId)));
        }

        AnimeResumenDto destacado = !hero.isEmpty() ? hero.get(0)
                : (!mejorValorados.isEmpty() ? mejorValorados.get(0) : null);

        return new InicioDto(
                destacado,
                populares,
                mejorValorados,
                temporada,
                recientes,
                generoService.listar(),
                estadisticas(),
                hero,
                tendencias,
                proximosEstrenos,
                recomendados,
                popularesHistoricos,
                generosDestacados);
    }

    private List<AnimeResumenDto> recomendados(Long usuarioId, int limite) {
        List<Anime> candidatos = new ArrayList<>(animes.findAll(
                PageRequest.of(0, 48, Sort.by(Sort.Order.desc("puntuacion"), Sort.Order.desc("popularidad"))))
                .getContent());
        if (usuarioId != null) {
            Set<Long> generosPreferidos = new HashSet<>();
            favoritos.findByUsuarioIdOrderByFechaDesc(usuarioId)
                    .forEach(f -> f.getAnime().getGeneros().forEach(g -> generosPreferidos.add(g.getId())));
            listas.findByUsuarioIdOrderByFechaActualizacionDesc(usuarioId)
                    .forEach(e -> e.getAnime().getGeneros().forEach(g -> generosPreferidos.add(g.getId())));
            if (!generosPreferidos.isEmpty()) {
                candidatos.sort(Comparator
                        .comparingLong((Anime a) -> a.getGeneros().stream()
                                .filter(g -> generosPreferidos.contains(g.getId())).count())
                        .reversed()
                        .thenComparing(Comparator.comparingDouble(Anime::getPuntuacion).reversed()));
            }
        }
        return resumenes(candidatos.stream().limit(limite).toList(), usuarioId);
    }

    private List<AnimeResumenDto> recomendacionesDeFicha(FichaAnimeDto ficha, Anime actual,
                                                         List<AnimeResumenDto> similares, Long usuarioId) {
        List<Anime> encontrados = new ArrayList<>();
        Set<Long> vistos = new LinkedHashSet<>();
        vistos.add(actual.getId());
        for (Long malId : ficha.recomendacionesMalIds()) {
            if (malId == null) {
                continue;
            }
            animes.findByMalId(malId).ifPresent(a -> {
                if (vistos.add(a.getId())) {
                    encontrados.add(a);
                }
            });
            if (encontrados.size() >= 6) {
                break;
            }
        }
        List<AnimeResumenDto> resultado = new ArrayList<>(resumenes(encontrados, usuarioId));
        if (resultado.size() < 6) {
            Set<Long> ids = new HashSet<>();
            resultado.forEach(r -> ids.add(r.id()));
            for (AnimeResumenDto similar : similares) {
                if (resultado.size() >= 6) {
                    break;
                }
                if (ids.add(similar.id())) {
                    resultado.add(similar);
                }
            }
        }
        return resultado;
    }

    @Transactional(readOnly = true)
    public List<AnimeResumenDto> temporadaActual(Long usuarioId) {
        LocalDate hoy = LocalDate.now();
        List<Anime> entidades = animes.findByTemporadaAndAnioOrderByPopularidadDesc(
                temporadaDe(hoy), hoy.getYear(), PageRequest.of(0, 12));
        if (entidades.isEmpty()) {
            entidades = animes.listarPorEstado(EstadoAnime.EN_EMISION, PageRequest.of(0, 12));
        }
        return resumenes(entidades, usuarioId);
    }

    @Transactional(readOnly = true)
    public FiltrosCatalogoDto filtros() {
        List<EstudioDto> estudiosDto = estudios.findAllByOrderByNombreAsc().stream()
                .map(e -> new EstudioDto(e.getId(), e.getNombre(), e.getPais(), e.getFundacion()))
                .toList();
        return new FiltrosCatalogoDto(
                animes.aniosDisponibles(),
                java.util.Arrays.stream(EstadoAnime.values()).map(Enum::name).toList(),
                java.util.Arrays.stream(TipoAnime.values()).map(Enum::name).toList(),
                java.util.Arrays.stream(Temporada.values()).map(Enum::name).toList(),
                estudiosDto,
                animes.puntuacionMaxima(),
                animes.popularidadMaxima());
    }

    @Transactional(readOnly = true)
    public EstadisticasDto estadisticas() {
        return new EstadisticasDto(
                animes.count(),
                generos.count(),
                usuarios.count(),
                resenas.count(),
                favoritos.count(),
                animes.countByEstado(EstadoAnime.EN_EMISION),
                animes.sumarEpisodios());
    }

    @Transactional(readOnly = true)
    public List<AnimeResumenDto> resumenes(List<Anime> entidades, Long usuarioId) {
        if (entidades.isEmpty()) {
            return List.of();
        }
        Set<Long> idsFavoritos = usuarioId == null ? Set.of() : favoritos.idsFavoritos(usuarioId);
        Map<Long, EntradaLista> entradas = new HashMap<>();
        if (usuarioId != null) {
            for (EntradaLista entrada : listas.findByUsuarioId(usuarioId)) {
                entradas.put(entrada.getAnime().getId(), entrada);
            }
        }
        return entidades.stream()
                .map(a -> aResumenDto(a, idsFavoritos, entradas))
                .toList();
    }

    @Transactional(readOnly = true)
    public AnimeResumenDto resumen(Anime anime, Long usuarioId) {
        return resumenes(List.of(anime), usuarioId).get(0);
    }

    @Transactional
    public AnimeDetalleDto crear(AnimeAdminRequest request) {
        Anime anime = new Anime();
        aplicar(anime, request, null);
        anime.setFechaCreacion(Instant.now());
        anime = animes.save(anime);
        return detalle(anime.getId(), null);
    }

    @Transactional
    public AnimeDetalleDto actualizar(Long id, AnimeAdminRequest request) {
        Anime anime = obtenerEntidad(id);
        aplicar(anime, request, id);
        animes.save(anime);
        return detalle(id, null);
    }

    @Transactional
    public void eliminar(Long id) {
        Anime anime = obtenerEntidad(id);
        resenas.deleteByAnimeId(id);
        favoritos.deleteByAnimeId(id);
        listas.deleteByAnimeId(id);
        animes.flush();
        animes.delete(anime);
    }

    @Transactional(readOnly = true)
    public Anime obtenerEntidad(Long id) {
        return animes.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Anime no encontrado: " + id));
    }

    private FichaAnimeDto leerFicha(Anime anime) {
        if (anime.getFichaJson() == null || anime.getFichaJson().isBlank()) {
            return FichaAnimeDto.vacia();
        }
        try {
            return objectMapper.readValue(anime.getFichaJson(), FichaAnimeDto.class);
        } catch (Exception ex) {
            return FichaAnimeDto.vacia();
        }
    }

    private void aplicar(Anime anime, AnimeAdminRequest request, Long idActual) {
        String titulo = request.titulo().trim();
        animes.findByTituloIgnoreCase(titulo).ifPresent(existente -> {
            if (idActual == null || !existente.getId().equals(idActual)) {
                throw new ReglaNegocioException("Ya existe un anime con el título: " + titulo);
            }
        });

        if (request.malId() != null) {
            animes.findByMalId(request.malId()).ifPresent(existente -> {
                if (idActual == null || !existente.getId().equals(idActual)) {
                    throw new ReglaNegocioException("Ya existe un anime con ese identificador de MyAnimeList");
                }
            });
        }

        anime.setTitulo(titulo);
        anime.setTituloOriginal(textoOpcional(request.tituloOriginal()));
        anime.setSinopsis(request.sinopsis().trim());
        anime.setImagenUrl(textoOpcional(request.imagenUrl()) == null
                ? "/img/portadas/default.svg" : request.imagenUrl().trim());
        anime.setBannerUrl(textoOpcional(request.bannerUrl()));
        anime.setAnio(request.anio());
        anime.setTemporada(request.temporada());
        anime.setEstado(request.estado());
        anime.setTipo(request.tipo());
        anime.setEpisodios(request.episodios() == null ? 1 : request.episodios());
        anime.setDuracionMin(request.duracionMin() == null ? 24 : request.duracionMin());
        anime.setPuntuacion(request.puntuacion() == null ? 0.0 : redondear(request.puntuacion()));
        anime.setPopularidad(request.popularidad() == null ? 0L : request.popularidad());
        anime.setTrailerUrl(textoOpcional(request.trailerUrl()));
        anime.setMalId(request.malId());

        Estudio estudio = null;
        if (request.estudioId() != null) {
            estudio = estudios.findById(request.estudioId())
                    .orElseThrow(() -> new ReglaNegocioException(
                            "El estudio indicado no existe: " + request.estudioId()));
        } else if (request.estudioNombre() != null && !request.estudioNombre().isBlank()) {
            String nombreEstudio = request.estudioNombre().trim();
            estudio = estudios.findByNombreIgnoreCase(nombreEstudio)
                    .orElseGet(() -> estudios.save(new Estudio(nombreEstudio, null, null)));
        }
        anime.setEstudio(estudio);

        Set<Genero> nuevosGeneros = new HashSet<>();
        if (request.generoIds() != null && !request.generoIds().isEmpty()) {
            Set<Long> idsSolicitados = new HashSet<>(request.generoIds());
            List<Genero> encontrados = generos.findAllById(idsSolicitados);
            if (encontrados.size() != idsSolicitados.size()) {
                throw new ReglaNegocioException("Uno o más géneros indicados no existen");
            }
            nuevosGeneros.addAll(encontrados);
        }
        anime.getGeneros().clear();
        anime.getGeneros().addAll(nuevosGeneros);
    }

    private AnimeResumenDto aResumenDto(Anime anime, Set<Long> idsFavoritos,
                                        Map<Long, EntradaLista> entradas) {
        EntradaLista entrada = entradas.get(anime.getId());
        List<String> nombresGeneros = anime.getGeneros().stream()
                .map(Genero::getNombre)
                .sorted()
                .toList();
        return new AnimeResumenDto(
                anime.getId(),
                anime.getTitulo(),
                anime.getTituloOriginal(),
                anime.getSinopsis(),
                anime.getImagenUrl(),
                anime.getBannerUrl(),
                anime.getAnio(),
                anime.getTemporada().name(),
                anime.getEstado().name(),
                anime.getTipo().name(),
                anime.getEpisodios(),
                anime.getDuracionMin(),
                anime.getPuntuacion(),
                anime.getPopularidad(),
                anime.getEstudio() == null ? null : anime.getEstudio().getNombre(),
                nombresGeneros,
                idsFavoritos.contains(anime.getId()),
                entrada == null ? null : entrada.getEstado().name(),
                entrada == null ? null : entrada.getProgreso());
    }

    private ResenaDto aResenaDto(Resena resena, Long usuarioId) {
        return new ResenaDto(
                resena.getId(),
                resena.getUsuario().getId(),
                resena.getUsuario().getNombre(),
                resena.getUsuario().getUsername(),
                resena.getUsuario().getAvatarUrl(),
                resena.getPuntuacion(),
                resena.getComentario(),
                resena.getFecha(),
                usuarioId != null && usuarioId.equals(resena.getUsuario().getId()));
    }

    private EpisodioDto aEpisodioDto(Episodio episodio) {
        return new EpisodioDto(
                episodio.getId(),
                episodio.getNumero(),
                episodio.getTitulo(),
                episodio.getSinopsis(),
                episodio.getDuracionMin(),
                episodio.getFechaEmision(),
                episodio.getImagenUrl());
    }

    private Sort resolverOrden(String orden) {
        String valor = orden == null ? "" : orden.trim().toLowerCase(Locale.ROOT);
        return switch (valor) {
            case "puntuacion", "puntuacion-desc", "mejor-valorados" ->
                    Sort.by(Sort.Order.desc("puntuacion"), Sort.Order.desc("id"));
            case "popularidad", "popularidad-desc", "populares" ->
                    Sort.by(Sort.Order.desc("popularidad"), Sort.Order.desc("id"));
            case "titulo", "titulo-asc", "alfabetico" ->
                    Sort.by(Sort.Order.asc("titulo"), Sort.Order.asc("id"));
            case "anio", "anio-desc", "fecha", "fecha-desc", "estreno" ->
                    Sort.by(Sort.Order.desc("anio"), Sort.Order.desc("puntuacion"));
            case "anio-asc", "fecha-asc" ->
                    Sort.by(Sort.Order.asc("anio"), Sort.Order.desc("puntuacion"));
            case "episodios", "episodios-desc" ->
                    Sort.by(Sort.Order.desc("episodios"), Sort.Order.desc("puntuacion"));
            case "recientes", "reciente" ->
                    Sort.by(Sort.Order.desc("fechaCreacion"), Sort.Order.desc("id"));
            case "", "relevancia" ->
                    Sort.by(Sort.Order.desc("popularidad"), Sort.Order.desc("puntuacion"));
            default -> throw new ReglaNegocioException("Orden no soportado: " + orden);
        };
    }

    private Temporada temporadaDe(LocalDate fecha) {
        return switch (fecha.getMonthValue()) {
            case 1, 2, 3 -> Temporada.INVIERNO;
            case 4, 5, 6 -> Temporada.PRIMAVERA;
            case 7, 8, 9 -> Temporada.VERANO;
            default -> Temporada.OTONO;
        };
    }

    private <E extends Enum<E>> E parsearEnum(Class<E> tipo, String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return Enum.valueOf(tipo, valor.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new ReglaNegocioException("Valor inválido para " + campo + ": " + valor);
        }
    }

    private String textoOpcional(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    private Double promedioRedondeado(Double valor) {
        return valor == null ? null : redondear(valor);
    }

    private double redondear(double valor) {
        return Math.round(valor * 10.0) / 10.0;
    }
}
