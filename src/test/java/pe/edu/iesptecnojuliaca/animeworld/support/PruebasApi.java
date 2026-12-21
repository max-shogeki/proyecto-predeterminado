package pe.edu.iesptecnojuliaca.animeworld.support;

import com.jayway.jsonpath.JsonPath;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Utilidades compartidas por las pruebas de integración y seguridad.
 */
public final class PruebasApi {

    public static final String PASSWORD_DEMO = "Demo123!";
    public static final String PASSWORD_ADMIN = "Admin123!";
    public static final String CSRF_TOKEN = "csrf-animeworld-pruebas";

    private PruebasApi() {
    }

    /**
     * Envía un token CSRF válido mediante la cookie XSRF-TOKEN y la cabecera X-XSRF-TOKEN,
     * exactamente como lo hace la interfaz web con el repositorio de cookies configurado.
     * No se usa el post-procesador csrf() de Spring Security Test porque reemplaza el
     * repositorio del filtro compartido por HttpSessionCsrfTokenRepository.
     */
    public static RequestPostProcessor csrfCookie() {
        return request -> {
            request.setCookies(new Cookie("XSRF-TOKEN", CSRF_TOKEN));
            request.addHeader("X-XSRF-TOKEN", CSRF_TOKEN);
            return request;
        };
    }

    /**
     * Inicia sesión mediante el endpoint real y devuelve la sesión HTTP creada.
     */
    public static MockHttpSession iniciarSesion(MockMvc mockMvc, String usuario, String password) throws Exception {
        MvcResult resultado = mockMvc.perform(post("/api/auth/login")
                        .with(csrfCookie())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"usernameOrEmail":"%s","password":"%s"}
                                """.formatted(usuario, password)))
                .andExpect(status().isOk())
                .andReturn();
        HttpSession sesion = resultado.getRequest().getSession(false);
        if (sesion instanceof MockHttpSession mockSession) {
            return mockSession;
        }
        throw new IllegalStateException("El login no creó una sesión HTTP");
    }

    public static MockHttpSession sesionDemo(MockMvc mockMvc) throws Exception {
        return iniciarSesion(mockMvc, "demo", PASSWORD_DEMO);
    }

    public static MockHttpSession sesionAdmin(MockMvc mockMvc) throws Exception {
        return iniciarSesion(mockMvc, "admin", PASSWORD_ADMIN);
    }

    /**
     * Busca un anime en el catálogo público por título exacto y devuelve su id.
     */
    public static long idAnimePorTitulo(MockMvc mockMvc, String titulo) throws Exception {
        MvcResult resultado = mockMvc.perform(get("/api/animes")
                        .param("q", titulo)
                        .param("tamano", "10"))
                .andExpect(status().isOk())
                .andReturn();
        Number id = JsonPath.read(resultado.getResponse().getContentAsString(), "$.contenido[0].id");
        return id.longValue();
    }

    public static long idGeneroPorNombre(MockMvc mockMvc, String nombre) throws Exception {
        MvcResult resultado = mockMvc.perform(get("/api/generos"))
                .andExpect(status().isOk())
                .andReturn();
        List<Number> ids = JsonPath.read(resultado.getResponse().getContentAsString(),
                "$[?(@.nombre == '" + nombre + "')].id");
        if (ids.isEmpty()) {
            throw new IllegalStateException("Género no encontrado: " + nombre);
        }
        return ids.get(0).longValue();
    }
}
