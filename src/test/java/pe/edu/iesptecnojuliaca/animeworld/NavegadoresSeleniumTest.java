package pe.edu.iesptecnojuliaca.animeworld;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Prueba funcional de la portada en Chrome y Edge (cross browser) con Selenium WebDriver.
 * Si un navegador no está instalado, el caso se omite mediante una suposición de JUnit.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class NavegadoresSeleniumTest {

    @LocalServerPort
    private int puerto;

    private String url(String ruta) {
        return "http://localhost:" + puerto + ruta;
    }

    private WebDriver crearDriver(String navegador) {
        String[] argumentos = {
                "--headless=new", "--disable-gpu", "--no-sandbox",
                "--disable-dev-shm-usage", "--window-size=1440,1000", "--log-level=3"
        };
        if ("edge".equals(navegador)) {
            EdgeOptions opciones = new EdgeOptions();
            opciones.addArguments(argumentos);
            return new EdgeDriver(opciones);
        }
        ChromeOptions opciones = new ChromeOptions();
        opciones.addArguments(argumentos);
        return new ChromeDriver(opciones);
    }

    @ParameterizedTest(name = "La portada editorial carga en {0}")
    @ValueSource(strings = {"chrome", "edge"})
    void portadaCargaEnNavegador(String navegador) {
        WebDriver driver;
        try {
            driver = crearDriver(navegador);
        } catch (RuntimeException excepcion) {
            Assumptions.assumeTrue(false,
                    "No se pudo iniciar " + navegador + ": " + excepcion.getMessage());
            return;
        }
        try {
            driver.get(url("/index.html"));
            WebDriverWait espera = new WebDriverWait(driver, Duration.ofSeconds(20));
            espera.until(ExpectedConditions.visibilityOfElementLocated(
                    By.cssSelector("#hero-contenido .hero-titulo")));
            assertFalse(driver.findElement(By.cssSelector("#hero-contenido .hero-titulo")).getText().isBlank(),
                    "La portada debe mostrar el título del anime destacado en " + navegador);
            espera.until(d -> d.findElements(By.cssSelector("#grid-generos .chip-genero")).size() == 18);
            espera.until(ExpectedConditions.textToBePresentInElementLocated(By.id("zona-usuario"), "Iniciar sesión"));
            assertFalse(driver.findElement(By.id("nav-admin")).isDisplayed(),
                    "El enlace Admin debe permanecer oculto para invitados en " + navegador);
            assertTrue(driver.findElement(By.id("zona-usuario")).getText().contains("Iniciar sesión"));
        } finally {
            if (driver != null) {
                driver.quit();
            }
        }
    }
}
