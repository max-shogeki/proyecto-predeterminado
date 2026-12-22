package pe.edu.iesptecnojuliaca.animeworld;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.iesptecnojuliaca.animeworld.support.PruebasApi;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.hamcrest.Matchers.containsStringIgnoringCase;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Pruebas de integración de la API REST completa contra Spring Boot, H2 y seguridad reales.
 * Cada método se ejecuta dentro de una transacción que se revierte al finalizar.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AnimeWorldApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    /* ------------------------------ Catálogo público ------------------------------ */

    @Test
    void portadaPublicaDevuelveSeccionesYEstadisticasDelCatalogo() throws Exception {
        mockMvc.perform(get("/api/animes/inicio"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.destacado.titulo").isNotEmpty())
                .andExpect(jsonPath("$.populares", hasSize(6)))
                .andExpect(jsonPath("$.mejorValorados", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$.temporada", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$.recientes", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$.generos", hasSize(18)))
                .andExpect(jsonPath("$.estadisticas.totalAnimes", is(125)))
                .andExpect(jsonPath("$.estadisticas.totalGeneros", is(18)))
                .andExpect(jsonPath("$.estadisticas.totalUsuarios", is(2)))
                .andExpect(jsonPath("$.estadisticas.animesEnEmision", is(10)))
                .andExpect(jsonPath("$.estadisticas.totalResenas", is(4)))
                .andExpect(jsonPath("$.estadisticas.totalFavoritos", is(3)));
    }

    @Test
    void listadoPublicoPaginaOrdenaYExponeFiltrosDisponibles() throws Exception {
        MvcResult pagina = mockMvc.perform(get("/api/animes")
                        .param("tamano", "5")
                        .param("pagina", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contenido", hasSize(5)))
                .andExpect(jsonPath("$.totalElementos", is(125)))
                .andExpect(jsonPath("$.totalPaginas", is(25)))
                .andExpect(jsonPath("$.primera", is(true)))
                .andExpect(jsonPath("$.ultima", is(false)))
                .andReturn();
        List<Number> popularidades = JsonPath.read(
                pagina.getResponse().getContentAsString(StandardCharsets.UTF_8), "$.contenido[*].popularidad");
        for (int i = 1; i < popularidades.size(); i++) {
            assertTrue(popularidades.get(i - 1).doubleValue() >= popularidades.get(i).doubleValue(),
                    "El orden por defecto debe ser popularidad descendente");
        }

        MvcResult porPuntuacion = mockMvc.perform(get("/api/animes")
                        .param("orden", "puntuacion")
                        .param("tamano", "48"))
                .andExpect(status().isOk())
                .andReturn();
        List<Number> puntuaciones = JsonPath.read(
                porPuntuacion.getResponse().getContentAsString(StandardCharsets.UTF_8), "$.contenido[*].puntuacion");
        for (int i = 1; i < puntuaciones.size(); i++) {
            assertTrue(puntuaciones.get(i - 1).doubleValue() >= puntuaciones.get(i).doubleValue(),
                    "El orden por puntuación debe ser descendente");
        }

        mockMvc.perform(get("/api/animes/filtros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.anios", hasItem(2026)))
                .andExpect(jsonPath("$.anios", hasItem(1998)))
                .andExpect(jsonPath("$.estados", hasItem("EN_EMISION")))
                .andExpect(jsonPath("$.tipos", hasItem("PELICULA")));
    }

    @Test
    void busquedaYFiltrosCombinadosDevuelvenResultadosCoherentes() throws Exception {
        mockMvc.perform(get("/api/animes").param("q", "Frieren").param("tamano", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos", greaterThanOrEqualTo(2)))
                .andExpect(jsonPath("$.contenido[*].titulo", everyItem(containsStringIgnoringCase("Frieren"))));

        mockMvc.perform(get("/api/animes").param("estado", "EN_EMISION").param("tamano", "48"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos", is(10)))
                .andExpect(jsonPath("$.contenido[*].estado", everyItem(is("EN_EMISION"))));

        long generoDeportes = PruebasApi.idGeneroPorNombre(mockMvc, "Deportes");
        mockMvc.perform(get("/api/animes").param("genero", String.valueOf(generoDeportes)).param("tamano", "48"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos", is(9)))
                .andExpect(jsonPath("$.contenido[*].titulo", hasItem("Haikyuu!!")));

        mockMvc.perform(get("/api/animes").param("tipo", "PELICULA").param("tamano", "48"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contenido[*].tipo", everyItem(is("PELICULA"))));

        mockMvc.perform(get("/api/animes").param("anio", "2026").param("tamano", "48"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos", is(3)))
                .andExpect(jsonPath("$.contenido[*].anio", everyItem(is(2026))));

        mockMvc.perform(get("/api/animes").param("q", "no-existe-xyz"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contenido", hasSize(0)))
                .andExpect(jsonPath("$.totalElementos", is(0)));

        mockMvc.perform(get("/api/animes").param("orden", "inventado"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje", containsStringIgnoringCase("Orden no soportado")));
    }

    @Test
    void detalleDevuelveEpisodiosResenasSimilaresYEstadoAnonimo() throws Exception {
        long id = PruebasApi.idAnimePorTitulo(mockMvc, "Frieren: Beyond Journey's End");

        mockMvc.perform(get("/api/animes/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is((int) id)))
                .andExpect(jsonPath("$.titulo", is("Frieren: Beyond Journey's End")))
                .andExpect(jsonPath("$.tituloOriginal", is("Sousou no Frieren")))
                .andExpect(jsonPath("$.estudio.nombre", is("Madhouse")))
                .andExpect(jsonPath("$.temporada", is("OTONO")))
                .andExpect(jsonPath("$.generos.length()", is(4)))
                .andExpect(jsonPath("$.listaEpisodios", hasSize(28)))
                .andExpect(jsonPath("$.resenas", hasSize(1)))
                .andExpect(jsonPath("$.resenas[0].usuarioUsername", is("demo")))
                .andExpect(jsonPath("$.favorito", is(false)))
                .andExpect(jsonPath("$.estadoLista").doesNotExist())
                .andExpect(jsonPath("$.similares", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$.totalFavoritos", greaterThanOrEqualTo(0)));

        mockMvc.perform(get("/api/animes/{id}", 999_999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje", containsStringIgnoringCase("Anime no encontrado")));
    }

    /* ------------------------------ Autenticación ------------------------------ */

    @Test
    void registroCreaUsuarioConPasswordCifradoYDejaSesionIniciada() throws Exception {
        MvcResult registro = mockMvc.perform(post("/api/auth/registro")
                        .with(PruebasApi.csrfCookie())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Nueva Otaku",
                                  "username": "nueva_otaku",
                                  "email": "nueva@animeworld.pe",
                                  "password": "ClaveSegura123!"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.autenticado", is(true)))
                .andExpect(jsonPath("$.usuario.username", is("nueva_otaku")))
                .andExpect(jsonPath("$.usuario.rol", is("USER")))
                .andExpect(jsonPath("$.usuario.password").doesNotExist())
                .andReturn();

        MockHttpSession sesion = (MockHttpSession) registro.getRequest().getSession(false);
        mockMvc.perform(get("/api/auth/me").session(sesion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.autenticado", is(true)))
                .andExpect(jsonPath("$.usuario.email", is("nueva@animeworld.pe")));

        mockMvc.perform(post("/api/auth/login")
                        .with(PruebasApi.csrfCookie())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"usernameOrEmail":"nueva@animeworld.pe","password":"ClaveSegura123!"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuario.username", is("nueva_otaku")));
    }

    @Test
    void registroInvalidoYDuplicadosDevuelvenErroresClaros() throws Exception {
        mockMvc.perform(post("/api/auth/registro")
                        .with(PruebasApi.csrfCookie())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"X","username":"a b","email":"correo-malo","password":"corta"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje", is("Revisa los datos enviados")))
                .andExpect(jsonPath("$.errores.nombre").isNotEmpty())
                .andExpect(jsonPath("$.errores.username").isNotEmpty())
                .andExpect(jsonPath("$.errores.email").isNotEmpty())
                .andExpect(jsonPath("$.errores.password").isNotEmpty());

        mockMvc.perform(post("/api/auth/registro")
                        .with(PruebasApi.csrfCookie())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Otro Demo","username":"demo","email":"otro@animeworld.pe","password":"ClaveSegura123!"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje", containsStringIgnoringCase("usuario ya está registrado")));

        mockMvc.perform(post("/api/auth/registro")
                        .with(PruebasApi.csrfCookie())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Otro Demo","username":"otro_demo","email":"demo@animeworld.pe","password":"ClaveSegura123!"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje", containsStringIgnoringCase("correo electrónico ya está registrado")));
    }

    @Test
    void loginInvalidoDevuelve401YPerfilSeActualizaConSesion() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .with(PruebasApi.csrfCookie())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"usernameOrEmail":"demo","password":"incorrecta"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje", is("Credenciales inválidas")));

        MockHttpSession sesion = PruebasApi.sesionDemo(mockMvc);

        mockMvc.perform(put("/api/auth/perfil")
                        .session(sesion)
                        .with(PruebasApi.csrfCookie())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Demo Actualizado","bio":"Fan del seinen","avatarUrl":"/img/avatar-default.svg"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre", is("Demo Actualizado")))
                .andExpect(jsonPath("$.bio", is("Fan del seinen")));

        mockMvc.perform(get("/api/auth/me").session(sesion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuario.nombre", is("Demo Actualizado")));

        mockMvc.perform(put("/api/auth/perfil")
                        .session(sesion)
                        .with(PruebasApi.csrfCookie())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"A","bio":"x"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.nombre").isNotEmpty());

        mockMvc.perform(post("/api/auth/logout").session(sesion).with(PruebasApi.csrfCookie()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje", containsStringIgnoringCase("Sesión cerrada")));

        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.autenticado", is(false)));
    }

    /* ------------------------------ Favoritos ------------------------------ */

    @Test
    void favoritosAlternaYListaLosAnimesDelUsuario() throws Exception {
        MockHttpSession sesion = PruebasApi.sesionDemo(mockMvc);
        long animeId = PruebasApi.idAnimePorTitulo(mockMvc, "Chainsaw Man: Arco del Reze");

        mockMvc.perform(post("/api/favoritos/{id}", animeId).session(sesion).with(PruebasApi.csrfCookie()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.favorito", is(true)))
                .andExpect(jsonPath("$.totalFavoritos", is(1)));

        mockMvc.perform(get("/api/favoritos").session(sesion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[*].titulo", hasItem("Chainsaw Man: Arco del Reze")));

        mockMvc.perform(get("/api/animes/{id}", animeId).session(sesion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.favorito", is(true)));

        mockMvc.perform(post("/api/favoritos/{id}", animeId).session(sesion).with(PruebasApi.csrfCookie()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.favorito", is(false)))
                .andExpect(jsonPath("$.totalFavoritos", is(0)));

        mockMvc.perform(get("/api/favoritos").session(sesion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[*].titulo", not(hasItem("Chainsaw Man: Arco del Reze"))));

        mockMvc.perform(post("/api/favoritos/{id}", 999_999).session(sesion).with(PruebasApi.csrfCookie()))
                .andExpect(status().isNotFound());
    }

    /* ------------------------------ Mi lista ------------------------------ */

    @Test
    void listaPersonalGuardaActualizaCompletaYQuitaSeguimiento() throws Exception {
        MockHttpSession sesion = PruebasApi.sesionDemo(mockMvc);
        long animeId = PruebasApi.idAnimePorTitulo(mockMvc, "Haikyuu!!");

        mockMvc.perform(put("/api/lista/{id}", animeId)
                        .session(sesion)
                        .with(PruebasApi.csrfCookie())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"estado":"VIENDO","progreso":5,"puntuacionPersonal":8}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado", is("VIENDO")))
                .andExpect(jsonPath("$.progreso", is(5)))
                .andExpect(jsonPath("$.puntuacionPersonal", is(8)))
                .andExpect(jsonPath("$.anime.titulo", is("Haikyuu!!")));

        mockMvc.perform(get("/api/lista").session(sesion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(7)))
                .andExpect(jsonPath("$[*].anime.titulo", hasItem("Haikyuu!!")));

        mockMvc.perform(get("/api/lista/{id}", animeId).session(sesion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado", is("VIENDO")));

        mockMvc.perform(put("/api/lista/{id}", animeId)
                        .session(sesion)
                        .with(PruebasApi.csrfCookie())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"estado":"COMPLETADO"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado", is("COMPLETADO")))
                .andExpect(jsonPath("$.progreso", is(25)))
                .andExpect(jsonPath("$.puntuacionPersonal", is(8)));

        mockMvc.perform(put("/api/lista/{id}", animeId)
                        .session(sesion)
                        .with(PruebasApi.csrfCookie())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"estado":"VIENDO","progreso":999,"puntuacionPersonal":11}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.puntuacionPersonal").isNotEmpty());

        mockMvc.perform(put("/api/lista/{id}", animeId)
                        .session(sesion)
                        .with(PruebasApi.csrfCookie())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"estado":"EN_PAUSA","progreso":999}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado", is("EN_PAUSA")))
                .andExpect(jsonPath("$.progreso", is(25)));

        mockMvc.perform(delete("/api/lista/{id}", animeId).session(sesion).with(PruebasApi.csrfCookie()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje", containsStringIgnoringCase("eliminado de tu lista")));

        mockMvc.perform(get("/api/lista/{id}", animeId).session(sesion))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/lista").session(sesion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(6)));
    }

    /* ------------------------------ Reseñas ------------------------------ */

    @Test
    void resenasSeCreanActualizanPorUsuarioYSeEliminanSoloLasPropias() throws Exception {
        MockHttpSession sesionDemo = PruebasApi.sesionDemo(mockMvc);
        long animeId = PruebasApi.idAnimePorTitulo(mockMvc, "Death Note");

        mockMvc.perform(post("/api/resenas/anime/{id}", animeId)
                        .session(sesionDemo)
                        .with(PruebasApi.csrfCookie())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"puntuacion":9,"comentario":"Un duelo intelectual fascinante de principio a fin."}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuarioUsername", is("demo")))
                .andExpect(jsonPath("$.puntuacion", is(9)))
                .andExpect(jsonPath("$.propia", is(true)));

        mockMvc.perform(get("/api/animes/{id}", animeId).session(sesionDemo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalResenas", is(2)))
                .andExpect(jsonPath("$.promedioResenas", is(9.0)));

        MvcResult actualizada = mockMvc.perform(post("/api/resenas/anime/{id}", animeId)
                        .session(sesionDemo)
                        .with(PruebasApi.csrfCookie())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"puntuacion":10,"comentario":"Actualizo mi nota: el final me parece impecable."}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.puntuacion", is(10)))
                .andReturn();
        int totalDemo = JsonPath.read(
                actualizada.getResponse().getContentAsString(StandardCharsets.UTF_8), "$.id") == null ? 0 : 1;
        assertEquals(1, totalDemo);

        mockMvc.perform(get("/api/resenas/anime/{id}", animeId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.usuarioUsername == 'demo')]", hasSize(1)));

        mockMvc.perform(post("/api/resenas/anime/{id}", animeId)
                        .session(sesionDemo)
                        .with(PruebasApi.csrfCookie())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"puntuacion":0,"comentario":"abc"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.puntuacion").isNotEmpty())
                .andExpect(jsonPath("$.errores.comentario").isNotEmpty());

        MockHttpSession sesionAdmin = PruebasApi.sesionAdmin(mockMvc);
        long fmaId = PruebasApi.idAnimePorTitulo(mockMvc, "Fullmetal Alchemist: Brotherhood");
        mockMvc.perform(delete("/api/resenas/anime/{id}", fmaId).session(sesionAdmin).with(PruebasApi.csrfCookie()))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/resenas/anime/{id}", animeId).session(sesionDemo).with(PruebasApi.csrfCookie()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje", containsStringIgnoringCase("Reseña eliminada")));

        mockMvc.perform(delete("/api/resenas/anime/{id}", animeId).session(sesionDemo).with(PruebasApi.csrfCookie()))
                .andExpect(status().isNotFound());
    }

    /* ------------------------------ Ficha ampliada y filtros ------------------------------ */

    @Test
    void portadaAmpliadaExponeHeroSeccionesYGenerosDestacados() throws Exception {
        mockMvc.perform(get("/api/animes/inicio"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hero", hasSize(greaterThanOrEqualTo(3))))
                .andExpect(jsonPath("$.tendencias", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$.proximosEstrenos", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$.recomendados", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$.popularesHistoricos", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$.generos[*].nombre", hasItem("Histórico")))
                .andExpect(jsonPath("$.generos[*].nombre", hasItem("Musical")))
                .andExpect(jsonPath("$.generos[*].nombre", hasItem("Mecha")))
                .andExpect(jsonPath("$.generosDestacados", hasSize(18)))
                .andExpect(jsonPath("$.generosDestacados[*].animes", everyItem(not(hasSize(0)))));
    }

    @Test
    void detalleExponeFichaCompletaConGaleriaLocalSinDuplicados() throws Exception {
        long id = PruebasApi.idAnimePorTitulo(mockMvc, "Frieren: Beyond Journey's End");

        MvcResult detalle = mockMvc.perform(get("/api/animes/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tituloJapones").isNotEmpty())
                .andExpect(jsonPath("$.fechaEstreno").isNotEmpty())
                .andExpect(jsonPath("$.personajes", hasSize(greaterThanOrEqualTo(4))))
                .andExpect(jsonPath("$.personajes[0].papel", is("Principal")))
                .andExpect(jsonPath("$.personajes[0].nombre").isNotEmpty())
                .andExpect(jsonPath("$.galeria", hasSize(greaterThanOrEqualTo(2))))
                .andExpect(jsonPath("$.temporadas", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$.etiquetas", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$.curiosidades", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$.recomendaciones", hasSize(greaterThanOrEqualTo(1))))
                .andReturn();

        String cuerpo = detalle.getResponse().getContentAsString(StandardCharsets.UTF_8);
        List<String> galeria = JsonPath.read(cuerpo, "$.galeria[*].url");
        assertTrue(galeria.stream().allMatch(u -> u.startsWith("/img/")),
                "Todas las imágenes de la galería deben ser locales: " + galeria);
        assertEquals(galeria.size(), galeria.stream().distinct().count(),
                "La galería no debe repetir imágenes");
        List<String> imagenesPersonajes = JsonPath.read(cuerpo, "$.personajes[*].imagenUrl");
        assertTrue(imagenesPersonajes.stream().filter(u -> u != null)
                        .allMatch(u -> u.startsWith("/img/personajes/")),
                "Las imágenes de personajes deben ser locales: " + imagenesPersonajes);
    }

    @Test
    void filtrosAvanzadosSeCombinanConGenerosNuevos() throws Exception {
        mockMvc.perform(get("/api/animes/filtros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.temporadas", hasItem("OTONO")))
                .andExpect(jsonPath("$.estudios[*].nombre", hasItem("Madhouse")))
                .andExpect(jsonPath("$.puntuacionMaxima", greaterThanOrEqualTo(9.0)))
                .andExpect(jsonPath("$.popularidadMaxima", greaterThanOrEqualTo(900000)));

        mockMvc.perform(get("/api/animes").param("temporada", "OTONO").param("tamano", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos", is(45)))
                .andExpect(jsonPath("$.contenido[*].temporada", everyItem(is("OTONO"))));

        MvcResult filtros = mockMvc.perform(get("/api/animes/filtros"))
                .andExpect(status().isOk())
                .andReturn();
        List<?> estudiosMadhouse = JsonPath.read(
                filtros.getResponse().getContentAsString(StandardCharsets.UTF_8),
                "$.estudios[?(@.nombre == 'Madhouse')].id");
        assertEquals(1, estudiosMadhouse.size());
        long estudioId = ((Number) estudiosMadhouse.get(0)).longValue();
        mockMvc.perform(get("/api/animes")
                        .param("estudio", String.valueOf(estudioId))
                        .param("tamano", "48"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos", is(13)))
                .andExpect(jsonPath("$.contenido[*].estudio.nombre", everyItem(is("Madhouse"))));

        mockMvc.perform(get("/api/animes").param("puntuacionMin", "9").param("tamano", "48"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos", is(4)));

        mockMvc.perform(get("/api/animes").param("popularidadMin", "900000").param("tamano", "48"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos", is(6)));

        long generoMecha = PruebasApi.idGeneroPorNombre(mockMvc, "Mecha");
        mockMvc.perform(get("/api/animes").param("genero", String.valueOf(generoMecha)).param("tamano", "48"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos", is(2)))
                .andExpect(jsonPath("$.contenido[*].titulo", hasItem("Neon Genesis Evangelion")));

        long generoMusical = PruebasApi.idGeneroPorNombre(mockMvc, "Musical");
        mockMvc.perform(get("/api/animes").param("genero", String.valueOf(generoMusical)).param("tamano", "48"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos", is(4)));

        long generoHistorico = PruebasApi.idGeneroPorNombre(mockMvc, "Histórico");
        mockMvc.perform(get("/api/animes").param("genero", String.valueOf(generoHistorico)).param("tamano", "48"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos", is(11)));

        mockMvc.perform(get("/api/animes").param("temporada", "INVENTADA"))
                .andExpect(status().isConflict());
    }

    @Test
    void resenasRecientesSonPublicasParaLaComunidad() throws Exception {
        mockMvc.perform(get("/api/resenas/recientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[0].animeTitulo").isNotEmpty())
                .andExpect(jsonPath("$[0].usuarioUsername").isNotEmpty());
    }

    /* ------------------------------ Administración ------------------------------ */

    @Test
    void administradorGestionaGenerosYAnimesConReglasDeIntegridad() throws Exception {
        MockHttpSession admin = PruebasApi.sesionAdmin(mockMvc);

        MvcResult genero = mockMvc.perform(post("/api/admin/generos")
                        .session(admin)
                        .with(PruebasApi.csrfCookie())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Gore","descripcion":"Contenido violento y explícito","color":"#0ea5e9","icono":"🩸"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre", is("Gore")))
                .andExpect(jsonPath("$.totalAnimes", is(0)))
                .andReturn();
        long generoId = ((Number) JsonPath.read(
                genero.getResponse().getContentAsString(StandardCharsets.UTF_8), "$.id")).longValue();

        mockMvc.perform(post("/api/admin/generos")
                        .session(admin)
                        .with(PruebasApi.csrfCookie())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"gore"}
                                """))
                .andExpect(status().isConflict());

        mockMvc.perform(put("/api/admin/generos/{id}", generoId)
                        .session(admin)
                        .with(PruebasApi.csrfCookie())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Gore","descripcion":"Descripción actualizada","color":"#22d3ee","icono":"🩸"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.descripcion", is("Descripción actualizada")));

        mockMvc.perform(post("/api/admin/generos")
                        .session(admin)
                        .with(PruebasApi.csrfCookie())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Color malo","color":"azul"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.color").isNotEmpty());

        String cuerpoAnime = """
                {
                  "titulo": "Gundam Seed Prueba",
                  "tituloOriginal": "Kidou Senshi Gundam Seed",
                  "sinopsis": "Una guerra entre humanos modificados y naturales cambia el destino de la humanidad.",
                  "imagenUrl": "/img/portadas/default.svg",
                  "bannerUrl": "/img/banners/default.svg",
                  "anio": 2024,
                  "temporada": "INVIERNO",
                  "estado": "FINALIZADO",
                  "tipo": "TV",
                  "episodios": 50,
                  "duracionMin": 25,
                  "puntuacion": 8.2,
                  "popularidad": 123456,
                  "estudioNombre": "Sunrise",
                  "generoIds": [%d],
                  "malId": 93
                }
                """.formatted(generoId);

        MvcResult creado = mockMvc.perform(post("/api/admin/animes")
                        .session(admin)
                        .with(PruebasApi.csrfCookie())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoAnime))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titulo", is("Gundam Seed Prueba")))
                .andExpect(jsonPath("$.estudio.nombre", is("Sunrise")))
                .andExpect(jsonPath("$.listaEpisodios.length()", is(greaterThanOrEqualTo(0))))
                .andReturn();
        long animeId = ((Number) JsonPath.read(
                creado.getResponse().getContentAsString(StandardCharsets.UTF_8), "$.id")).longValue();

        mockMvc.perform(get("/api/animes").param("q", "Gundam Seed Prueba"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos", is(1)));

        mockMvc.perform(put("/api/admin/animes/{id}", animeId)
                        .session(admin)
                        .with(PruebasApi.csrfCookie())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoAnime.replace("Gundam Seed Prueba", "Gundam Seed Renombrado")
                                .replace("\"puntuacion\": 8.2", "\"puntuacion\": 8.7")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo", is("Gundam Seed Renombrado")))
                .andExpect(jsonPath("$.puntuacion", is(8.7)));

        mockMvc.perform(delete("/api/admin/generos/{id}", generoId).session(admin).with(PruebasApi.csrfCookie()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje", containsStringIgnoringCase("asociado")));

        mockMvc.perform(post("/api/admin/animes")
                        .session(admin)
                        .with(PruebasApi.csrfCookie())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titulo":"","sinopsis":"","anio":1900,"temporada":"OTONO","estado":"EN_EMISION","tipo":"TV","episodios":0}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.titulo").isNotEmpty())
                .andExpect(jsonPath("$.errores.sinopsis").isNotEmpty())
                .andExpect(jsonPath("$.errores.anio").isNotEmpty())
                .andExpect(jsonPath("$.errores.episodios").isNotEmpty());

        mockMvc.perform(delete("/api/admin/animes/{id}", animeId).session(admin).with(PruebasApi.csrfCookie()))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/animes/{id}", animeId))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/admin/generos/{id}", generoId).session(admin).with(PruebasApi.csrfCookie()))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/generos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].nombre", not(hasItem("Gore"))));
    }

    @Test
    void administradorGestionaUsuariosYModeraResenas() throws Exception {
        MockHttpSession admin = PruebasApi.sesionAdmin(mockMvc);

        MvcResult usuarios = mockMvc.perform(get("/api/admin/usuarios").session(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].username", hasItem("demo")))
                .andExpect(jsonPath("$[*].username", hasItem("admin")))
                .andReturn();
        List<Integer> idsDemo = JsonPath.read(usuarios.getResponse().getContentAsString(StandardCharsets.UTF_8),
                "$[?(@.username == 'demo')].id");
        List<Integer> idsAdmin = JsonPath.read(usuarios.getResponse().getContentAsString(StandardCharsets.UTF_8),
                "$[?(@.username == 'admin')].id");
        long demoId = idsDemo.get(0).longValue();
        long adminId = idsAdmin.get(0).longValue();

        mockMvc.perform(put("/api/admin/usuarios/{id}", demoId)
                        .session(admin)
                        .with(PruebasApi.csrfCookie())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"rol":"ADMIN","activo":true}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol", is("ADMIN")));

        mockMvc.perform(put("/api/admin/usuarios/{id}", demoId)
                        .session(admin)
                        .with(PruebasApi.csrfCookie())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"rol":"USER","activo":false}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activo", is(false)));

        mockMvc.perform(put("/api/admin/usuarios/{id}", adminId)
                        .session(admin)
                        .with(PruebasApi.csrfCookie())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"rol":"USER","activo":true}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje", containsStringIgnoringCase("propio rol")));

        mockMvc.perform(put("/api/admin/usuarios/{id}", demoId)
                        .session(admin)
                        .with(PruebasApi.csrfCookie())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"activo":"no-es-booleano"}
                                """))
                .andExpect(status().isBadRequest());

        MvcResult resenas = mockMvc.perform(get("/api/admin/resenas").session(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andReturn();
        long resenaId = ((Number) JsonPath.read(
                resenas.getResponse().getContentAsString(StandardCharsets.UTF_8), "$[0].id")).longValue();

        mockMvc.perform(delete("/api/admin/resenas/{id}", resenaId).session(admin).with(PruebasApi.csrfCookie()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje", containsStringIgnoringCase("eliminada")));

        mockMvc.perform(get("/api/admin/resenas").session(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)));

        mockMvc.perform(get("/api/admin/estadisticas").session(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalResenas", is(3)));

        // Un usuario desactivado no puede iniciar sesión.
        mockMvc.perform(post("/api/auth/login")
                        .with(PruebasApi.csrfCookie())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"usernameOrEmail":"demo","password":"Demo123!"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje", containsStringIgnoringCase("desactivada")));

        // Al reactivarlo y ascenderlo, el usuario recupera el acceso y puede entrar al panel.
        mockMvc.perform(put("/api/admin/usuarios/{id}", demoId)
                        .session(admin)
                        .with(PruebasApi.csrfCookie())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"rol":"ADMIN","activo":true}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol", is("ADMIN")))
                .andExpect(jsonPath("$.activo", is(true)));

        MockHttpSession demoAdmin = PruebasApi.iniciarSesion(mockMvc, "demo", PruebasApi.PASSWORD_DEMO);
        mockMvc.perform(get("/api/admin/usuarios").session(demoAdmin))
                .andExpect(status().isOk());
    }

    /* ------------------------------ Jikan ------------------------------ */

    @Test
    void jikanConRespaldoLocalRespondeSinPerderElCatalogo() throws Exception {
        mockMvc.perform(get("/api/jikan/buscar").param("q", "frieren").param("limite", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.disponible", is(false)))
                .andExpect(jsonPath("$.fuente", is("local")))
                .andExpect(jsonPath("$.resultados", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$.resultados[0].titulo", containsStringIgnoringCase("Frieren")));

        mockMvc.perform(get("/api/jikan/buscar").param("q", "a"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.disponible", is(true)))
                .andExpect(jsonPath("$.fuente", is("jikan")))
                .andExpect(jsonPath("$.resultados", hasSize(0)));
    }
}
