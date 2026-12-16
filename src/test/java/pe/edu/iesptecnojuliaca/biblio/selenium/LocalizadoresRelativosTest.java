package pe.edu.iesptecnojuliaca.biblio.selenium;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.locators.RelativeLocator;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Semana 11 — Localizadores relativos de Selenium 4.
 * Usa above, below, toLeftOf, toRightOf y near a partir de una celda ancla.
 */
@DisplayName("Semana 11 — Localizadores relativos")
@Tag("funcional")
class LocalizadoresRelativosTest extends BaseSeleniumTest {

    private WebDriverWait espera() {
        return new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @BeforeEach
    void abrirLaboratorio() {
        driver.get(urlBase() + "/laboratorio.html");
        espera().until(ExpectedConditions.visibilityOfElementLocated(By.id("cuadricula-relativa")));
    }

    private WebElement ancla() {
        return driver.findElement(By.id("celda-ancla"));
    }

    @Test
    @DisplayName("CP-S11-01 — above: localiza la celda superior al ancla")
    void arribaDelAncla() {
        WebElement celda = driver.findElement(
                RelativeLocator.with(By.className("celda")).above(ancla()));

        assertEquals("celda-arriba", celda.getDomAttribute("id"));
        assertEquals("Arriba", celda.getText());
    }

    @Test
    @DisplayName("CP-S11-02 — below: localiza la celda inferior al ancla")
    void debajoDelAncla() {
        WebElement celda = driver.findElement(
                RelativeLocator.with(By.className("celda")).below(ancla()));

        assertEquals("celda-abajo", celda.getDomAttribute("id"));
        assertEquals("Abajo", celda.getText());
    }

    @Test
    @DisplayName("CP-S11-03 — toLeftOf: localiza la celda a la izquierda del ancla")
    void izquierdaDelAncla() {
        WebElement celda = driver.findElement(
                RelativeLocator.with(By.className("celda")).toLeftOf(ancla()));

        assertEquals("celda-izquierda", celda.getDomAttribute("id"));
        assertEquals("Izquierda", celda.getText());
    }

    @Test
    @DisplayName("CP-S11-04 — toRightOf: localiza la celda a la derecha del ancla")
    void derechaDelAncla() {
        WebElement celda = driver.findElement(
                RelativeLocator.with(By.className("celda")).toRightOf(ancla()));

        assertEquals("celda-derecha", celda.getDomAttribute("id"));
        assertEquals("Derecha", celda.getText());
    }

    @Test
    @DisplayName("CP-S11-05 — near: recupera las cuatro celdas vecinas")
    void celdasCercanas() {
        List<WebElement> vecinas = driver.findElements(
                RelativeLocator.with(By.cssSelector(".celda:not(.ancla)")).near(ancla()));

        List<String> ids = vecinas.stream()
                .map(elemento -> elemento.getDomAttribute("id"))
                .toList();

        assertEquals(4, vecinas.size(), "deben recuperarse las cuatro vecinas");
        assertTrue(ids.containsAll(List.of(
                "celda-arriba", "celda-abajo", "celda-izquierda", "celda-derecha")));
    }

    @Test
    @DisplayName("CP-S11-06 — Localizadores relativos sobre el formulario real")
    void relativosEnElFormulario() {
        driver.get(urlBase() + "/");

        WebElement stock = driver.findElement(
                RelativeLocator.with(By.tagName("input")).below(By.id("label-stock")));
        assertEquals("stock", stock.getDomAttribute("id"));
        assertEquals("stock", stock.getDomAttribute("name"));

        WebElement buscador = driver.findElement(
                RelativeLocator.with(By.tagName("input")).toRightOf(By.id("label-buscar")));
        assertEquals("buscar-libro", buscador.getDomAttribute("id"));
        assertEquals("Título, autor o categoría", buscador.getDomAttribute("placeholder"));

        WebElement estudiante = driver.findElement(
                RelativeLocator.with(By.tagName("select")).toRightOf(By.id("label-estudiante")));
        assertEquals("estudiante", estudiante.getDomAttribute("id"));

        WebElement catalogo = driver.findElement(
                RelativeLocator.with(By.id("seccion-catalogo")).below(By.id("seccion-inicio")));
        assertEquals("seccion-catalogo", catalogo.getDomAttribute("id"));
        assertEquals("Catálogo de libros", driver.findElement(By.id("titulo-catalogo")).getText());
    }
}
