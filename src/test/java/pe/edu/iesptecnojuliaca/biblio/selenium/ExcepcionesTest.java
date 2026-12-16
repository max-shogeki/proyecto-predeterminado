package pe.edu.iesptecnojuliaca.biblio.selenium;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.InvalidSelectorException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoAlertPresentException;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.NoSuchFrameException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Semana 13 — Manejo de excepciones en Selenium WebDriver.
 * Reproduce las excepciones más frecuentes y muestra cómo recuperarse de ellas
 * sin ocultar el error ni recurrir a pausas fijas.
 */
@DisplayName("Semana 13 — Manejo de excepciones")
@Tag("funcional")
class ExcepcionesTest extends BaseSeleniumTest {

    private WebDriverWait espera(int segundos) {
        return new WebDriverWait(driver, Duration.ofSeconds(segundos));
    }

    @BeforeEach
    void abrirLaboratorio() {
        driver.get(urlBase() + "/laboratorio.html");
        espera(10).until(ExpectedConditions.visibilityOfElementLocated(By.id("bloque-esperas")));
    }

    @Test
    @DisplayName("CP-S13-01 — NoSuchElementException cuando el elemento no existe")
    void elementoInexistente() {
        NoSuchElementException excepcion = assertThrows(NoSuchElementException.class,
                () -> driver.findElement(By.id("elemento-inexistente")));

        assertTrue(excepcion.getMessage().contains("elemento-inexistente"),
                "el mensaje identifica el localizador que falló");
    }

    @Test
    @DisplayName("CP-S13-02 — TimeoutException cuando la condición no se cumple a tiempo")
    void tiempoDeEsperaAgotado() {
        assertThrows(TimeoutException.class, () ->
                espera(1).until(ExpectedConditions.visibilityOfElementLocated(
                        By.id("panel-que-nunca-aparece"))));
    }

    @Test
    @DisplayName("CP-S13-03 — ElementNotInteractableException al hacer clic en un elemento oculto")
    void clicEnElementoOculto() {
        WebElement mensaje = driver.findElement(By.id("mensaje-temporal"));
        assertFalse(mensaje.isDisplayed());

        assertThrows(ElementNotInteractableException.class, mensaje::click);
    }

    @Test
    @DisplayName("CP-S13-04 — ElementNotInteractableException al hacer clic en un botón oculto")
    void clicEnBotonOculto() {
        WebElement oculto = driver.findElement(By.id("btn-oculto"));
        assertFalse(oculto.isDisplayed());

        assertThrows(ElementNotInteractableException.class, oculto::click);
    }

    @Test
    @DisplayName("CP-S13-05 — StaleElementReferenceException tras eliminar el nodo del DOM")
    void elementoObsoleto() {
        driver.findElement(By.id("btn-diferido")).click();
        WebElement panel = espera(10)
                .until(ExpectedConditions.visibilityOfElementLocated(By.id("panel-diferido")));
        assertEquals("Panel cargado a los 2 segundos", panel.getText());

        ((JavascriptExecutor) driver).executeScript("arguments[0].remove();", panel);

        assertThrows(StaleElementReferenceException.class, panel::getText);
        assertTrue(driver.findElements(By.id("panel-diferido")).isEmpty());
    }

    @Test
    @DisplayName("CP-S13-06 — InvalidSelectorException con un XPath mal formado")
    void selectorInvalido() {
        assertThrows(InvalidSelectorException.class,
                () -> driver.findElement(By.xpath("//*[")));
    }

    @Test
    @DisplayName("CP-S13-07 — NoAlertPresentException cuando no hay alerta abierta")
    void alertaAusente() {
        assertThrows(NoAlertPresentException.class, () -> driver.switchTo().alert());
    }

    @Test
    @DisplayName("CP-S13-08 — NoSuchFrameException cuando el iframe no existe")
    void marcoInexistente() {
        assertThrows(NoSuchFrameException.class,
                () -> driver.switchTo().frame("marco-que-no-existe"));
    }

    @Test
    @DisplayName("CP-S13-09 — Recuperación: detectar la ausencia y esperar la creación del panel")
    void recuperacionTrasNoSuchElement() {
        assertThrows(NoSuchElementException.class,
                () -> driver.findElement(By.id("panel-diferido")));

        driver.findElement(By.id("btn-diferido")).click();
        WebElement panel = espera(10)
                .until(ExpectedConditions.visibilityOfElementLocated(By.id("panel-diferido")));

        assertTrue(panel.isDisplayed());
        assertEquals("Panel cargado a los 2 segundos", panel.getText());
    }

    @Test
    @DisplayName("CP-S13-10 — Reintento: mostrar el botón oculto y repetir el clic")
    void reintentoTrasElementoNoInteractuable() {
        WebElement oculto = driver.findElement(By.id("btn-oculto"));
        assertThrows(ElementNotInteractableException.class, oculto::click);

        driver.findElement(By.id("btn-mostrar-oculto")).click();
        espera(10).until(ExpectedConditions.visibilityOf(oculto));
        assertTrue(oculto.isEnabled());

        oculto.click();
        espera(5).until(ExpectedConditions.textToBe(
                By.id("resultado-oculto"), "Botón oculto ejecutado"));
    }
}
