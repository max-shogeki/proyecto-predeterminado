package pe.edu.iesptecnojuliaca.animeworld;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas funcionales de interfaz con Selenium + Chrome headless sobre el servidor real.
 * Usan una base H2 en memoria independiente para no interferir con las demás pruebas.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AnimeWorldUiSeleniumTest {

    @DynamicPropertySource
    static void baseDeDatosUi(DynamicPropertyRegistry registro) {
        registro.add("spring.datasource.url", () -> "jdbc:h2:mem:animeworld-ui;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE");
    }

    @LocalServerPort
    private int puerto;

    private WebDriver driver;
    private WebDriverWait espera;

    private String url(String ruta) {
        return "http://localhost:" + puerto + ruta;
    }

    @BeforeEach
    void abrirNavegador() {
        ChromeOptions opciones = new ChromeOptions();
        opciones.addArguments(
                "--headless=new",
                "--disable-gpu",
                "--no-sandbox",
                "--disable-dev-shm-usage",
                "--window-size=1440,1000",
                "--log-level=3");
        driver = new ChromeDriver(opciones);
        espera = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    @AfterEach
    void cerrarNavegador() {
        if (driver != null) {
            driver.quit();
        }
    }

    private void escribir(By localizador, String texto) {
        WebElement elemento = espera.until(ExpectedConditions.visibilityOfElementLocated(localizador));
        elemento.clear();
        elemento.sendKeys(texto);
    }

    private void hacerClic(By localizador) {
        WebElement elemento = espera.until(ExpectedConditions.presenceOfElementLocated(localizador));
        // El sitio usa scroll-behavior:smooth; desplazamos de forma instantánea para que
        // WebDriver no pulse mientras la página aún se está desplazando.
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({behavior:'instant', block:'center', inline:'center'});", elemento);
        espera.until(ExpectedConditions.elementToBeClickable(elemento)).click();
    }

    private int contar(By localizador) {
        return driver.findElements(localizador).size();
    }

    private void esperarCantidadMinima(By localizador, int minimo) {
        espera.until(d -> d.findElements(localizador).size() >= minimo);
    }

    private void iniciarSesion(String usuario, String password) {
        driver.get(url("/login.html"));
        escribir(By.id("login-usuario"), usuario);
        escribir(By.id("login-password"), password);
        hacerClic(By.id("btn-login"));
        espera.until(ExpectedConditions.urlContains("/index.html"));
    }

    @Test
    void portadaMuestraHeroeTendenciasYExplorarFiltraPorBusqueda() {
        driver.get(url("/index.html"));

        espera.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("#hero-contenido .hero-titulo")));
        assertFalse(driver.findElement(By.cssSelector("#hero-contenido .hero-titulo")).getText().isBlank());
        esperarCantidadMinima(By.cssSelector("#grid-populares .tarjeta-anime"), 6);
        assertTrue(contar(By.cssSelector("#grid-mejor-valorados .tarjeta-anime, #grid-valorados .tarjeta-anime")) >= 1);
        assertEquals(18, contar(By.cssSelector("#grid-generos .chip-genero")));
        esperarCantidadMinima(By.cssSelector("#grid-temporada .tarjeta-anime"), 1);
        assertFalse(driver.findElement(By.id("nav-admin")).isDisplayed(),
                "El enlace de administración debe estar oculto para invitados");
        assertEquals("Iniciar sesión", driver.findElement(By.cssSelector("#zona-usuario .boton.ghost")).getText().trim());

        hacerClic(By.cssSelector("a.nav-link[data-nav='explorar']"));
        espera.until(ExpectedConditions.urlContains("/explorar.html"));
        esperarCantidadMinima(By.cssSelector("#grid-resultados .tarjeta-anime"), 12);

        escribir(By.id("f-q"), "Frieren");
        hacerClic(By.cssSelector("#form-filtros button[type='submit']"));
        espera.until(ExpectedConditions.urlContains("q=Frieren"));
        espera.until(d -> {
            try {
                List<WebElement> tarjetas = d.findElements(By.cssSelector("#grid-resultados .tarjeta-anime"));
                return tarjetas.size() >= 1 && tarjetas.stream()
                        .allMatch(t -> t.getText().toLowerCase().contains("frieren"));
            } catch (StaleElementReferenceException e) {
                // La búsqueda en tiempo real puede volver a pintar la grilla mientras se lee.
                return false;
            }
        });
        espera.until(ExpectedConditions.textToBePresentInElementLocated(By.id("resumen-resultados"), "animes encontrados"));
        assertTrue(contar(By.cssSelector("#grid-resultados .tarjeta-anime")) <= 3);
    }

    @Test
    void registroFavoritoYMiListaFuncionanDeExtremoAExtremo() {
        String sufijo = String.valueOf(System.currentTimeMillis() % 1_000_000);
        String username = "ui_" + sufijo;
        String email = "ui_" + sufijo + "@animeworld.pe";

        driver.get(url("/registro.html"));
        escribir(By.id("reg-nombre"), "Usuario UI");
        escribir(By.id("reg-username"), username);
        escribir(By.id("reg-email"), email);
        escribir(By.id("reg-password"), "UiPassword123!");
        escribir(By.id("reg-password2"), "UiPassword123!");
        hacerClic(By.id("btn-registro"));

        espera.until(ExpectedConditions.urlContains("/index.html"));
        espera.until(ExpectedConditions.textToBePresentInElementLocated(By.id("zona-usuario"), "Usuario UI"));
        assertFalse(driver.findElement(By.id("nav-admin")).isDisplayed());

        driver.get(url("/explorar.html?q=Chainsaw%20Man"));
        esperarCantidadMinima(By.cssSelector("#grid-resultados .tarjeta-anime"), 1);
        hacerClic(By.cssSelector("#grid-resultados .tarjeta-anime .tarjeta-titulo a"));
        espera.until(ExpectedConditions.urlContains("/anime.html?id="));
        espera.until(ExpectedConditions.textToBePresentInElementLocated(By.cssSelector(".detalle-info h1"), "Chainsaw Man"));

        WebElement botonFavorito = espera.until(ExpectedConditions.elementToBeClickable(By.cssSelector(".detalle-acciones [data-favorito-id]")));
        botonFavorito.click();
        espera.until(d -> "true".equals(d.findElement(By.cssSelector(".detalle-acciones [data-favorito-id]"))
                .getAttribute("aria-pressed")));
        espera.until(ExpectedConditions.textToBePresentInElementLocated(By.id("total-favoritos"), "1"));
        assertTrue(driver.findElement(By.cssSelector(".detalle-acciones .texto-favorito")).getText().contains("En favoritos"));

        driver.get(url("/favoritos.html"));
        esperarCantidadMinima(By.cssSelector("#grid-favoritos .tarjeta-anime"), 1);
        assertTrue(driver.findElement(By.cssSelector("#grid-favoritos .tarjeta-anime")).getText().contains("Chainsaw Man"));
        assertTrue(driver.findElement(By.id("resumen-favoritos")).getText().contains("1"));

        driver.get(url("/mi-lista.html"));
        espera.until(ExpectedConditions.textToBePresentInElementLocated(By.id("perfil-nombre-visible"), "Usuario UI"));
        espera.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("#lista-entradas .estado-vacio")));
        assertTrue(driver.findElement(By.cssSelector("#lista-entradas .estado-vacio")).getText().contains("Tu lista está vacía"));

        driver.get(url("/explorar.html?q=Chainsaw%20Man"));
        esperarCantidadMinima(By.cssSelector("#grid-resultados .tarjeta-anime"), 1);
        hacerClic(By.cssSelector("#grid-resultados .tarjeta-anime .tarjeta-titulo a"));
        espera.until(ExpectedConditions.visibilityOfElementLocated(By.id("form-lista")));
        new Select(driver.findElement(By.id("lista-estado"))).selectByValue("VIENDO");
        escribir(By.id("lista-progreso"), "3");
        escribir(By.id("lista-puntuacion"), "9");
        hacerClic(By.id("btn-guardar-lista"));

        espera.until(ExpectedConditions.visibilityOfElementLocated(By.id("btn-quitar-lista")));
        espera.until(ExpectedConditions.textToBePresentInElementLocated(By.id("panel-seguimiento"), "Viendo"));

        driver.get(url("/mi-lista.html"));
        esperarCantidadMinima(By.cssSelector("#lista-entradas .tarjeta-lista"), 1);
        WebElement entrada = driver.findElement(By.cssSelector("#lista-entradas .tarjeta-lista"));
        assertTrue(entrada.getText().contains("Chainsaw Man"));
        assertTrue(entrada.getText().contains("3/"));
        assertTrue(entrada.getText().contains("Tu nota: ★ 9/10"));

        // Editar el seguimiento desde la propia lista.
        hacerClic(By.cssSelector("#lista-entradas [data-editar-lista]"));
        WebElement formulario = espera.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("#lista-entradas [data-form-lista]")));
        new Select(formulario.findElement(By.name("estado"))).selectByValue("COMPLETADO");
        WebElement progreso = formulario.findElement(By.name("progreso"));
        progreso.clear();
        progreso.sendKeys("12");
        formulario.findElement(By.cssSelector("button[type='submit']")).click();
        espera.until(ExpectedConditions.textToBePresentInElementLocated(
                By.cssSelector("#lista-entradas .tarjeta-lista .tarjeta-lista-meta"), "Completado"));
    }

    @Test
    void demoIniciaSesionConsultaSuListaResenaYEditaSuPerfil() {
        driver.get(url("/login.html"));
        hacerClic(By.id("btn-demo"));
        assertEquals("demo", driver.findElement(By.id("login-usuario")).getAttribute("value"));
        hacerClic(By.id("btn-login"));
        espera.until(ExpectedConditions.urlContains("/index.html"));
        espera.until(ExpectedConditions.textToBePresentInElementLocated(By.id("zona-usuario"), "Demo Otaku"));

        driver.get(url("/mi-lista.html"));
        esperarCantidadMinima(By.cssSelector("#lista-entradas .tarjeta-lista"), 6);
        assertTrue(driver.findElement(By.id("tabs-estado")).getText().contains("Viendo (2)"));
        assertTrue(driver.findElement(By.id("tabs-estado")).getText().contains("Completado (2)"));

        hacerClic(By.cssSelector("#tabs-estado [data-filtro='COMPLETADO']"));
        espera.until(d -> d.findElements(By.cssSelector("#lista-entradas .tarjeta-lista")).size() == 2);

        // Editar perfil desde el modal.
        hacerClic(By.id("btn-abrir-perfil"));
        espera.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("#modal-perfil.abierto")));
        escribir(By.id("perfil-bio"), "Fan del shonen, el seinen y los clásicos (perfil editado en UI)");
        hacerClic(By.cssSelector("#form-perfil button[type='submit']"));
        espera.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("#modal-perfil.abierto")));

        driver.get(url("/explorar.html?q=Frieren"));
        esperarCantidadMinima(By.cssSelector("#grid-resultados .tarjeta-anime"), 1);
        hacerClic(By.cssSelector("#grid-resultados .tarjeta-anime .tarjeta-titulo a"));
        espera.until(ExpectedConditions.urlContains("/anime.html?id="));
        espera.until(ExpectedConditions.textToBePresentInElementLocated(
                By.cssSelector(".detalle-info h1"), "Frieren: Beyond Journey's End"));
        esperarCantidadMinima(By.cssSelector(".resenas-lista .resena"), 1);
        String resenas = driver.findElement(By.id("resenas-contenedor")).getText();
        assertTrue(resenas.contains("Un viaje tranquilo"));
        assertTrue(resenas.contains("Eliminar mi reseña"));
        assertTrue(driver.findElement(By.id("panel-seguimiento")).getText().contains("Completado"));
        esperarCantidadMinima(By.cssSelector("#similares-grid .tarjeta-anime"), 1);
        assertTrue(contar(By.cssSelector("#episodios-lista .episodio-card")) >= 12);
    }

    @Test
    void administradorAccedeAlPanelGestionaTabsYPruebaElRespaldoLocalDeJikan() {
        driver.get(url("/login.html"));
        hacerClic(By.id("btn-demo-admin"));
        assertEquals("admin", driver.findElement(By.id("login-usuario")).getAttribute("value"));
        hacerClic(By.id("btn-login"));
        espera.until(ExpectedConditions.urlContains("/index.html"));
        espera.until(ExpectedConditions.visibilityOfElementLocated(By.id("nav-admin")));

        hacerClic(By.id("nav-admin"));
        espera.until(ExpectedConditions.urlContains("/admin.html"));
        esperarCantidadMinima(By.cssSelector("#admin-stats .stat"), 6);
        esperarCantidadMinima(By.cssSelector("#tbody-animes tr"), 125);
        assertEquals("18", driver.findElements(By.cssSelector("#admin-stats .stat-numero")).get(1).getText());

        hacerClic(By.cssSelector("#admin-tabs [data-tab='generos']"));
        espera.until(ExpectedConditions.visibilityOfElementLocated(By.id("panel-generos")));
        esperarCantidadMinima(By.cssSelector("#lista-admin-generos .genero-fila"), 18);

        hacerClic(By.cssSelector("#admin-tabs [data-tab='animes']"));
        espera.until(ExpectedConditions.visibilityOfElementLocated(By.id("panel-animes")));
        hacerClic(By.id("btn-nuevo-anime"));
        espera.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("#modal-anime.abierto")));
        assertTrue(driver.findElement(By.id("titulo-modal-anime")).getText().contains("Nuevo anime"));
        hacerClic(By.cssSelector("#modal-anime [data-cerrar-modal]"));
        espera.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("#modal-anime.abierto")));

        hacerClic(By.cssSelector("#admin-tabs [data-tab='jikan']"));
        espera.until(ExpectedConditions.visibilityOfElementLocated(By.id("panel-jikan")));
        escribir(By.id("jikan-q"), "Frieren");
        hacerClic(By.id("btn-jikan"));
        espera.until(ExpectedConditions.textToBePresentInElementLocated(By.id("jikan-estado"), "respaldo"));
        esperarCantidadMinima(By.cssSelector("#jikan-resultados .admin-resena"), 1);
        assertTrue(driver.findElement(By.id("jikan-resultados")).getText().contains("Frieren"));

        // Las vistas públicas muestran el chip de usuario administrador y el enlace Admin.
        ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, 0)");
        assertTrue(driver.findElement(By.id("zona-usuario")).getText().contains("Administrador"));
    }
}
