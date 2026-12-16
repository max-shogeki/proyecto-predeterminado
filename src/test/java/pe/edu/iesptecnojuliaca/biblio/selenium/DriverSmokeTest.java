package pe.edu.iesptecnojuliaca.biblio.selenium;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.HasCapabilities;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Semana 8 — Prueba de humo: verifica que la configuración de Selenium WebDriver
 * abre el navegador, carga la aplicación y encuentra los elementos principales.
 */
@DisplayName("Selenium WebDriver — configuración y prueba de humo")
@Tag("funcional")
class DriverSmokeTest extends BaseSeleniumTest {

    @Test
    @DisplayName("CP-S08-01 — el navegador abre la página principal de Biblio")
    void abreLaPaginaPrincipal() {
        assertEquals("Biblio TAPF — Biblioteca Virtual", driver.getTitle());
        assertTrue(driver.findElement(By.id("titulo-principal")).isDisplayed());
        assertTrue(driver.findElement(By.id("seccion-catalogo")).isDisplayed());
    }

    @Test
    @DisplayName("CP-S08-02 — la tabla de libros se carga desde la API")
    void cargaLaTablaDeLibros() {
        WebDriverWait espera = new WebDriverWait(driver, Duration.ofSeconds(10));
        espera.until(ExpectedConditions.numberOfElementsToBeMoreThan(
                By.cssSelector("#tabla-libros tbody tr.fila-libro"), 0));

        List<WebElement> filas = driver.findElements(By.cssSelector("#tabla-libros tbody tr.fila-libro"));
        assertEquals(3, filas.size(), "deben mostrarse 3 libros");
        assertEquals("Java desde cero", filas.get(0).findElement(By.cssSelector("td.titulo-libro")).getText());
    }

    @Test
    @DisplayName("CP-S08-03 — Selenium identifica el navegador en ejecución")
    void identificaElNavegador() {
        String navegador = ((HasCapabilities) driver).getCapabilities().getBrowserName();
        assertTrue(navegador.equalsIgnoreCase("chrome") || navegador.equalsIgnoreCase("edge"),
                "El navegador debe ser Chrome o Edge, pero fue: " + navegador);
    }
}
