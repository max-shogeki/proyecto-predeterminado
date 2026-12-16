package pe.edu.iesptecnojuliaca.biblio.selenium;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Semana 12 — Sincronización y esperas.
 * Compara espera implícita, explícita y fluida sobre operaciones asíncronas
 * con duración conocida en el laboratorio.
 */
@DisplayName("Semana 12 — Sincronización y esperas")
@Tag("funcional")
class EsperasTest extends BaseSeleniumTest {

    @BeforeEach
    void abrirLaboratorio() {
        driver.get(urlBase() + "/laboratorio.html");
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(By.id("bloque-esperas")));
    }

    private WebDriverWait espera(int segundos) {
        return new WebDriverWait(driver, Duration.ofSeconds(segundos));
    }

    @Test
    @DisplayName("CP-S12-01 — Espera implícita: encuentra un elemento creado tras 2 segundos")
    void esperaImplicita() {
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));

        driver.findElement(By.id("btn-diferido")).click();
        long inicio = System.nanoTime();
        WebElement panel = driver.findElement(By.id("panel-diferido"));
        long milisegundos = (System.nanoTime() - inicio) / 1_000_000;

        assertTrue(milisegundos >= 1500,
                "la espera implícita debió aguardar la creación del panel; tardó " + milisegundos + " ms");
        assertEquals("Panel cargado a los 2 segundos", panel.getText());
        assertTrue(panel.isDisplayed());
    }

    @Test
    @DisplayName("CP-S12-02 — Espera explícita: visibilityOfElementLocated")
    void esperaExplicitaDeVisibilidad() {
        driver.findElement(By.id("btn-diferido")).click();

        WebElement panel = espera(10)
                .until(ExpectedConditions.visibilityOfElementLocated(By.id("panel-diferido")));

        assertEquals("Panel cargado a los 2 segundos", panel.getText());
        assertTrue(panel.getDomAttribute("class").contains("disponible"));
    }

    @Test
    @DisplayName("CP-S12-03 — Espera explícita: textToBe sobre un estado cambiante")
    void esperaExplicitaDeTexto() {
        driver.findElement(By.id("btn-progreso")).click();
        assertEquals("Procesando...", driver.findElement(By.id("estado-progreso")).getText());

        espera(10).until(ExpectedConditions.textToBe(By.id("estado-progreso"), "Completado"));

        WebElement estado = driver.findElement(By.id("estado-progreso"));
        assertEquals("Completado", estado.getText());
        assertTrue(estado.getDomAttribute("class").contains("disponible"));
    }

    @Test
    @DisplayName("CP-S12-04 — Espera explícita: elementToBeClickable")
    void esperaExplicitaDeHabilitacion() {
        WebElement tardio = driver.findElement(By.id("btn-tardio"));
        assertFalse(tardio.isEnabled(), "el botón inicia deshabilitado");

        driver.findElement(By.id("btn-habilitar")).click();
        espera(10).until(ExpectedConditions.elementToBeClickable(tardio));

        assertTrue(tardio.isEnabled());
        tardio.click();
        espera(5).until(ExpectedConditions.textToBe(
                By.id("resultado-tardio"), "Acción tardía ejecutada"));
    }

    @Test
    @DisplayName("CP-S12-05 — Espera explícita: invisibilityOf")
    void esperaDeInvisibilidad() {
        driver.findElement(By.id("btn-temporal")).click();
        WebElement mensaje = driver.findElement(By.id("mensaje-temporal"));

        espera(3).until(ExpectedConditions.visibilityOf(mensaje));
        assertTrue(mensaje.isDisplayed());

        espera(10).until(ExpectedConditions.invisibilityOf(mensaje));
        assertFalse(mensaje.isDisplayed());
    }

    @Test
    @DisplayName("CP-S12-06 — Espera fluida: sondeo cada 200 ms hasta llegar a 3")
    void esperaFluida() {
        driver.findElement(By.id("btn-contador")).click();

        FluentWait<WebDriver> fluida = new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(10))
                .pollingEvery(Duration.ofMillis(200))
                .ignoring(NoSuchElementException.class);

        String valor = fluida.until(d -> {
            String texto = d.findElement(By.id("contador-espera")).getText();
            return "3".equals(texto) ? texto : null;
        });

        assertEquals("3", valor);
        assertEquals("3", driver.findElement(By.id("contador-espera")).getText());
    }

    @Test
    @DisplayName("CP-S12-07 — Condiciones combinadas con ExpectedConditions.and")
    void condicionesCombinadas() {
        driver.findElement(By.id("btn-diferido")).click();

        boolean listo = espera(10).until(ExpectedConditions.and(
                ExpectedConditions.visibilityOfElementLocated(By.id("panel-diferido")),
                ExpectedConditions.textToBe(By.id("panel-diferido"), "Panel cargado a los 2 segundos")));

        assertTrue(listo);
        assertTrue(driver.findElement(By.id("panel-diferido")).isDisplayed());
    }

    @Test
    @DisplayName("CP-S12-08 — TimeoutException al superar el tiempo máximo")
    void esperaAgotada() {
        TimeoutException excepcion = assertThrows(TimeoutException.class, () ->
                new WebDriverWait(driver, Duration.ofSeconds(1))
                        .until(ExpectedConditions.visibilityOfElementLocated(
                                By.id("elemento-que-no-existe"))));

        assertTrue(excepcion.getMessage().contains("elemento-que-no-existe")
                        || excepcion.getMessage().contains("Expected condition"),
                "el mensaje debe describir la condición incumplida");
    }

    @Test
    @DisplayName("CP-S12-09 — Leer y configurar los tiempos de espera del driver")
    void configurarTiempos() {
        assertEquals(Duration.ofSeconds(30), driver.manage().timeouts().getPageLoadTimeout());
        assertEquals(Duration.ofSeconds(20), driver.manage().timeouts().getScriptTimeout());
        assertEquals(Duration.ZERO, driver.manage().timeouts().getImplicitWaitTimeout());

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(3));
        assertEquals(Duration.ofSeconds(3), driver.manage().timeouts().getImplicitWaitTimeout());
    }
}
