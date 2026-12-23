package pe.edu.iesptecnojuliaca.animeworld;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.Wait;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.locators.RelativeLocator;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.time.Duration;
import java.util.List;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Práctica de localizadores tradicionales y relativos, Select, interacciones DOM,
 * esperas implícitas/ explícitas/ fluidas y manejo de excepciones.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SeleniumTecnicasAvanzadasTest {

    @LocalServerPort
    private int port;

    private WebDriver driver;
    private WebDriverWait explicitWait;

    private String url(String path) {
        return "http://localhost:" + port + path;
    }

    @BeforeEach
    void startBrowser() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new", "--disable-gpu", "--no-sandbox",
                "--disable-dev-shm-usage", "--window-size=1440,1000", "--log-level=3");
        driver = new ChromeDriver(options);

        // Espera implícita: cero para evitar mezclarla con las esperas explícitas.
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        explicitWait = new WebDriverWait(driver, Duration.ofSeconds(12));
        explicitWait.ignoring(org.openqa.selenium.StaleElementReferenceException.class);
    }

    @AfterEach
    void closeBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    void localizadoresRelativosYSelectPermitenFiltrarElCatalogo() {
        driver.get(url("/explorar.html"));

        By genero = By.id("f-genero");
        By anio = RelativeLocator.with(By.tagName("select")).below(genero);
        By etiquetaGenero = RelativeLocator.with(By.tagName("label")).near(genero);

        WebElement selectorGenero = explicitWait.until(
                ExpectedConditions.visibilityOfElementLocated(genero));
        WebElement labelGenero = explicitWait.until(
                ExpectedConditions.visibilityOfElementLocated(etiquetaGenero));
        assertEquals("f-genero", labelGenero.getAttribute("for"),
                "El localizador near debe encontrar la etiqueta del selector de género.");
        WebElement selectorAnio = explicitWait.until(
                ExpectedConditions.visibilityOfElementLocated(anio));

        assertEquals("f-anio", selectorAnio.getAttribute("id"),
                "El selector ubicado debajo del género debe ser el año.");

        // Select: seleccionar una opción real cargada por la aplicación.
        Select selectGenero = new Select(selectorGenero);
        explicitWait.until(d -> selectGenero.getOptions().size() > 1);
        List<WebElement> opciones = selectGenero.getOptions();
        String primerGenero = opciones.stream()
                .map(option -> option.getAttribute("value"))
                .filter(value -> value != null && !value.isBlank())
                .findFirst()
                .orElseThrow(() -> new AssertionError("No se cargaron géneros para seleccionar."));
        selectGenero.selectByValue(primerGenero);
        assertEquals(primerGenero, selectGenero.getFirstSelectedOption().getAttribute("value"));

        // Interacción DOM: escribir, seleccionar y enviar el formulario.
        WebElement busqueda = explicitWait.until(
                ExpectedConditions.elementToBeClickable(By.id("f-q")));
        busqueda.sendKeys("Frieren");
        WebElement botonBuscar = explicitWait.until(
                ExpectedConditions.presenceOfElementLocated(
                        By.cssSelector("#form-filtros button[type='submit']")));
        // El sitio usa scroll suave y el panel de filtros es desplazable: llevamos el botón
        // al centro de forma instantánea antes de pulsarlo para evitar clics interceptados.
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({behavior:'instant', block:'center', inline:'center'});", botonBuscar);
        explicitWait.until(ExpectedConditions.elementToBeClickable(botonBuscar)).click();

        assertTrue(explicitWait.until(ExpectedConditions.urlContains("q=Frieren")));
    }

    @Test
    void esperasExplicitaYFluidaSincronizanLaCargaDeLaPagina() {
        driver.get(url("/explorar.html"));

        // Espera explícita: condición concreta con límite máximo.
        WebElement campo = explicitWait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("f-q")));
        assertTrue(campo.isDisplayed());

        // Espera fluida: intervalo configurable y excepciones transitorias ignoradas.
        Wait<WebDriver> fluentWait = new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(10))
                .pollingEvery(Duration.ofMillis(250))
                .ignoring(NoSuchElementException.class)
                .ignoring(org.openqa.selenium.StaleElementReferenceException.class);

        String titulo = fluentWait.until((Function<WebDriver, String>) webDriver -> {
            WebElement heading = webDriver.findElement(By.cssSelector("main h1"));
            String text = heading.getText();
            return text == null || text.isBlank() ? null : text;
        });
        assertTrue(titulo.toLowerCase().contains("catálogo"));
    }

    @Test
    void manejoDeExcepcionesInformaElementosAusentesYTimeouts() {
        driver.get(url("/explorar.html"));

        assertThrows(NoSuchElementException.class,
                () -> driver.findElement(By.id("elemento-que-no-existe")));

        assertThrows(TimeoutException.class,
                () -> new WebDriverWait(driver, Duration.ofMillis(300))
                        .until(ExpectedConditions.visibilityOfElementLocated(
                                By.id("elemento-que-no-existe"))));

        // La página actual no contiene controles ocultos por diseño en este flujo;
        // se valida visibilidad antes de interactuar para evitar errores de elemento no visible.
        WebElement visible = explicitWait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("f-q")));
        assertTrue(visible.isDisplayed());
    }
}
