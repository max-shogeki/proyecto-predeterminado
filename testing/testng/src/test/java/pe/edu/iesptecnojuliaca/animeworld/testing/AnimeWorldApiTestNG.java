package pe.edu.iesptecnojuliaca.animeworld.testing;

import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Suite de humo API con ciclo de vida TestNG y pruebas basadas en datos.
 * AnimeWorld debe estar iniciado antes de ejecutar esta suite.
 */
public class AnimeWorldApiTestNG {

    private HttpClient cliente;
    private long inicioCaso;

    private String baseUrl() {
        return System.getProperty("animeworld.baseUrl", "http://localhost:8080")
                .replaceAll("/+$", "");
    }

    @BeforeSuite
    public void validarConfiguracionSuite() {
        Assert.assertFalse(baseUrl().isBlank(), "Debe configurarse la URL base de AnimeWorld.");
    }

    @BeforeClass
    public void crearClienteHttp() {
        cliente = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    @BeforeMethod
    public void iniciarMedicionCaso() {
        inicioCaso = System.nanoTime();
    }

    @AfterMethod
    public void finalizarMedicionCaso() {
        long duracionMs = (System.nanoTime() - inicioCaso) / 1_000_000;
        Assert.assertTrue(duracionMs >= 0, "La duración del caso no puede ser negativa.");
    }

    @AfterClass(alwaysRun = true)
    public void liberarClienteHttp() {
        cliente = null;
    }

    @AfterSuite
    public void finalizarSuite() {
        // Punto de cierre del ciclo de vida de la suite.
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
            description = "Verifica códigos HTTP de rutas públicas y validación de parámetros")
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
                "La API debe devolver un cuerpo para " + ruta);
    }

    @Test(description = "La búsqueda de anime devuelve resultados JSON")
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
