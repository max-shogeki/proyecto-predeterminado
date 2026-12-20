package pe.edu.iesptecnojuliaca.biblio.selenium;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Capa 17 — pruebas funcionales de la experiencia ampliada de la portada:
 * panel de indicadores, filtros avanzados, favoritos, tema, ficha ampliada,
 * desglose de reglas de préstamo y consulta asíncrona de disponibilidad.
 */
@DisplayName("Capa 17 — experiencia ampliada de la interfaz")
@Tag("funcional")
class MejoraInterfazTest extends BaseSeleniumTest {

    private static final By FILAS = By.cssSelector("#tabla-libros tbody tr.fila-libro");

    private WebDriverWait espera() {
        return new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @BeforeEach
    void esperarCatalogo() {
        espera().until(ExpectedConditions.numberOfElementsToBeMoreThan(FILAS, 0));
    }

    private List<WebElement> filas() {
        return driver.findElements(FILAS);
    }

    private String primerTitulo() {
        return driver.findElement(By.cssSelector("#tabla-libros tbody tr.fila-libro td.titulo-libro")).getText();
    }

    @Test
    @DisplayName("CP-C17-01 — el panel muestra indicadores reales del catálogo")
    void panelDeIndicadores() {
        espera().until(ExpectedConditions.textToBe(By.id("total-ejemplares"), "6"));
        espera().until(ExpectedConditions.textToBe(By.id("resumen-reciente"), "Java desde cero"));

        assertEquals("6", driver.findElement(By.id("total-disponibles")).getText());
        assertEquals("3", driver.findElement(By.id("max-prestamos")).getText());
        assertEquals(3, driver.findElements(By.cssSelector("#lista-categorias .categoria-item")).size());
        assertEquals("Java desde cero",
                driver.findElement(By.cssSelector("#libro-destacado h3")).getText());
    }

    @Test
    @DisplayName("CP-C17-02 — ordenar, filtrar por año, disponibilidad y categoría, y limpiar")
    void filtrosYOrdenAvanzados() {
        new Select(driver.findElement(By.id("ordenar-libros"))).selectByValue("titulo-desc");
        espera().until(d -> primerTitulo().equals("Testing de Software"));

        new Select(driver.findElement(By.id("filtro-anio"))).selectByValue("2025");
        espera().until(ExpectedConditions.numberOfElementsToBe(FILAS, 1));
        assertEquals("Spring Boot básico", primerTitulo());

        driver.findElement(By.id("btn-limpiar")).click();
        espera().until(ExpectedConditions.numberOfElementsToBe(FILAS, 3));

        driver.findElement(By.id("btn-solo-disponibles")).click();
        assertEquals("true", driver.findElement(By.id("btn-solo-disponibles")).getDomAttribute("aria-pressed"));
        assertEquals(3, filas().size());

        driver.findElement(By.cssSelector(".chip-categoria[data-categoria='Programación']")).click();
        espera().until(ExpectedConditions.numberOfElementsToBe(FILAS, 1));
        assertEquals("Java desde cero", primerTitulo());
        assertEquals("Programación",
                new Select(driver.findElement(By.id("filtro-categoria"))).getFirstSelectedOption().getDomProperty("value"));

        driver.findElement(By.id("btn-limpiar")).click();
        espera().until(ExpectedConditions.numberOfElementsToBe(FILAS, 3));
        assertEquals("Todas",
                new Select(driver.findElement(By.id("filtro-categoria"))).getFirstSelectedOption().getText());
        assertEquals("", new Select(driver.findElement(By.id("ordenar-libros")))
                .getFirstSelectedOption().getDomProperty("value"));
    }

    @Test
    @DisplayName("CP-C17-03 — favoritos: marcar, filtrar y quitar con estado vacío")
    void favoritosYFiltro() {
        WebElement estrella = driver.findElements(FILAS).get(0).findElement(By.className("boton-favorito"));
        assertEquals("false", estrella.getDomAttribute("aria-pressed"));
        estrella.click();
        espera().until(ExpectedConditions.attributeToBe(
                By.cssSelector("#tabla-libros tbody tr.fila-libro .boton-favorito"), "aria-pressed", "true"));

        driver.findElement(By.id("btn-solo-favoritos")).click();
        espera().until(ExpectedConditions.numberOfElementsToBe(FILAS, 1));
        assertEquals("Java desde cero", primerTitulo());

        driver.findElements(FILAS).get(0).findElement(By.className("boton-favorito")).click();
        espera().until(ExpectedConditions.numberOfElementsToBe(FILAS, 0));
        assertTrue(driver.findElement(By.id("sin-resultados")).isDisplayed());

        driver.findElement(By.id("btn-solo-favoritos")).click();
        espera().until(ExpectedConditions.numberOfElementsToBe(FILAS, 3));
    }

    @Test
    @DisplayName("CP-C17-04 — ficha ampliada con etiquetas, cierre con Escape y cambio de tema")
    void fichaAmpliadaYTema() {
        driver.findElements(FILAS).get(1).findElement(By.className("boton-detalles")).click();
        espera().until(ExpectedConditions.visibilityOfElementLocated(By.id("modal-libro")));

        assertEquals("Spring Boot básico", driver.findElement(By.id("detalle-titulo")).getText());
        assertEquals("1 ejemplar(es)", driver.findElement(By.id("detalle-stock")).getText());
        assertEquals("Estante B-02 · Desarrollo Web", driver.findElement(By.id("detalle-ubicacion")).getText());
        assertEquals("978-0002", driver.findElement(By.id("detalle-isbn")).getText());
        assertTrue(driver.findElement(By.id("detalle-resumen")).getText().contains("Spring Boot"));
        assertEquals(3, driver.findElements(By.cssSelector("#detalle-etiquetas .etiqueta-libro")).size());

        new Actions(driver).sendKeys(Keys.ESCAPE).perform();
        espera().until(ExpectedConditions.invisibilityOfElementLocated(By.id("modal-libro")));

        WebElement html = driver.findElement(By.tagName("html"));
        String temaInicial = html.getDomAttribute("data-tema");
        driver.findElement(By.id("btn-tema")).click();
        espera().until(d -> !temaInicial.equals(d.findElement(By.tagName("html")).getDomAttribute("data-tema")));
        assertNotEquals(temaInicial, driver.findElement(By.tagName("html")).getDomAttribute("data-tema"));
        driver.findElement(By.id("btn-tema")).click();
        espera().until(d -> temaInicial.equals(d.findElement(By.tagName("html")).getDomAttribute("data-tema")));
    }

    @Test
    @DisplayName("CP-C17-05 — el préstamo muestra el desglose de reglas y los casos rápidos")
    void desgloseReglasDePrestamo() {
        new Select(driver.findElement(By.id("estudiante"))).selectByValue("1");
        espera().until(ExpectedConditions.attributeContains(By.id("info-estudiante"), "class", "activo"));

        driver.findElement(By.id("btn-evaluar")).click();
        espera().until(ExpectedConditions.textToBePresentInElementLocated(
                By.id("resultado-prestamo"), "AUTORIZADO"));
        espera().until(ExpectedConditions.visibilityOfElementLocated(By.id("detalle-evaluacion")));
        espera().until(ExpectedConditions.numberOfElementsToBe(
                By.cssSelector("#reglas-evaluacion .regla.cumple"), 4));

        driver.findElement(By.xpath("//button[contains(normalize-space(), 'Lector inactivo')]")).click();
        assertEquals("2", new Select(driver.findElement(By.id("estudiante")))
                .getFirstSelectedOption().getDomProperty("value"));
        espera().until(ExpectedConditions.attributeContains(By.id("info-estudiante"), "class", "inactivo"));

        driver.findElement(By.id("btn-evaluar")).click();
        espera().until(ExpectedConditions.textToBePresentInElementLocated(
                By.id("resultado-prestamo"), "DENEGADO"));
        espera().until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("#reglas-evaluacion .regla.incumple")));
        assertTrue(driver.findElement(By.id("motivo-evaluacion")).getText().contains("no está activo"));
    }

    @Test
    @DisplayName("CP-C17-06 — consulta asíncrona de disponibilidad con datos reales")
    void disponibilidadAsincrona() {
        WebElement boton = driver.findElement(By.id("btn-disponibilidad"));
        boton.click();
        espera().until(ExpectedConditions.visibilityOfElementLocated(By.id("estado-disponibilidad")));
        espera().until(ExpectedConditions.textToBePresentInElementLocated(
                By.id("estado-disponibilidad"), "Disponibilidad: 3 títulos con ejemplares"));
        assertTrue(driver.findElement(By.id("estado-disponibilidad"))
                .getDomAttribute("class").contains("disponible"));
        espera().until(d -> d.findElement(By.id("btn-disponibilidad")).isEnabled());
    }
}
