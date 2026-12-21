package pe.edu.iesptecnojuliaca.animeworld.service;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pe.edu.iesptecnojuliaca.animeworld.dto.AnimeResumenDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.JikanRespuestaDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.PaginaDto;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias del cliente Jikan: parseo, caché y respaldo con el catálogo local.
 */
class JikanServiceTest {

    private HttpServer servidor;
    private String baseUrl;
    private AnimeService animeService;

    @BeforeEach
    void levantarServidorFalso() throws IOException {
        animeService = mock(AnimeService.class);
        servidor = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        servidor.start();
        baseUrl = "http://127.0.0.1:" + servidor.getAddress().getPort();
    }

    @AfterEach
    void detenerServidor() {
        if (servidor != null) {
            servidor.stop(0);
        }
    }

    private void responder(String ruta, int codigo, String cuerpo, AtomicInteger contador) {
        servidor.createContext(ruta, intercambio -> {
            contador.incrementAndGet();
            byte[] bytes = cuerpo.getBytes(StandardCharsets.UTF_8);
            intercambio.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
            intercambio.sendResponseHeaders(codigo, bytes.length);
            try (OutputStream salida = intercambio.getResponseBody()) {
                salida.write(bytes);
            }
            intercambio.close();
        });
    }

    private AnimeResumenDto resumenLocal() {
        return new AnimeResumenDto(
                7L,
                "Frieren: Beyond Journey's End",
                "Sousou no Frieren",
                "Una maga elfa emprende un viaje para comprender a los humanos.",
                "/img/portadas/frieren.svg",
                "/img/banners/frieren.svg",
                2023,
                "OTONO",
                "FINALIZADO",
                "TV",
                28,
                24,
                9.0,
                880_000L,
                "Madhouse",
                List.of("Aventura", "Fantasía"),
                false,
                null,
                null);
    }

    @Test
    void parseaLaRespuestaDeJikanYExtraeCamposPrincipales() {
        AtomicInteger peticiones = new AtomicInteger();
        responder("/anime", 200, """
                {
                  "data": [
                    {
                      "mal_id": 154587,
                      "title": "Sousou no Frieren",
                      "title_english": "Frieren: Beyond Journey's End",
                      "images": {
                        "jpg": {
                          "image_url": "https://cdn.example/frieren-small.jpg",
                          "large_image_url": "https://cdn.example/frieren-large.jpg"
                        }
                      },
                      "synopsis": "Una maga elfa viaja para entender a los humanos.",
                      "year": 2023,
                      "score": 9.31,
                      "type": "TV",
                      "episodes": 28,
                      "genres": [{"name": "Adventure"}, {"name": "Fantasy"}]
                    }
                  ],
                  "pagination": {"has_next_page": false}
                }
                """, peticiones);

        JikanService servicio = new JikanService(baseUrl, 2, 10, animeService);
        JikanRespuestaDto respuesta = servicio.buscar("frieren", 5);

        assertTrue(respuesta.disponible());
        assertEquals("jikan", respuesta.fuente());
        assertEquals(1, respuesta.resultados().size());
        var resultado = respuesta.resultados().get(0);
        assertEquals(154587L, resultado.malId());
        assertEquals("Sousou no Frieren", resultado.titulo());
        assertEquals("Frieren: Beyond Journey's End", resultado.tituloIngles());
        assertEquals("https://cdn.example/frieren-large.jpg", resultado.imagenUrl());
        assertEquals(2023, resultado.anio());
        assertEquals(9.31, resultado.puntuacion());
        assertEquals("TV", resultado.tipo());
        assertEquals(28, resultado.episodios());
        assertEquals(List.of("Adventure", "Fantasy"), resultado.generos());
        assertEquals(1, peticiones.get());
        verify(animeService, times(0)).buscar(
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.anyInt(), org.mockito.ArgumentMatchers.anyInt(),
                org.mockito.ArgumentMatchers.any());
    }

    @Test
    void reutilizaLaCacheEnConsultasRepetidasDentroDelTtl() {
        AtomicInteger peticiones = new AtomicInteger();
        responder("/anime", 200, """
                {"data":[{"mal_id":1,"title":"Cowboy Bebop","type":"TV","episodes":26,"year":1998}]}
                """, peticiones);

        JikanService servicio = new JikanService(baseUrl, 2, 10, animeService);
        JikanRespuestaDto primera = servicio.buscar("bebop", 3);
        JikanRespuestaDto segunda = servicio.buscar("  BEBOP ", 3);

        assertTrue(primera.disponible());
        assertEquals(primera.resultados(), segunda.resultados());
        assertEquals(1, peticiones.get(), "La segunda consulta debe servirse desde la caché");
    }

    @Test
    void usaElCatalogoLocalCuandoJikanRespondeConError() {
        AtomicInteger peticiones = new AtomicInteger();
        responder("/anime", 503, "{\"error\":\"servicio no disponible\"}", peticiones);

        PaginaDto<AnimeResumenDto> local = new PaginaDto<>(
                List.of(resumenLocal()), 0, 5, 1, 1, true, true);
        when(animeService.buscar("frieren", null, null, null, null, "popularidad", 0, 5, null))
                .thenReturn(local);

        JikanService servicio = new JikanService(baseUrl, 2, 10, animeService);
        JikanRespuestaDto respuesta = servicio.buscar("frieren", 5);

        assertFalse(respuesta.disponible());
        assertEquals("local", respuesta.fuente());
        assertEquals(1, respuesta.resultados().size());
        var resultado = respuesta.resultados().get(0);
        assertEquals(7L, resultado.malId());
        assertEquals("Frieren: Beyond Journey's End", resultado.titulo());
        assertEquals("/img/portadas/frieren.svg", resultado.imagenUrl());
        assertEquals(List.of("Aventura", "Fantasía"), resultado.generos());
        assertEquals(1, peticiones.get());
    }

    @Test
    void ignoraConsultasDemasiadoCortasSinLlamarAlServidor() {
        AtomicInteger peticiones = new AtomicInteger();
        responder("/anime", 200, "{\"data\":[]}", peticiones);

        JikanService servicio = new JikanService(baseUrl, 2, 10, animeService);
        JikanRespuestaDto respuesta = servicio.buscar("a", 5);

        assertTrue(respuesta.disponible());
        assertEquals("jikan", respuesta.fuente());
        assertNotNull(respuesta.resultados());
        assertTrue(respuesta.resultados().isEmpty());
        assertEquals(0, peticiones.get());
    }

    @Test
    void usaRespaldoLocalSiLaRespuestaNoEsJsonValido() {
        AtomicInteger peticiones = new AtomicInteger();
        responder("/anime", 200, "<html>no es json</html>", peticiones);
        when(animeService.buscar("frieren", null, null, null, null, "popularidad", 0, 5, null))
                .thenReturn(new PaginaDto<>(List.of(resumenLocal()), 0, 5, 1, 1, true, true));

        JikanService servicio = new JikanService(baseUrl, 2, 10, animeService);
        JikanRespuestaDto respuesta = servicio.buscar("frieren", 5);

        assertFalse(respuesta.disponible());
        assertEquals("local", respuesta.fuente());
        assertEquals(1, respuesta.resultados().size());
    }
}
