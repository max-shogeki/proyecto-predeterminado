package pe.edu.iesptecnojuliaca.biblio.selenium;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.WebDriver;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import pe.edu.iesptecnojuliaca.biblio.selenium.support.DriverFactory;

/**
 * Semana 8 — Base para las pruebas funcionales con Selenium WebDriver.
 * Levanta la aplicación en un puerto aleatorio y abre un navegador Chrome
 * en modo headless antes de cada prueba.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public abstract class BaseSeleniumTest {

    @LocalServerPort
    protected int puerto;

    protected WebDriver driver;

    /**
     * Permite que una subclase cambie de navegador (por ejemplo, Edge).
     */
    protected String navegador() {
        return "chrome";
    }

    protected String urlBase() {
        return "http://localhost:" + puerto;
    }

    @BeforeEach
    void abrirNavegador() {
        driver = DriverFactory.crear(navegador());
        driver.get(urlBase() + "/");
    }

    @AfterEach
    void cerrarNavegador() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }
}
