package pe.edu.iesptecnojuliaca.biblio.selenium;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Semana 9 — Manejo de elementos del DOM con Selenium WebDriver.
 * Recorre listas de elementos, busca dentro de un elemento, lee atributos,
 * propiedades y estados, y opera controles de formulario.
 */
@DisplayName("Semana 9 — Manejo de elementos")
@Tag("funcional")
class ManejoElementosTest extends BaseSeleniumTest {

    private WebDriverWait espera() {
        return new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    private void esperarCatalogo() {
        espera().until(ExpectedConditions.numberOfElementsToBeMoreThan(
                By.cssSelector("#tabla-libros tbody tr.fila-libro"), 0));
    }

    private List<WebElement> filas() {
        return driver.findElements(By.cssSelector("#tabla-libros tbody tr.fila-libro"));
    }

    @Test
    @DisplayName("CP-S09-11 — Iterar filas y extraer título, autor, categoría y año")
    void iterarFilasDeLaTabla() {
        esperarCatalogo();

        List<String> titulos = new ArrayList<>();
        List<String> autores = new ArrayList<>();
        List<String> categorias = new ArrayList<>();
        List<String> anios = new ArrayList<>();

        for (WebElement fila : filas()) {
            titulos.add(fila.findElement(By.className("titulo-libro")).getText());
            autores.add(fila.findElement(By.className("autor-libro")).getText());
            categorias.add(fila.findElement(By.className("categoria-libro")).getText());
            anios.add(fila.findElement(By.className("anio-libro")).getText());
        }

        assertEquals(List.of("Java desde cero", "Spring Boot básico", "Testing de Software"), titulos);
        assertEquals(List.of("Carlos Pérez", "Ana Torres", "Luis Ramos"), autores);
        assertEquals(List.of("Programación", "Desarrollo Web", "Pruebas de Software"), categorias);
        assertEquals(List.of("2026", "2025", "2024"), anios);
    }

    @Test
    @DisplayName("CP-S09-12 — Buscar elementos dentro de otro elemento")
    void buscarDentroDeUnElemento() {
        esperarCatalogo();

        WebElement primeraFila = filas().get(0);
        assertEquals(5, primeraFila.findElements(By.tagName("td")).size(),
                "cada fila tiene 5 celdas");

        WebElement botonDetalle = primeraFila.findElement(By.className("boton-detalles"));
        assertEquals("Detalles", botonDetalle.getText());
        assertTrue(botonDetalle.isEnabled());

        WebElement segundaFila = filas().get(1);
        assertEquals("Ana Torres",
                segundaFila.findElement(By.cssSelector("td.autor-libro")).getText());
        assertEquals("Desarrollo Web",
                segundaFila.findElement(By.xpath("td[3]")).getText());
    }

    @Test
    @DisplayName("CP-S09-13 — Leer atributos, propiedades y estado de un campo deshabilitado")
    void atributosYPropiedades() {
        WebElement codigo = driver.findElement(By.id("codigo-prestamo"));

        assertEquals("PR-2026-0001", codigo.getDomProperty("value"));
        assertNotNull(codigo.getDomAttribute("readonly"));
        assertTrue(Boolean.parseBoolean(codigo.getDomProperty("disabled")));
        assertFalse(codigo.isEnabled(), "el código es de solo lectura");
        assertEquals("codigoPrestamo", codigo.getDomAttribute("name"));
    }

    @Test
    @DisplayName("CP-S09-14 — Operar un select y leer sus opciones")
    void seleccionarOpciones() {
        Select filtro = new Select(driver.findElement(By.id("filtro-categoria")));

        List<String> opciones = filtro.getOptions().stream()
                .map(WebElement::getText)
                .toList();
        assertEquals(List.of("Todas", "Programación", "Desarrollo Web", "Pruebas de Software"), opciones);
        assertFalse(filtro.isMultiple());

        filtro.selectByVisibleText("Desarrollo Web");
        assertEquals("Desarrollo Web", filtro.getFirstSelectedOption().getText());

        Select estudiante = new Select(driver.findElement(By.id("estudiante")));
        assertEquals(4, estudiante.getOptions().size(), "opción vacía + 3 estudiantes");
        estudiante.selectByValue("2");
        assertEquals("Maria Lopez (inactivo)", estudiante.getFirstSelectedOption().getText());
        assertEquals("2", estudiante.getFirstSelectedOption().getDomProperty("value"));
    }

    @Test
    @DisplayName("CP-S09-15 — Escribir, limpiar y filtrar la tabla desde el buscador")
    void escribirYLimpiar() {
        esperarCatalogo();
        WebElement buscador = driver.findElement(By.id("buscar-libro"));

        buscador.sendKeys("Spring");
        espera().until(ExpectedConditions.numberOfElementsToBe(
                By.cssSelector("#tabla-libros tbody tr.fila-libro"), 1));
        assertEquals("Spring", buscador.getDomProperty("value"));
        assertEquals("Spring Boot básico",
                driver.findElement(By.cssSelector("#tabla-libros tbody tr.fila-libro td.titulo-libro")).getText());

        driver.findElement(By.id("btn-limpiar")).click();
        espera().until(ExpectedConditions.numberOfElementsToBe(
                By.cssSelector("#tabla-libros tbody tr.fila-libro"), 3));
        assertEquals("", buscador.getDomProperty("value"));

        buscador.sendKeys("ZZZ");
        espera().until(ExpectedConditions.visibilityOfElementLocated(By.id("sin-resultados")));
        assertEquals(0, filas().size());
        assertTrue(driver.findElement(By.id("sin-resultados")).isDisplayed());
    }

    @Test
    @DisplayName("CP-S09-16 — Cambiar de sección y observar el estado de los enlaces")
    void estadoDeLosEnlaces() {
        WebElement inicio = driver.findElement(By.id("nav-inicio"));
        assertTrue(inicio.getDomAttribute("class").contains("activo"));

        driver.findElement(By.id("nav-prestamo")).click();
        espera().until(ExpectedConditions.attributeContains(
                By.id("nav-prestamo"), "class", "activo"));

        assertFalse(driver.findElement(By.id("nav-inicio"))
                .getDomAttribute("class").contains("activo"));
        assertTrue(driver.findElement(By.id("seccion-prestamo")).isDisplayed());
    }

    @Test
    @DisplayName("CP-S09-17 — Comprobar la estructura DOM de la tabla")
    void estructuraDeLaTabla() {
        esperarCatalogo();

        WebElement tabla = driver.findElement(By.id("tabla-libros"));
        assertEquals(1, tabla.findElements(By.tagName("thead")).size());
        assertEquals(1, tabla.findElements(By.tagName("tbody")).size());
        assertEquals(1, tabla.findElements(By.cssSelector("thead tr")).size());
        assertEquals(3, tabla.findElements(By.cssSelector("tbody tr")).size());

        List<WebElement> celdas = tabla.findElements(By.cssSelector("tbody tr:first-child td"));
        assertEquals(5, celdas.size());
        assertEquals("titulo-libro", celdas.get(0).getDomAttribute("class"));
        assertEquals("autor-libro", celdas.get(1).getDomAttribute("class"));
        assertEquals("categoria-libro", celdas.get(2).getDomAttribute("class"));
        assertEquals("anio-libro", celdas.get(3).getDomAttribute("class"));
        assertNull(celdas.get(4).getDomAttribute("class"), "la celda de acciones no tiene clase");
    }

    @Test
    @DisplayName("CP-S09-18 — Recolectar y filtrar elementos con streams de Java")
    void recolectarConStreams() {
        esperarCatalogo();

        List<String> categorias = filas().stream()
                .map(fila -> fila.findElement(By.className("categoria-libro")).getText())
                .filter(categoria -> categoria.contains("Desarrollo"))
                .toList();

        assertEquals(List.of("Desarrollo Web"), categorias);

        boolean existeAnio2024 = filas().stream()
                .map(fila -> fila.findElement(By.className("anio-libro")).getText())
                .anyMatch("2024"::equals);
        assertTrue(existeAnio2024);
    }

    @Test
    @DisplayName("CP-S09-19 — Mostrar y ocultar el modal de detalles")
    void mostrarYOcultarModal() {
        esperarCatalogo();

        WebElement modal = driver.findElement(By.id("modal-libro"));
        assertFalse(modal.isDisplayed(), "el modal inicia oculto");

        driver.findElement(By.cssSelector("#tabla-libros tbody tr:nth-child(2) .boton-detalles")).click();
        espera().until(ExpectedConditions.visibilityOf(modal));

        assertEquals("Spring Boot básico", driver.findElement(By.id("detalle-titulo")).getText());
        assertEquals("Ana Torres", driver.findElement(By.id("detalle-autor")).getText());
        assertTrue(modal.getDomAttribute("aria-modal").equals("true"));

        driver.findElement(By.id("btn-cerrar-detalle")).click();
        espera().until(ExpectedConditions.invisibilityOf(modal));
        assertFalse(modal.isDisplayed());
    }
}
