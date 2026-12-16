package pe.edu.iesptecnojuliaca.biblio.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Semana 14 — Base para los Page Objects.
 * Concentra el WebDriver, la espera y las operaciones comunes a todas las páginas.
 * Los localizadores y las esperas viven aquí o en las páginas concretas, nunca en las pruebas.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;
    private final String urlBase;

    protected BasePage(WebDriver driver, String urlBase) {
        this.driver = driver;
        this.urlBase = urlBase;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    protected void abrir(String ruta) {
        driver.get(urlBase + ruta);
    }

    protected WebElement visible(By localizador) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(localizador));
    }

    protected String texto(By localizador) {
        return driver.findElement(localizador).getText();
    }

    protected List<WebElement> elementos(By localizador) {
        return driver.findElements(localizador);
    }

    public String tituloDeLaPagina() {
        return driver.getTitle();
    }

    public String urlActual() {
        return driver.getCurrentUrl();
    }

    public boolean estaVisible(By localizador) {
        return driver.findElement(localizador).isDisplayed();
    }
}
