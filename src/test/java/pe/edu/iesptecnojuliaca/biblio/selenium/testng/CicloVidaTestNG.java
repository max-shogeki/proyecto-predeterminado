package pe.edu.iesptecnojuliaca.biblio.selenium.testng;

import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pe.edu.iesptecnojuliaca.biblio.selenium.support.DriverFactory;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Semana 15 — Ciclo de vida de pruebas automatizadas con TestNG.
 * Demuestra anotaciones de suite, clase y método, DataProvider, grupos,
 * prioridad, dependencia entre métodos, expectedExceptions y timeOut.
 * Cada método abre y cierra su propio navegador para garantizar aislamiento.
 */
public class CicloVidaTestNG {

    private static final List<String> EVENTOS = new ArrayList<>();

    private WebDriver driver;
    private WebDriverWait espera;
    private String urlBase;

    public static void limpiarEventos() {
        EVENTOS.clear();
    }

    public static List<String> eventos() {
        return List.copyOf(EVENTOS);
    }

    @BeforeSuite(alwaysRun = true)
    public void antesDeLaSuite() {
        EVENTOS.add("BeforeSuite");
    }

    @AfterSuite(alwaysRun = true)
    public void despuesDeLaSuite() {
        EVENTOS.add("AfterSuite");
    }

    @BeforeClass(alwaysRun = true)
    public void antesDeLaClase() {
        EVENTOS.add("BeforeClass");
    }

    @AfterClass(alwaysRun = true)
    public void despuesDeLaClase() {
        EVENTOS.add("AfterClass");
    }

    @BeforeMethod(alwaysRun = true)
    public void abrirNavegador() {
        EVENTOS.add("BeforeMethod");
        urlBase = System.getProperty("biblio.baseUrl", "http://localhost:8080");
        driver = DriverFactory.crear("chrome");
        espera = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.get(urlBase + "/");
    }

    @AfterMethod(alwaysRun = true)
    public void cerrarNavegador() {
        EVENTOS.add("AfterMethod");
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    @Test(groups = {"humo"}, priority = 1,
            description = "El catálogo carga los tres libros registrados")
    public void catalogoMuestraTresLibros() {
        espera.until(ExpectedConditions.numberOfElementsToBeMoreThan(
                By.cssSelector("#tabla-libros tbody tr.fila-libro"), 0));

        List<WebElement> filas = driver.findElements(
                By.cssSelector("#tabla-libros tbody tr.fila-libro"));
        Assert.assertEquals(filas.size(), 3, "deben mostrarse tres libros");
        Assert.assertEquals(driver.findElement(By.id("titulo-principal")).getText(),
                "Biblioteca Virtual - IESTP Manuel Núñez Butrón");
        Assert.assertEquals(driver.findElement(By.id("total-libros")).getText(), "3");
    }

    @Test(groups = {"humo"}, priority = 2, dependsOnMethods = "catalogoMuestraTresLibros",
            description = "La búsqueda por título filtra el catálogo")
    public void buscarLibro() {
        WebElement buscador = driver.findElement(By.id("buscar-libro"));
        buscador.sendKeys("Spring");

        espera.until(ExpectedConditions.numberOfElementsToBe(
                By.cssSelector("#tabla-libros tbody tr.fila-libro"), 1));

        Assert.assertEquals(driver.findElement(
                By.cssSelector("#tabla-libros tbody tr.fila-libro td.titulo-libro")).getText(),
                "Spring Boot básico");
    }

    @Test(groups = {"regresion"}, priority = 5, timeOut = 15000,
            description = "Una búsqueda sin coincidencias muestra el aviso y vacía la tabla")
    public void buscarSinResultados() {
        driver.findElement(By.id("buscar-libro")).sendKeys("ZZZ");

        espera.until(ExpectedConditions.visibilityOfElementLocated(By.id("sin-resultados")));

        Assert.assertEquals(driver.findElements(
                By.cssSelector("#tabla-libros tbody tr.fila-libro")).size(), 0);
        Assert.assertTrue(driver.findElement(By.id("sin-resultados")).isDisplayed());
    }

    @DataProvider(name = "prestamos")
    public Object[][] prestamos() {
        return new Object[][]{
                {"1", "2", "0", "AUTORIZADO"},
                {"1", "1", "2", "AUTORIZADO"},
                {"2", "1", "0", "DENEGADO"},
                {"1", "0", "0", "DENEGADO"},
                {"3", "1", "3", "DENEGADO"}
        };
    }

    @Test(dataProvider = "prestamos", groups = {"datos", "regresion"}, priority = 3,
            description = "Evalúa préstamos con datos externos y verifica el resultado")
    public void evaluarPrestamo(String idEstudiante, String stock, String activos, String esperado) {
        new Select(driver.findElement(By.id("estudiante"))).selectByValue(idEstudiante);
        escribir(By.id("stock"), stock);
        escribir(By.id("prestamos-activos"), activos);

        driver.findElement(By.id("btn-evaluar")).click();

        espera.until(d -> {
            String valor = d.findElement(By.id("resultado-prestamo")).getText();
            boolean listo = valor.contains("AUTORIZADO") || valor.contains("DENEGADO");
            return listo ? valor : null;
        });

        Assert.assertTrue(driver.findElement(By.id("resultado-prestamo")).getText().contains(esperado),
                "se esperaba un resultado " + esperado);
    }

    @Test(groups = {"humo"}, priority = 4, expectedExceptions = NoSuchElementException.class,
            description = "Un localizador inexistente lanza NoSuchElementException")
    public void elementoInexistente() {
        driver.findElement(By.id("elemento-que-no-existe"));
    }

    @Test(groups = {"humo"}, priority = 6, invocationCount = 2,
            description = "El modal de detalle se abre y se cierra en cada invocación")
    public void modalSeAbreYCierra() {
        espera.until(ExpectedConditions.numberOfElementsToBeMoreThan(
                By.cssSelector("#tabla-libros tbody tr.fila-libro"), 0));

        driver.findElements(By.cssSelector("#tabla-libros tbody tr.fila-libro"))
                .get(0)
                .findElement(By.className("boton-detalles"))
                .click();

        espera.until(ExpectedConditions.visibilityOfElementLocated(By.id("modal-libro")));
        Assert.assertEquals(driver.findElement(By.id("detalle-titulo")).getText(), "Java desde cero");

        driver.findElement(By.id("cerrar-modal")).click();
        espera.until(ExpectedConditions.invisibilityOfElementLocated(By.id("modal-libro")));
        Assert.assertFalse(driver.findElement(By.id("modal-libro")).isDisplayed());
    }

    private void escribir(By localizador, String valor) {
        WebElement campo = driver.findElement(localizador);
        campo.clear();
        campo.sendKeys(valor);
    }
}
