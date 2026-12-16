package pe.edu.iesptecnojuliaca.biblio.selenium;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.openqa.selenium.By;
import org.openqa.selenium.HasCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import pe.edu.iesptecnojuliaca.biblio.selenium.support.DriverFactory;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Semana 8 — Ejecución cross-browser: la misma prueba se ejecuta en Chrome y Edge.
 * Si un navegador no está instalado, la prueba se omite (assumption) en lugar de fallar.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DisplayName("Selenium WebDriver — cross browser")
@Tag("funcional")
class CrossBrowserTest {

    @LocalServerPort
    private int puerto;

    @ParameterizedTest(name = "[{index}] navegador = {0}")
    @ValueSource(strings = {"chrome", "edge"})
    @DisplayName("CP-S08-04 — la página principal funciona en Chrome y Edge")
    void laPaginaFuncionaEnCadaNavegador(String navegador) {
        Assumptions.assumeTrue(DriverFactory.estaDisponible(navegador),
                "El navegador " + navegador + " no está instalado; se omite la prueba");

        WebDriver driver = DriverFactory.crear(navegador);
        try {
            driver.get("http://localhost:" + puerto + "/");
            assertEquals("Biblio TAPF — Biblioteca Virtual", driver.getTitle());
            String nombreReportado = ((HasCapabilities) driver).getCapabilities().getBrowserName().toLowerCase();
            String esperado = navegador.equals("edge") ? "microsoftedge" : navegador;
            assertEquals(esperado, nombreReportado);

            WebDriverWait espera = new WebDriverWait(driver, Duration.ofSeconds(10));
            espera.until(ExpectedConditions.visibilityOfElementLocated(
                    By.cssSelector("#tabla-libros tbody tr.fila-libro")));

            int filas = driver.findElements(By.cssSelector("#tabla-libros tbody tr.fila-libro")).size();
            assertEquals(3, filas);
            assertTrue(driver.findElement(By.id("btn-evaluar")).isDisplayed());
        } finally {
            driver.quit();
        }
    }
}
