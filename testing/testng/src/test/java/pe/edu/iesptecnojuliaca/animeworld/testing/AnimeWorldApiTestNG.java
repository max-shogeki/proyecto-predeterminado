package pe.edu.iesptecnojuliaca.animeworld.testing;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Pruebas de humo de la API ejecutadas con TestNG.
 * La aplicación AnimeWorld debe estar iniciada antes de ejecutar esta suite.
 */
public class AnimeWorldApiTestNG {

    private final HttpClient cliente = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    private String baseUrl() {
        return System.getProperty("animeworld.baseUrl", "http://localhost:8080")
                .replaceAll("/+$", "");
    }

    @DataProvider(name = "rutasPublicas")
    public Object[][] rutasPublicas() {
        return new Object[][]{
                {"/api/auth/csrf", 200},
                {"/api/auth/me", 200},
                {"/api/animes/inicio", 200},
                {"/api/animes?pagina=0&tamano=3", 200},
                {"/api/generos", 200},
                {"/api/animes?orden=orden-inexistente", 409}
        };
    }

    @Test(dataProvider = "rutasPublicas",
            description = "Verifica códigos HTTP de endpoints públicos y validación de parámetros")
    public void endpointDevuelveCodigoEsperado(String ruta, int codigoEsperado) throws Exception {
        HttpRequest solicitud = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl() + ruta))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> respuesta = cliente.send(
                solicitud, HttpResponse.BodyHandlers.ofString());

        Assert.assertEquals(respuesta.statusCode(), codigoEsperado,
                "Código inesperado para " + ruta + ". Respuesta: " + respuesta.body());
        Assert.assertFalse(respuesta.body().isBlank(),
                "La API debe devolver un cuerpo JSON para " + ruta);
    }

    @Test(description = "La búsqueda de anime devuelve resultados en formato JSON")
    public void busquedaFrierenDevuelveResultados() throws Exception {
        HttpRequest solicitud = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl() + "/api/animes?q=Frieren&tamano=10"))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> respuesta = cliente.send(
                solicitud, HttpResponse.BodyHandlers.ofString());

        Assert.assertEquals(respuesta.statusCode(), 200, respuesta.body());
        Assert.assertTrue(respuesta.body().toLowerCase().contains("frieren"),
                "La respuesta debe incluir el anime Frieren");
    }
}
