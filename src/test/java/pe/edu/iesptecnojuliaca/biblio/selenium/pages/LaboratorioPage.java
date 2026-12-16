package pe.edu.iesptecnojuliaca.biblio.selenium.pages;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.Select;

import java.time.Duration;
import java.util.List;

/**
 * Semana 14 — Page Object del laboratorio de interacciones.
 * Encapsula las acciones de mouse, teclado, alertas, Select y esperas.
 */
public class LaboratorioPage extends BasePage {

    private static final By TITULO = By.id("titulo-laboratorio");
    private static final By ZONA_HOVER = By.id("zona-hover");
    private static final By TEXTO_HOVER = By.id("texto-hover");
    private static final By BOTON_DOBLE_CLIC = By.id("btn-doble-clic");
    private static final By CONTADOR_DOBLE_CLIC = By.id("contador-doble-clic");
    private static final By CAJA = By.id("caja-arrastrable");
    private static final By ZONA_SOLTAR = By.id("zona-soltar");
    private static final By MENSAJE_ARRASTRE = By.id("mensaje-arrastre");
    private static final By CAMPO_ENTER = By.id("campo-enter");
    private static final By RESULTADO_ENTER = By.id("resultado-enter");
    private static final By BOTON_ALERTA = By.id("btn-alerta");
    private static final By GENEROS = By.id("generos");
    private static final By BOTON_CONTADOR = By.id("btn-contador");
    private static final By CONTADOR_ESPERA = By.id("contador-espera");
    private static final By BOTON_MOSTRAR_OCULTO = By.id("btn-mostrar-oculto");
    private static final By BOTON_OCULTO = By.id("btn-oculto");

    public LaboratorioPage(WebDriver driver, String urlBase) {
        super(driver, urlBase);
    }

    public LaboratorioPage abrir() {
        abrir("/laboratorio.html");
        visible(TITULO);
        return this;
    }

    public String revelarTextoConHover() {
        new Actions(driver).moveToElement(driver.findElement(ZONA_HOVER)).perform();
        return wait.until(ExpectedConditions.visibilityOfElementLocated(TEXTO_HOVER)).getText();
    }

    public String hacerDobleClic(int veces) {
        for (int i = 0; i < veces; i++) {
            new Actions(driver).doubleClick(driver.findElement(BOTON_DOBLE_CLIC)).perform();
        }
        String esperado = String.valueOf(veces);
        return wait.until(d -> {
            String valor = d.findElement(CONTADOR_DOBLE_CLIC).getText();
            return esperado.equals(valor) ? valor : null;
        });
    }

    public String arrastrarCaja() {
        new Actions(driver).dragAndDrop(driver.findElement(CAJA), driver.findElement(ZONA_SOLTAR)).perform();
        wait.until(ExpectedConditions.textToBe(MENSAJE_ARRASTRE, "Libro arrastrado correctamente"));
        return texto(MENSAJE_ARRASTRE);
    }

    public boolean cajaEnZonaDestino() {
        return !driver.findElement(ZONA_SOLTAR).findElements(CAJA).isEmpty();
    }

    public String enviarConEnter(String texto) {
        WebElement campo = driver.findElement(CAMPO_ENTER);
        campo.sendKeys(texto);
        campo.sendKeys(Keys.ENTER);
        wait.until(ExpectedConditions.textToBe(RESULTADO_ENTER, "Enviado: " + texto));
        return texto(RESULTADO_ENTER);
    }

    public String abrirYAceptarAlerta() {
        driver.findElement(BOTON_ALERTA).click();
        Alert alerta = wait.until(ExpectedConditions.alertIsPresent());
        String mensaje = alerta.getText();
        alerta.accept();
        wait.until(ExpectedConditions.not(ExpectedConditions.alertIsPresent()));
        return mensaje;
    }

    public List<String> seleccionarGeneros(String... generos) {
        Select select = new Select(driver.findElement(GENEROS));
        for (String genero : generos) {
            select.selectByVisibleText(genero);
        }
        return select.getAllSelectedOptions().stream()
                .map(WebElement::getText)
                .toList();
    }

    public String contarHasta(int objetivo) {
        driver.findElement(BOTON_CONTADOR).click();

        FluentWait<WebDriver> fluida = new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(10))
                .pollingEvery(Duration.ofMillis(200))
                .ignoring(NoSuchElementException.class);

        String esperado = String.valueOf(objetivo);
        return fluida.until(d -> {
            String valor = d.findElement(CONTADOR_ESPERA).getText();
            return esperado.equals(valor) ? valor : null;
        });
    }

    public LaboratorioPage mostrarBotonOculto() {
        driver.findElement(BOTON_MOSTRAR_OCULTO).click();
        visible(BOTON_OCULTO);
        return this;
    }

    public boolean botonOcultoVisible() {
        return driver.findElement(BOTON_OCULTO).isDisplayed();
    }
}
