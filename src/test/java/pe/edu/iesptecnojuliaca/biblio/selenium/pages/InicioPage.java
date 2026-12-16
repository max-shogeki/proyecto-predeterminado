package pe.edu.iesptecnojuliaca.biblio.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

/**
 * Semana 14 — Page Object de la página principal de Biblio.
 * Expone intenciones (buscar, filtrar, evaluar un préstamo) y oculta los localizadores.
 */
public class InicioPage extends BasePage {

    private static final By TITULO = By.id("titulo-principal");
    private static final By TOTAL_LIBROS = By.id("total-libros");
    private static final By FILAS = By.cssSelector("#tabla-libros tbody tr.fila-libro");
    private static final By SIN_RESULTADOS = By.id("sin-resultados");
    private static final By BUSCADOR = By.id("buscar-libro");
    private static final By BOTON_BUSCAR = By.id("btn-buscar");
    private static final By BOTON_LIMPIAR = By.id("btn-limpiar");
    private static final By FILTRO_CATEGORIA = By.id("filtro-categoria");
    private static final By ESTUDIANTE = By.id("estudiante");
    private static final By STOCK = By.id("stock");
    private static final By PRESTAMOS_ACTIVOS = By.id("prestamos-activos");
    private static final By BOTON_EVALUAR = By.id("btn-evaluar");
    private static final By RESULTADO = By.id("resultado-prestamo");
    private static final By MODAL = By.id("modal-libro");
    private static final By CERRAR_MODAL = By.id("cerrar-modal");
    private static final By TITULO_DETALLE = By.id("detalle-titulo");
    private static final By AUTOR_DETALLE = By.id("detalle-autor");

    public InicioPage(WebDriver driver, String urlBase) {
        super(driver, urlBase);
    }

    public InicioPage abrir() {
        abrir("/");
        visible(TITULO);
        conseguirFilas();
        return this;
    }

    public String tituloPrincipal() {
        return texto(TITULO);
    }

    public int totalLibros() {
        return Integer.parseInt(texto(TOTAL_LIBROS));
    }

    private void conseguirFilas() {
        wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(FILAS, 0));
    }

    public List<String> titulos() {
        conseguirFilas();
        return elementos(FILAS).stream()
                .map(fila -> fila.findElement(By.className("titulo-libro")).getText())
                .toList();
    }

    public List<String> autores() {
        conseguirFilas();
        return elementos(FILAS).stream()
                .map(fila -> fila.findElement(By.className("autor-libro")).getText())
                .toList();
    }

    public int filasVisibles() {
        return elementos(FILAS).size();
    }

    public InicioPage buscar(String texto) {
        WebElement campo = driver.findElement(BUSCADOR);
        campo.clear();
        if (!texto.isEmpty()) {
            campo.sendKeys(texto);
        }
        wait.until(d -> texto.equals(d.findElement(BUSCADOR).getDomProperty("value")));
        return this;
    }

    public InicioPage pulsarBuscar() {
        driver.findElement(BOTON_BUSCAR).click();
        return this;
    }

    public InicioPage limpiarFiltros() {
        driver.findElement(BOTON_LIMPIAR).click();
        wait.until(d -> d.findElement(BUSCADOR).getDomProperty("value").isEmpty());
        return this;
    }

    public InicioPage seleccionarCategoria(String categoria) {
        new Select(driver.findElement(FILTRO_CATEGORIA)).selectByVisibleText(categoria);
        return this;
    }

    public boolean sinResultadosVisible() {
        return driver.findElement(SIN_RESULTADOS).isDisplayed();
    }

    public InicioPage evaluarPrestamo(String idEstudiante, int stock, int prestamosActivos) {
        new Select(driver.findElement(ESTUDIANTE)).selectByValue(idEstudiante);

        WebElement campoStock = driver.findElement(STOCK);
        campoStock.clear();
        campoStock.sendKeys(String.valueOf(stock));

        WebElement campoPrestamos = driver.findElement(PRESTAMOS_ACTIVOS);
        campoPrestamos.clear();
        campoPrestamos.sendKeys(String.valueOf(prestamosActivos));

        driver.findElement(BOTON_EVALUAR).click();

        wait.until(d -> {
            WebElement resultado = d.findElement(RESULTADO);
            String valor = resultado.getText();
            boolean listo = valor.contains("AUTORIZADO") || valor.contains("DENEGADO");
            return resultado.isDisplayed() && listo ? valor : null;
        });
        return this;
    }

    public String resultadoPrestamo() {
        return texto(RESULTADO);
    }

    public InicioPage abrirDetalle(int indice) {
        conseguirFilas();
        elementos(FILAS).get(indice)
                .findElement(By.className("boton-detalles"))
                .click();
        visible(MODAL);
        return this;
    }

    public String tituloDelDetalle() {
        return texto(TITULO_DETALLE);
    }

    public String autorDelDetalle() {
        return texto(AUTOR_DETALLE);
    }

    public InicioPage cerrarDetalle() {
        driver.findElement(CERRAR_MODAL).click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(MODAL));
        return this;
    }

    public boolean modalVisible() {
        return driver.findElement(MODAL).isDisplayed();
    }
}
