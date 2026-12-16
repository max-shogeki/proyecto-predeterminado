package pe.edu.iesptecnojuliaca.biblio.selenium;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Semana 9 — Localizadores tradicionales de Selenium WebDriver.
 * Demuestra las ocho estrategias clásicas: id, name, className, tagName,
 * linkText, partialLinkText, cssSelector y xpath, además de los ejes de XPath.
 */
@DisplayName("Semana 9 — Localizadores tradicionales")
@Tag("funcional")
class LocalizadoresTest extends BaseSeleniumTest {

    private WebDriverWait espera() {
        return new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    private void esperarCatalogo() {
        espera().until(ExpectedConditions.numberOfElementsToBeMoreThan(
                By.cssSelector("#tabla-libros tbody tr.fila-libro"), 0));
    }

    @Test
    @DisplayName("CP-S09-01 — By.id localiza el título principal")
    void porId() {
        WebElement titulo = driver.findElement(By.id("titulo-principal"));
        assertTrue(titulo.isDisplayed());
        assertEquals("Biblioteca Virtual - IESTP Manuel Núñez Butrón", titulo.getText());
        assertEquals("H1", titulo.getTagName().toUpperCase());
    }

    @Test
    @DisplayName("CP-S09-02 — By.name localiza el buscador por su atributo name")
    void porName() {
        WebElement buscador = driver.findElement(By.name("buscarLibro"));
        assertTrue(buscador.isDisplayed());
        assertEquals("search", buscador.getDomAttribute("type"));
        assertEquals("buscarLibro", buscador.getDomAttribute("name"));
        assertEquals("Título, autor o categoría", buscador.getDomAttribute("placeholder"));
    }

    @Test
    @DisplayName("CP-S09-03 — By.className recupera todos los enlaces del menú")
    void porClassName() {
        List<WebElement> enlaces = driver.findElements(By.className("nav-link"));
        assertEquals(4, enlaces.size(), "el menú tiene 4 enlaces");
        assertEquals("Inicio", enlaces.get(0).getText());
        assertEquals("Catálogo", enlaces.get(1).getText());
        assertEquals("Préstamo", enlaces.get(2).getText());
        assertEquals("Ayuda", enlaces.get(3).getText());
    }

    @Test
    @DisplayName("CP-S09-04 — By.tagName cuenta encabezados de la tabla y títulos de sección")
    void porTagName() {
        esperarCatalogo();

        List<WebElement> encabezados = driver.findElements(By.tagName("th"));
        assertEquals(5, encabezados.size());
        assertEquals("TÍTULO", encabezados.get(0).getText(),
                "getText devuelve el texto renderizado; el CSS lo muestra en mayúsculas");
        assertEquals("Título", encabezados.get(0).getDomProperty("textContent"),
                "textContent conserva el texto original del DOM");
        assertEquals("AÑO", encabezados.get(3).getText());

        List<WebElement> secciones = driver.findElements(By.tagName("h2"));
        assertEquals(4, secciones.size(), "inicio, catálogo, préstamo y ayuda");
    }

    @Test
    @DisplayName("CP-S09-05 — By.linkText navega con el texto exacto del enlace")
    void porLinkText() {
        WebElement enlace = driver.findElement(By.linkText("Catálogo"));
        assertEquals("#seccion-catalogo", enlace.getDomAttribute("href"));

        enlace.click();
        espera().until(ExpectedConditions.attributeContains(
                By.id("nav-catalogo"), "class", "activo"));

        assertEquals("http://localhost:" + puerto + "/#seccion-catalogo", driver.getCurrentUrl());
        assertEquals("Catálogo de libros", driver.findElement(By.id("titulo-catalogo")).getText());
    }

    @Test
    @DisplayName("CP-S09-06 — By.partialLinkText localiza por un fragmento del texto")
    void porPartialLinkText() {
        WebElement enlace = driver.findElement(By.partialLinkText("Prést"));
        assertEquals("Préstamo", enlace.getText());
        assertEquals("#seccion-prestamo", enlace.getDomAttribute("href"));

        List<WebElement> coincidencias = driver.findElements(By.partialLinkText("o"));
        assertTrue(coincidencias.size() >= 2, "varios enlaces contienen la letra 'o'");
    }

    @Test
    @DisplayName("CP-S09-07 — By.cssSelector combina id, clase, descendencia y atributos")
    void porCssSelector() {
        esperarCatalogo();

        assertEquals(3, driver.findElements(
                By.cssSelector("#tabla-libros tbody tr.fila-libro")).size());
        assertEquals(4, driver.findElements(
                By.cssSelector("select#filtro-categoria > option")).size());
        assertEquals("stock", driver.findElement(
                By.cssSelector("#form-prestamo input[name='stock']")).getDomAttribute("name"));
        assertEquals("Evaluar préstamo", driver.findElement(
                By.cssSelector("#form-prestamo button[type='submit']")).getText());
        assertTrue(driver.findElement(
                By.cssSelector("#tabla-libros tbody tr:nth-child(1) td.titulo-libro"))
                .getText().contains("Java"));
    }

    @Test
    @DisplayName("CP-S09-08 — By.xpath localiza por texto, atributos y posición")
    void porXpath() {
        esperarCatalogo();

        WebElement autor = driver.findElement(
                By.xpath("//table[@id='tabla-libros']//th[normalize-space()='Autor']"));
        assertEquals("AUTOR", autor.getText());
        assertEquals("Autor", autor.getDomProperty("textContent"));

        WebElement tercerTitulo = driver.findElement(
                By.xpath("//table[@id='tabla-libros']/tbody/tr[3]/td[1]"));
        assertEquals("Testing de Software", tercerTitulo.getText());

        WebElement boton = driver.findElement(
                By.xpath("//section[@id='seccion-prestamo']//button[normalize-space()='Evaluar préstamo']"));
        assertEquals("btn-evaluar", boton.getDomAttribute("id"));
    }

    @Test
    @DisplayName("CP-S09-09 — Ejes XPath: following-sibling y parent")
    void porEjesXpath() {
        WebElement selectEstudiante = driver.findElement(
                By.xpath("//label[@for='estudiante']/following-sibling::select"));
        assertEquals("estudiante", selectEstudiante.getDomAttribute("id"));

        WebElement labelStock = driver.findElement(
                By.xpath("//input[@id='stock']/parent::div/label"));
        assertEquals("Stock disponible", labelStock.getText());

        WebElement seccionPrestamo = driver.findElement(
                By.xpath("//input[@id='stock']/ancestor::section[1]"));
        assertEquals("seccion-prestamo", seccionPrestamo.getDomAttribute("id"));
    }

    @Test
    @DisplayName("CP-S09-10 — Distintas estrategias llegan al mismo elemento")
    void estrategiasEquivalentes() {
        WebElement porId = driver.findElement(By.id("btn-evaluar"));
        WebElement porCss = driver.findElement(By.cssSelector("#btn-evaluar"));
        WebElement porXpath = driver.findElement(By.xpath("//button[@id='btn-evaluar']"));
        WebElement porName = driver.findElement(By.name("evaluar"));
        WebElement porTexto = driver.findElement(By.linkText("Inicio"));

        assertEquals(porId.getText(), porCss.getText());
        assertEquals(porId.getText(), porXpath.getText());
        assertEquals(porId.getText(), porName.getText());
        assertEquals("Evaluar préstamo", porId.getText());
        assertEquals("Inicio", porTexto.getText());
    }
}
