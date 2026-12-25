package pe.edu.iesptecnojuliaca.animeworld;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Semana 09: localizadores tradicionales en Selenium WebDriver.
 *
 * <p>Interactúa con 20 elementos reales de AnimeWorld y utiliza exactamente
 * dos veces cada localizador tradicional: {@code id}, {@code name},
 * {@code className}, {@code tagName}, {@code linkText},
 * {@code partialLinkText}, {@code cssSelector} y {@code xpath}.</p>
 *
 * <p>Para lograr 20 elementos con 16 invocaciones de localizadores, tres de
 * las invocaciones resuelven listas de elementos ({@code findElements}). Así
 * cada localizador se usa dos veces y se practica también el manejo de listas.</p>
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SeleniumLocalizadoresTradicionalesTest {

    private static final int ELEMENTOS_ESPERADOS = 20;

    @DynamicPropertySource
    static void baseDeDatosSelenium(DynamicPropertyRegistry registro) {
        registro.add("spring.datasource.url",
                () -> "jdbc:h2:mem:animeworld-localizadores;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE");
    }

    @LocalServerPort
    private int puerto;

    private WebDriver driver;
    private WebDriverWait espera;

    /** Veces que se invoca cada familia de localizador (debe ser 2 para todas). */
    private final Map<String, Integer> invocaciones = new TreeMap<>();

    /** Elementos web con los que se interactuó, agrupados por familia de localizador. */
    private final Map<String, Integer> elementosPorLocalizador = new TreeMap<>();

    private int elementosInteractuados;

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
        espera = new WebDriverWait(driver, Duration.ofSeconds(25));
        invocaciones.clear();
        elementosPorLocalizador.clear();
        elementosInteractuados = 0;
    }

    @AfterEach
    void cerrarNavegador() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    void interactuaCon20ElementosUsandoDosVecesCadaLocalizadorTradicional() {
        // ---------------------------------------------------------------
        // login.html: 10 elementos
        // ---------------------------------------------------------------
        abrir("/login.html");

        // id (1/2): botón que rellena las credenciales de demostración.
        interactuar("Botón Rellenar demo", By.id("btn-demo"), WebElement::click);

        // name (1/2): el campo de usuario, localizado por su atributo name.
        interactuar("Campo Usuario o correo", By.name("usernameOrEmail"),
                campo -> assertEquals("demo", campo.getAttribute("value")));

        // className (1/2): el contenedor del mensaje de error del formulario.
        interactuar("Mensaje de login", By.className("mensaje-error"),
                mensaje -> assertEquals("alert", mensaje.getAttribute("role")));

        // tagName (1/2): el único formulario de la página.
        interactuar("Formulario de login", By.tagName("form"),
                formulario -> assertEquals("form-login", formulario.getAttribute("id")));

        // tagName (2/2): lista de enlaces; se usan los dos primeros.
        interactuarLista("Dos enlaces del login", By.tagName("a"), 2, enlace -> {
            // El primer enlace es "Saltar al contenido", oculto visualmente: se lee su textContent.
            assertFalse(enlace.getAttribute("textContent").isBlank(), "El enlace debe tener texto");
            assertFalse(enlace.getAttribute("href").isBlank(), "El enlace debe tener href");
        });

        // linkText (1/2): enlace por su texto exacto.
        interactuar("Enlace Regístrate gratis", By.linkText("Regístrate gratis"),
                enlace -> assertTrue(enlace.getAttribute("href").contains("/registro.html")));

        // partialLinkText (1/2): enlace por una parte de su texto.
        interactuar("Enlace Volver al inicio", By.partialLinkText("Volver al inicio"),
                enlace -> assertTrue(enlace.getAttribute("href").contains("/index.html")));

        // cssSelector (1/2): selector compuesto del botón de envío.
        interactuar("Botón Entrar", By.cssSelector("#form-login button[type='submit']"),
                boton -> assertTrue(boton.getText().contains("Entrar")));

        // xpath (1/2): título principal mediante una expresión XPath relativa.
        interactuar("Título de login", By.xpath("//h1[normalize-space()='Iniciar sesión']"),
                titulo -> assertEquals("Iniciar sesión", titulo.getText().trim()));

        // ---------------------------------------------------------------
        // registro.html: 5 elementos
        // ---------------------------------------------------------------
        abrir("/registro.html");

        // id (2/2): campo de contraseña.
        interactuar("Campo contraseña de registro", By.id("reg-password"),
                campo -> escribir(campo, "ClaveSegura123!"));

        // name (2/2): campo del nombre visible.
        interactuar("Campo nombre visible", By.name("nombre"),
                campo -> escribir(campo, "Ana Quispe"));

        // linkText (2/2): enlace para volver al login.
        interactuar("Enlace Inicia sesión", By.linkText("Inicia sesión"),
                enlace -> assertTrue(enlace.getAttribute("href").contains("/login.html")));

        // partialLinkText (2/2): enlace de retorno al inicio.
        interactuar("Enlace Volver al inicio de registro", By.partialLinkText("Volver al inicio"),
                enlace -> assertTrue(enlace.getAttribute("href").contains("/index.html")));

        // xpath (2/2): título principal de la página de registro.
        interactuar("Título de registro", By.xpath("//h1[normalize-space()='Crear cuenta']"),
                titulo -> assertEquals("Crear cuenta", titulo.getText().trim()));

        // ---------------------------------------------------------------
        // index.html: 5 elementos
        // ---------------------------------------------------------------
        abrir("/index.html");

        // className (2/2): lista de enlaces de navegación; se usan tres.
        interactuarLista("Tres enlaces del menú", By.className("nav-link"), 3, enlace -> {
            assertFalse(enlace.getText().isBlank(), "El enlace del menú debe tener texto");
            assertTrue(enlace.getAttribute("href").contains(".html"), "El enlace debe apuntar a una página");
        });

        // cssSelector (2/2): lista de tarjetas de tendencias; se usan dos.
        interactuarLista("Dos tarjetas de tendencias", By.cssSelector("#grid-populares .tarjeta-anime"), 2,
                tarjeta -> assertFalse(tarjeta.getText().isBlank(), "La tarjeta debe mostrar información"));

        // ---------------------------------------------------------------
        // Verificación del objetivo de la actividad
        // ---------------------------------------------------------------
        Map<String, Integer> dosUsosPorLocalizador = new LinkedHashMap<>();
        dosUsosPorLocalizador.put("id", 2);
        dosUsosPorLocalizador.put("name", 2);
        dosUsosPorLocalizador.put("className", 2);
        dosUsosPorLocalizador.put("tagName", 2);
        dosUsosPorLocalizador.put("linkText", 2);
        dosUsosPorLocalizador.put("partialLinkText", 2);
        dosUsosPorLocalizador.put("cssSelector", 2);
        dosUsosPorLocalizador.put("xpath", 2);

        assertEquals(dosUsosPorLocalizador, invocaciones,
                "Cada localizador tradicional debe invocarse exactamente dos veces");
        assertEquals(ELEMENTOS_ESPERADOS, elementosInteractuados,
                "Se deben manejar 20 elementos web");
        assertEquals(ELEMENTOS_ESPERADOS,
                elementosPorLocalizador.values().stream().mapToInt(Integer::intValue).sum());

        System.out.println("Elementos web interactuados: " + elementosInteractuados);
        elementosPorLocalizador.forEach((localizador, cantidad) ->
                System.out.printf("  %-16s %2d elemento(s)%n", localizador, cantidad));
    }

    /**
     * Navega y espera a que la página termine de cargar y de ejecutar sus scripts
     * diferidos, para que los manejadores de eventos ya estén registrados.
     */
    private void abrir(String ruta) {
        driver.get(url(ruta));
        espera.until(d -> "complete".equals(
                ((JavascriptExecutor) d).executeScript("return document.readyState")));
    }

    private void interactuar(String descripcion, By localizador, Consumer<WebElement> accion) {
        WebElement elemento = espera.until(ExpectedConditions.presenceOfElementLocated(localizador));
        accion.accept(elemento);
        registrar(localizador, 1, descripcion);
    }

    private void interactuarLista(String descripcion, By localizador, int cantidad,
                                  Consumer<WebElement> accion) {
        List<WebElement> elementos = espera.until(d -> {
            List<WebElement> encontrados = d.findElements(localizador);
            return encontrados.size() >= cantidad ? encontrados : null;
        });
        for (int i = 0; i < cantidad; i++) {
            accion.accept(elementos.get(i));
        }
        registrar(localizador, cantidad, descripcion);
    }

    private void registrar(By localizador, int cantidadElementos, String descripcion) {
        String familia = familia(localizador);
        invocaciones.merge(familia, 1, Integer::sum);
        elementosPorLocalizador.merge(familia, cantidadElementos, Integer::sum);
        elementosInteractuados += cantidadElementos;
        System.out.printf("OK [%-15s] %s (%d elemento/s)%n", familia, descripcion, cantidadElementos);
    }

    /** Obtiene la familia del localizador a partir de su representación: "By.id: ...". */
    private String familia(By localizador) {
        String texto = localizador.toString();
        return texto.substring(texto.indexOf('.') + 1, texto.indexOf(':'));
    }

    private void escribir(WebElement campo, String valor) {
        campo.clear();
        campo.sendKeys(valor);
        assertEquals(valor, campo.getAttribute("value"));
    }
}
