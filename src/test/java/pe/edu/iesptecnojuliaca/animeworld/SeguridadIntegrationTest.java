package pe.edu.iesptecnojuliaca.animeworld;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.iesptecnojuliaca.animeworld.support.PruebasApi;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.containsStringIgnoringCase;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Pruebas de seguridad: CSRF, sesiones, roles, rutas públicas/privadas y respuestas JSON.
 */
@SpringBootTest
@AutoConfigureMockMvc
class SeguridadIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void recursosPublicosYPaginasEstaticasSonAccesiblesSinSesion() throws Exception {
        mockMvc.perform(get("/api/generos"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));

        mockMvc.perform(get("/api/animes/inicio"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.destacado.id").isNumber());

        mockMvc.perform(get("/api/jikan/buscar").param("q", "frieren"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fuente", containsString("local")));

        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.autenticado", org.hamcrest.Matchers.is(false)));

        for (String pagina : new String[]{"/index.html", "/explorar.html", "/anime.html", "/login.html",
                "/registro.html", "/ayuda.html", "/css/styles.css", "/js/comun.js", "/img/logo.svg"}) {
            mockMvc.perform(get(pagina))
                    .andExpect(status().isOk());
        }

        mockMvc.perform(get("/mi-lista.html"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login.html"));

        mockMvc.perform(get("/favoritos.html"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login.html"));

        mockMvc.perform(get("/admin.html"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login.html"));
    }

    @Test
    void laApiPrivadaSinSesionResponde401EnJson() throws Exception {
        mockMvc.perform(get("/api/favoritos"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.mensaje", containsStringIgnoringCase("Debes iniciar sesión")));

        mockMvc.perform(get("/api/lista"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje", containsStringIgnoringCase("Debes iniciar sesión")));

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .put("/api/auth/perfil")
                        .with(PruebasApi.csrfCookie())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Sin Sesión"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje", containsStringIgnoringCase("Debes iniciar sesión")));
    }

    @Test
    void csrfEsObligatorioParaOperacionesDeEscritura() throws Exception {
        mockMvc.perform(get("/api/auth/csrf"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.headerName", org.hamcrest.Matchers.is("X-XSRF-TOKEN")))
                .andExpect(jsonPath("$.parameterName", org.hamcrest.Matchers.is("_csrf")))
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(header().string("Set-Cookie", containsString("XSRF-TOKEN=")));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"usernameOrEmail":"demo","password":"Demo123!"}
                                """))
                .andExpect(status().isForbidden());

        MockHttpSession sesion = PruebasApi.sesionDemo(mockMvc);
        mockMvc.perform(post("/api/favoritos/1").session(sesion))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/favoritos/999999").session(sesion).with(PruebasApi.csrfCookie()))
                .andExpect(status().isNotFound());
    }

    @Test
    void usuarioNormalNoPuedeAccederAlPanelDeAdministracion() throws Exception {
        MockHttpSession demo = PruebasApi.sesionDemo(mockMvc);

        mockMvc.perform(get("/api/admin/usuarios").session(demo))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.mensaje", containsStringIgnoringCase("permisos")));

        mockMvc.perform(get("/api/admin/resenas").session(demo))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/admin/generos")
                        .session(demo)
                        .with(PruebasApi.csrfCookie())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Género no permitido"}
                                """))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/admin/animes/1").session(demo).with(PruebasApi.csrfCookie()))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/admin.html").session(demo))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/index.html"));
    }

    @Test
    void administradorAccedeAlPanelYLaSesionSeMantieneEntrePeticiones() throws Exception {
        MockHttpSession admin = PruebasApi.sesionAdmin(mockMvc);

        mockMvc.perform(get("/api/admin/usuarios").session(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].username", org.hamcrest.Matchers.hasItem("admin")));

        mockMvc.perform(get("/api/admin/estadisticas").session(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalAnimes").isNumber());

        mockMvc.perform(get("/admin.html").session(admin))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Panel de")));

        mockMvc.perform(get("/mi-lista.html").session(admin))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/auth/me").session(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.autenticado", org.hamcrest.Matchers.is(true)))
                .andExpect(jsonPath("$.usuario.rol", org.hamcrest.Matchers.is("ADMIN")));
    }

    @Test
    void loginPorEmailYLogoutFuncionanConCsrf() throws Exception {
        MockHttpSession sesion = PruebasApi.iniciarSesion(mockMvc, "demo@animeworld.pe", "Demo123!");
        mockMvc.perform(get("/api/auth/me").session(sesion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuario.username", org.hamcrest.Matchers.is("demo")))
                .andExpect(jsonPath("$.usuario.email", org.hamcrest.Matchers.is("demo@animeworld.pe")));

        mockMvc.perform(post("/api/auth/logout").session(sesion).with(PruebasApi.csrfCookie()))
                .andExpect(status().isOk());

        // Una petición nueva sin la sesión invalidada ya no está autenticada.
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.autenticado", org.hamcrest.Matchers.is(false)));

        mockMvc.perform(get("/api/favoritos"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void elTokenCsrfDelEndpointCoincideConLaCookieEmitida() throws Exception {
        var resultado = mockMvc.perform(get("/api/auth/csrf"))
                .andExpect(status().isOk())
                .andReturn();

        String cuerpo = resultado.getResponse().getContentAsString();
        String token = com.jayway.jsonpath.JsonPath.read(cuerpo, "$.token");
        String cookie = resultado.getResponse().getHeader("Set-Cookie");
        org.junit.jupiter.api.Assertions.assertNotNull(cookie);
        org.junit.jupiter.api.Assertions.assertTrue(cookie.startsWith("XSRF-TOKEN=" + token + ";"),
                "La cookie XSRF-TOKEN debe contener el mismo token que devuelve la API");
    }
}
