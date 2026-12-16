package pe.edu.iesptecnojuliaca.biblio.selenium;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Semana 10 — Interacciones con elementos del DOM.
 * Cubre eventos de mouse (hover, doble clic, clic derecho, arrastrar y soltar),
 * teclado, alertas nativas, ventanas, iframes y JavaScript.
 */
@DisplayName("Semana 10 — Interacciones con el DOM")
@Tag("funcional")
class InteraccionesTest extends BaseSeleniumTest {

    private WebDriverWait espera() {
        return new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @BeforeEach
    void abrirLaboratorio() {
        driver.get(urlBase() + "/laboratorio.html");
        espera().until(ExpectedConditions.visibilityOfElementLocated(By.id("titulo-laboratorio")));
    }

    @Test
    @DisplayName("CP-S10-01 — Hover: mover el mouse revela el texto oculto")
    void hoverRevelaTexto() {
        WebElement zona = driver.findElement(By.id("zona-hover"));
        WebElement texto = driver.findElement(By.id("texto-hover"));

        assertFalse(texto.isDisplayed(), "el texto inicia oculto");

        new Actions(driver).moveToElement(zona).perform();
        espera().until(ExpectedConditions.visibilityOf(texto));

        assertTrue(texto.isDisplayed());
        assertEquals("Texto revelado al pasar el mouse", texto.getText());
    }

    @Test
    @DisplayName("CP-S10-02 — Doble clic: solo el doble clic incrementa el contador")
    void dobleClicIncrementaContador() {
        WebElement boton = driver.findElement(By.id("btn-doble-clic"));

        new Actions(driver).click(boton).perform();
        assertEquals("0", driver.findElement(By.id("contador-doble-clic")).getText(),
                "un clic simple no debe incrementar el contador");

        new Actions(driver).doubleClick(boton).perform();
        espera().until(ExpectedConditions.textToBe(By.id("contador-doble-clic"), "1"));

        new Actions(driver).doubleClick(boton).perform();
        espera().until(ExpectedConditions.textToBe(By.id("contador-doble-clic"), "2"));
    }

    @Test
    @DisplayName("CP-S10-03 — Clic derecho: se registra el evento contextmenu")
    void clicDerechoRegistraEvento() {
        WebElement area = driver.findElement(By.id("area-contexto"));
        assertEquals("Sin interacción", driver.findElement(By.id("mensaje-contexto")).getText());

        new Actions(driver).contextClick(area).perform();
        espera().until(ExpectedConditions.textToBe(
                By.id("mensaje-contexto"), "Clic derecho detectado (1)"));

        new Actions(driver).contextClick(area).perform();
        espera().until(ExpectedConditions.textToBe(
                By.id("mensaje-contexto"), "Clic derecho detectado (2)"));
    }

    @Test
    @DisplayName("CP-S10-04 — Arrastrar y soltar: la caja cambia de contenedor")
    void arrastrarYSoltar() {
        WebElement caja = driver.findElement(By.id("caja-arrastrable"));
        WebElement zona = driver.findElement(By.id("zona-soltar"));

        assertTrue(caja.isDisplayed());
        assertEquals(0, zona.findElements(By.id("caja-arrastrable")).size());

        new Actions(driver).dragAndDrop(caja, zona).perform();
        espera().until(ExpectedConditions.textToBe(
                By.id("mensaje-arrastre"), "Libro arrastrado correctamente"));

        assertEquals(1, zona.findElements(By.id("caja-arrastrable")).size(),
                "la caja debe quedar dentro de la zona de destino");
        assertEquals("Arrástrame", driver.findElement(By.id("caja-arrastrable")).getText());
    }

    @Test
    @DisplayName("CP-S10-05 — Teclado: Enter envía el texto del campo")
    void enterEnviaTexto() {
        WebElement campo = driver.findElement(By.id("campo-enter"));
        campo.sendKeys("Biblioteca");

        assertEquals("Sin enviar", driver.findElement(By.id("resultado-enter")).getText());

        campo.sendKeys(Keys.ENTER);
        espera().until(ExpectedConditions.textToBe(
                By.id("resultado-enter"), "Enviado: Biblioteca"));
    }

    @Test
    @DisplayName("CP-S10-06 — Alerta: se lee el texto y se acepta")
    void aceptarAlertaNativa() {
        driver.findElement(By.id("btn-alerta")).click();

        Alert alerta = espera().until(ExpectedConditions.alertIsPresent());
        assertEquals("Bienvenido al laboratorio Biblio", alerta.getText());
        alerta.accept();

        espera().until(ExpectedConditions.not(ExpectedConditions.alertIsPresent()));
        assertEquals("Laboratorio de interacciones", driver.findElement(By.id("titulo-laboratorio")).getText());
    }

    @Test
    @DisplayName("CP-S10-07 — Ventana nueva: cambiar de contexto y volver")
    void cambiarDeVentana() {
        String ventanaOriginal = driver.getWindowHandle();

        driver.findElement(By.id("btn-ventana")).click();
        espera().until(ExpectedConditions.numberOfWindowsToBe(2));

        Set<String> ventanas = driver.getWindowHandles();
        String ventanaAyuda = ventanas.stream()
                .filter(handle -> !handle.equals(ventanaOriginal))
                .findFirst()
                .orElseThrow();

        driver.switchTo().window(ventanaAyuda);
        espera().until(ExpectedConditions.titleIs("Ayuda — Biblio"));
        assertEquals("Ayuda de Biblio", driver.findElement(By.id("titulo-ayuda-ventana")).getText());

        driver.close();
        driver.switchTo().window(ventanaOriginal);
        assertEquals("Laboratorio de interacciones — Biblio TAPF", driver.getTitle());
        assertTrue(driver.findElement(By.id("btn-ventana")).isDisplayed());
    }

    @Test
    @DisplayName("CP-S10-08 — Iframe: interactuar dentro del marco y volver al documento")
    void interactuarDentroDeIframe() {
        espera().until(ExpectedConditions.frameToBeAvailableAndSwitchToIt("marco-demo"));

        WebElement campo = driver.findElement(By.id("campo-iframe"));
        campo.sendKeys("Ana");
        driver.findElement(By.id("btn-iframe")).click();

        espera().until(ExpectedConditions.textToBe(By.id("resultado-iframe"), "Hola, Ana"));

        driver.switchTo().defaultContent();
        assertEquals("Laboratorio de interacciones",
                driver.findElement(By.id("titulo-laboratorio")).getText());
        assertTrue(driver.findElement(By.id("marco-demo")).isDisplayed());
    }

    @Test
    @DisplayName("CP-S10-09 — JavaScript: leer el título, desplazar y escribir en el DOM")
    void ejecutarJavascript() {
        JavascriptExecutor js = (JavascriptExecutor) driver;

        assertEquals("Laboratorio de interacciones — Biblio TAPF",
                js.executeScript("return document.title"));

        WebElement marco = driver.findElement(By.id("marco-demo"));
        js.executeScript("arguments[0].scrollIntoView({block: 'center'});", marco);
        espera().until(d -> ((Number) ((JavascriptExecutor) d)
                .executeScript("return Math.round(window.scrollY);")).intValue() > 0);

        js.executeScript("document.getElementById('campo-enter').value = 'valor js';");
        assertEquals("valor js", driver.findElement(By.id("campo-enter")).getDomProperty("value"));

        String textoBoton = (String) js.executeScript(
                "return document.getElementById('btn-alerta').textContent;");
        assertEquals("Mostrar alerta", textoBoton);
    }

    @Test
    @DisplayName("CP-S10-10 — Acciones con teclas modificadoras: seleccionar todo y reemplazar")
    void teclasModificadoras() {
        WebElement campo = driver.findElement(By.id("campo-enter"));
        campo.sendKeys("texto inicial");
        assertEquals("texto inicial", campo.getDomProperty("value"));

        new Actions(driver)
                .click(campo)
                .keyDown(Keys.CONTROL)
                .sendKeys("a")
                .keyUp(Keys.CONTROL)
                .sendKeys("reemplazo")
                .perform();

        assertEquals("reemplazo", campo.getDomProperty("value"));

        campo.sendKeys(Keys.ENTER);
        espera().until(ExpectedConditions.textToBe(
                By.id("resultado-enter"), "Enviado: reemplazo"));
    }
}
