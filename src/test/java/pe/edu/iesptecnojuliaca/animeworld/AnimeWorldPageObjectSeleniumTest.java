package pe.edu.iesptecnojuliaca.animeworld;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.UnreachableBrowserException;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import pe.edu.iesptecnojuliaca.animeworld.pages.HomePage;
import pe.edu.iesptecnojuliaca.animeworld.pages.LoginPage;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Ejemplo de prueba funcional implementada con Page Object Model.
 * Se conserva la clase Selenium original; esta clase añade una estructura POM reutilizable.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AnimeWorldPageObjectSeleniumTest {

    @LocalServerPort
    private int port;

    private WebDriver driver;

    private String baseUrl() {
        return "http://localhost:" + port;
    }

    @BeforeEach
    void startBrowser() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new", "--disable-gpu", "--no-sandbox",
                "--disable-dev-shm-usage", "--window-size=1440,1000", "--log-level=3");
        try {
            driver = new ChromeDriver(options);
        } catch (RuntimeException exception) {
            throw new IllegalStateException(
                    "No se pudo iniciar Chrome para Selenium. Comprueba que Google Chrome esté instalado.", exception);
        }
    }

    @AfterEach
    void closeBrowser() {
        if (driver != null) {
            try {
                driver.quit();
            } catch (UnreachableBrowserException ignored) {
                // Chrome ya se cerró; no debe ocultar el resultado de la prueba.
            } finally {
                driver = null;
            }
        }
    }

    @Test
    void demoPuedeIniciarSesionUsandoPageObjects() {
        LoginPage login = new LoginPage(driver).open(baseUrl());
        login.fillDemoCredentials();
        assertTrue(login.getUsername().equals("demo"),
                "El botón de demostración debe rellenar el usuario demo.");
        login.submit();

        HomePage home = new HomePage(driver).waitUntilLoaded();
        assertTrue(home.getHeroTitle().isBlank() == false,
                "La portada debe mostrar el título principal.");
        assertTrue(home.getUserZoneText().contains("Demo Otaku"),
                "La portada debe mostrar la sesión de demo.");
        assertFalse(home.isAdminLinkVisible(),
                "La cuenta demo no debe ver el enlace de administración.");
    }
}
