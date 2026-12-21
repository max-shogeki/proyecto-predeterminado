package pe.edu.iesptecnojuliaca.animeworld.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import pe.edu.iesptecnojuliaca.animeworld.dto.AnimeResumenDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.JikanRespuestaDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.JikanResultadoDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.PaginaDto;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Cliente de Jikan (MyAnimeList) con timeout, caché en memoria y respaldo local.
 * Si la API externa falla o limita solicitudes, el catálogo guardado en H2 sigue
 * respondiendo sin interrumpir la aplicación.
 */
@Service
public class JikanService {

    private static final Logger log = LoggerFactory.getLogger(JikanService.class);

    private final RestClient restClient;
    private final String baseUrl;
    private final Duration cacheTtl;
    private final AnimeService animeService;
    private final Map<String, EntradaCache> cache = new ConcurrentHashMap<>();

    public JikanService(@Value("${app.jikan.base-url}") String baseUrl,
                        @Value("${app.jikan.timeout-seconds:5}") long timeoutSegundos,
                        @Value("${app.jikan.cache-minutes:15}") long cacheMinutos,
                        AnimeService animeService) {
        this.baseUrl = baseUrl.endsWith("/")
                ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.cacheTtl = Duration.ofMinutes(Math.max(1, cacheMinutos));
        this.animeService = animeService;

        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        int timeoutMs = (int) Math.max(250, Duration.ofSeconds(Math.max(1, timeoutSegundos)).toMillis());
        fabrica.setConnectTimeout(timeoutMs);
        fabrica.setReadTimeout(timeoutMs);
        this.restClient = RestClient.builder().requestFactory(fabrica).build();
    }

    public JikanRespuestaDto buscar(String q, int limite) {
        String consulta = q == null ? "" : q.trim();
        int limiteSeguro = Math.min(20, Math.max(1, limite));
        if (consulta.length() < 2) {
            return new JikanRespuestaDto(true, "jikan", List.of());
        }

        String clave = consulta.toLowerCase(Locale.ROOT) + "|" + limiteSeguro;
        EntradaCache enCache = cache.get(clave);
        if (enCache != null && enCache.expira().isAfter(Instant.now())) {
            return enCache.respuesta();
        }

        try {
            Map<?, ?> cuerpo = restClient.get()
                    .uri(baseUrl + "/anime?q={q}&limit={limite}&sfw=true", consulta, limiteSeguro)
                    .retrieve()
                    .body(Map.class);
            List<JikanResultadoDto> resultados = parsear(cuerpo, limiteSeguro);
            JikanRespuestaDto respuesta = new JikanRespuestaDto(true, "jikan", resultados);
            cache.put(clave, new EntradaCache(Instant.now().plus(cacheTtl), respuesta));
            return respuesta;
        } catch (Exception ex) {
            log.warn("Jikan no disponible ({}). Se usará el catálogo local.", ex.getMessage());
            return new JikanRespuestaDto(false, "local", buscarEnCatalogoLocal(consulta, limiteSeguro));
        }
    }

    private List<JikanResultadoDto> parsear(Map<?, ?> cuerpo, int limite) {
        if (cuerpo == null) {
            return List.of();
        }
        Object data = cuerpo.get("data");
        if (!(data instanceof List<?> lista)) {
            return List.of();
        }
        List<JikanResultadoDto> resultados = new ArrayList<>();
        for (Object elemento : lista) {
            if (!(elemento instanceof Map<?, ?> anime)) {
                continue;
            }
            String titulo = texto(anime.get("title"));
            if (titulo == null) {
                continue;
            }
            resultados.add(new JikanResultadoDto(
                    numeroLong(anime.get("mal_id")),
                    titulo,
                    texto(anime.get("title_english")),
                    extraerImagen(anime),
                    texto(anime.get("synopsis")),
                    extraerAnio(anime),
                    numeroDouble(anime.get("score")),
                    texto(anime.get("type")),
                    numeroInteger(anime.get("episodes")),
                    extraerGeneros(anime)));
            if (resultados.size() >= limite) {
                break;
            }
        }
        return resultados;
    }

    private List<JikanResultadoDto> buscarEnCatalogoLocal(String consulta, int limite) {
        PaginaDto<AnimeResumenDto> pagina = animeService.buscar(
                consulta, null, null, null, null, "popularidad", 0, limite, null);
        return pagina.contenido().stream()
                .map(a -> new JikanResultadoDto(
                        a.id(),
                        a.titulo(),
                        a.tituloOriginal(),
                        a.imagenUrl(),
                        a.sinopsis(),
                        a.anio(),
                        a.puntuacion(),
                        a.tipo(),
                        a.episodios(),
                        a.generos()))
                .toList();
    }

    private String extraerImagen(Map<?, ?> anime) {
        Object images = anime.get("images");
        if (images instanceof Map<?, ?> imagenes) {
            Object jpg = imagenes.get("jpg");
            if (jpg instanceof Map<?, ?> jpgMap) {
                String grande = texto(jpgMap.get("large_image_url"));
                return grande != null ? grande : texto(jpgMap.get("image_url"));
            }
        }
        return null;
    }

    private Integer extraerAnio(Map<?, ?> anime) {
        Integer anio = numeroInteger(anime.get("year"));
        if (anio != null) {
            return anio;
        }
        Object aired = anime.get("aired");
        if (aired instanceof Map<?, ?> airedMap) {
            Object prop = airedMap.get("prop");
            if (prop instanceof Map<?, ?> propMap) {
                Object from = propMap.get("from");
                if (from instanceof Map<?, ?> fromMap) {
                    return numeroInteger(fromMap.get("year"));
                }
            }
        }
        return null;
    }

    private List<String> extraerGeneros(Map<?, ?> anime) {
        Object generos = anime.get("genres");
        if (!(generos instanceof List<?> lista)) {
            return List.of();
        }
        List<String> nombres = new ArrayList<>();
        for (Object elemento : lista) {
            if (elemento instanceof Map<?, ?> genero) {
                String nombre = texto(genero.get("name"));
                if (nombre != null) {
                    nombres.add(nombre);
                }
            }
        }
        return nombres;
    }

    private String texto(Object valor) {
        if (valor == null) {
            return null;
        }
        String texto = valor.toString().trim();
        return texto.isEmpty() ? null : texto;
    }

    private Long numeroLong(Object valor) {
        if (valor instanceof Number numero) {
            return numero.longValue();
        }
        return null;
    }

    private Integer numeroInteger(Object valor) {
        if (valor instanceof Number numero) {
            return numero.intValue();
        }
        return null;
    }

    private Double numeroDouble(Object valor) {
        if (valor instanceof Number numero) {
            return numero.doubleValue();
        }
        return null;
    }

    private record EntradaCache(Instant expira, JikanRespuestaDto respuesta) {
    }
}
