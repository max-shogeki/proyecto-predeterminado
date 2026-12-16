package pe.edu.iesptecnojuliaca.biblio.selenium;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Semana 11 — Selección de elementos con la clase Select.
 * Cubre listas simples, listas múltiples, selección por texto, valor e índice,
 * deselección y sincronización con la interfaz.
 */
@DisplayName("Semana 11 — Clase Select")
@Tag("funcional")
class SelectTest extends BaseSeleniumTest {

    private WebDriverWait espera() {
        return new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @BeforeEach
    void abrirLaboratorio() {
        driver.get(urlBase() + "/laboratorio.html");
        espera().until(ExpectedConditions.visibilityOfElementLocated(By.id("generos")));
    }

    private Select generos() {
        return new Select(driver.findElement(By.id("generos")));
    }

    @Test
    @DisplayName("CP-S11-07 — Leer opciones y tipo de una lista múltiple")
    void leerOpcionesDeListaMultiple() {
        Select generos = generos();

        assertTrue(generos.isMultiple());
        assertEquals(5, generos.getOptions().size());
        assertEquals(List.of("Novela", "Poesía", "Ensayo", "Ciencia ficción", "Historia"),
                generos.getOptions().stream().map(WebElement::getText).toList());
        assertTrue(generos.getAllSelectedOptions().isEmpty());
        assertEquals("Sin selección", driver.findElement(By.id("generos-seleccionados")).getText());
    }

    @Test
    @DisplayName("CP-S11-08 — Seleccionar por texto visible y confirmar en la interfaz")
    void seleccionarPorTextoVisible() {
        Select generos = generos();

        generos.selectByVisibleText("Novela");
        generos.selectByVisibleText("Ensayo");

        List<String> seleccionados = generos.getAllSelectedOptions().stream()
                .map(WebElement::getText)
                .toList();
        assertEquals(List.of("Novela", "Ensayo"), seleccionados);

        driver.findElement(By.id("btn-generos")).click();
        espera().until(ExpectedConditions.visibilityOfElementLocated(By.id("confirmacion-generos")));
        assertEquals("Géneros confirmados: Novela, Ensayo",
                driver.findElement(By.id("confirmacion-generos")).getText());
    }

    @Test
    @DisplayName("CP-S11-09 — Seleccionar por valor y por índice")
    void seleccionarPorValorEIndice() {
        Select generos = generos();

        generos.selectByValue("ciencia-ficcion");
        assertEquals("Ciencia ficción", generos.getFirstSelectedOption().getText());
        assertEquals("ciencia-ficcion", generos.getFirstSelectedOption().getDomProperty("value"));

        generos.deselectAll();
        generos.selectByIndex(4);
        assertEquals("Historia", generos.getFirstSelectedOption().getText());
        assertEquals(1, generos.getAllSelectedOptions().size());
    }

    @Test
    @DisplayName("CP-S11-10 — Deseleccionar opciones y limpiar la lista")
    void deseleccionarOpciones() {
        Select generos = generos();
        generos.selectByVisibleText("Novela");
        generos.selectByVisibleText("Poesía");
        generos.selectByVisibleText("Historia");
        assertEquals(3, generos.getAllSelectedOptions().size());

        generos.deselectByVisibleText("Poesía");
        assertEquals(2, generos.getAllSelectedOptions().size());
        assertEquals(List.of("Novela", "Historia"), generos.getAllSelectedOptions().stream()
                .map(WebElement::getText).toList());

        generos.deselectAll();
        assertTrue(generos.getAllSelectedOptions().isEmpty());
        assertEquals("Sin selección", driver.findElement(By.id("generos-seleccionados")).getText());
    }

    @Test
    @DisplayName("CP-S11-11 — Select simple: filtrar el catálogo por categoría")
    void filtrarCatalogoConSelect() {
        driver.get(urlBase() + "/");
        espera().until(ExpectedConditions.numberOfElementsToBeMoreThan(
                By.cssSelector("#tabla-libros tbody tr.fila-libro"), 0));

        Select filtro = new Select(driver.findElement(By.id("filtro-categoria")));
        assertFalse(filtro.isMultiple());
        assertEquals(4, filtro.getOptions().size());

        filtro.selectByVisibleText("Desarrollo Web");
        assertEquals("Desarrollo Web", filtro.getFirstSelectedOption().getText());

        espera().until(ExpectedConditions.numberOfElementsToBe(
                By.cssSelector("#tabla-libros tbody tr.fila-libro"), 1));
        assertEquals("Spring Boot básico",
                driver.findElement(By.cssSelector("#tabla-libros tbody tr.fila-libro td.titulo-libro")).getText());
    }

    @Test
    @DisplayName("CP-S11-12 — Select simple: elegir estudiante por valor")
    void elegirEstudiantePorValor() {
        driver.get(urlBase() + "/");

        Select estudiante = new Select(driver.findElement(By.id("estudiante")));
        assertEquals(4, estudiante.getOptions().size());
        assertEquals("", estudiante.getFirstSelectedOption().getDomProperty("value"));

        estudiante.selectByValue("2");
        assertEquals("Maria Lopez (inactivo)", estudiante.getFirstSelectedOption().getText());
        assertEquals("2", estudiante.getFirstSelectedOption().getDomProperty("value"));

        estudiante.selectByVisibleText("Carlos Ruiz (activo)");
        assertEquals("3", estudiante.getFirstSelectedOption().getDomProperty("value"));
    }
}
