package pe.edu.iesptecnojuliaca.biblio.selenium.support;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Locale;

/**
 * Semana 8 — Fábrica de WebDrivers.
 * Selenium Manager (incluido en Selenium 4.6+) resuelve automáticamente el driver
 * del navegador, por lo que no es necesario descargar chromedriver/msedgedriver a mano.
 */
public final class DriverFactory {

    private static final int ANCHO = 1366;
    private static final int ALTO = 900;

    private DriverFactory() {
    }

    /**
     * Crea un WebDriver para el navegador indicado: chrome, edge o firefox.
     */
    public static WebDriver crear(String navegador) {
        String nombre = (navegador == null ? "chrome" : navegador).toLowerCase(Locale.ROOT);
        WebDriver driver = switch (nombre) {
            case "chrome" -> new ChromeDriver(opcionesChrome());
            case "edge" -> new EdgeDriver(opcionesEdge());
            case "firefox" -> new FirefoxDriver(opcionesFirefox());
            default -> throw new IllegalArgumentException(
                    "Navegador no soportado: " + navegador + ". Use chrome, edge o firefox.");
        };
        configurarTiempos(driver);
        return driver;
    }

    public static ChromeOptions opcionesChrome() {
        ChromeOptions opciones = new ChromeOptions();
        opciones.addArguments(
                "--headless=new",
                "--disable-gpu",
                "--no-sandbox",
                "--disable-dev-shm-usage",
                "--window-size=" + ANCHO + "," + ALTO,
                "--log-level=3",
                "--disable-notifications");
        return opciones;
    }

    public static EdgeOptions opcionesEdge() {
        EdgeOptions opciones = new EdgeOptions();
        opciones.addArguments(
                "--headless=new",
                "--disable-gpu",
                "--no-sandbox",
                "--disable-dev-shm-usage",
                "--window-size=" + ANCHO + "," + ALTO,
                "--log-level=3",
                "--disable-notifications");
        return opciones;
    }

    public static FirefoxOptions opcionesFirefox() {
        FirefoxOptions opciones = new FirefoxOptions();
        opciones.addArguments("-headless");
        opciones.addPreference("layout.css.devPixelsPerPx", "1.0");
        return opciones;
    }

    private static void configurarTiempos(WebDriver driver) {
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(20));
        driver.manage().window().setSize(new org.openqa.selenium.Dimension(ANCHO, ALTO));
    }

    /**
     * Comprueba si el navegador está instalado en las rutas habituales de Windows,
     * Linux o macOS. Permite omitir pruebas cross-browser en equipos sin el navegador.
     */
    public static boolean estaDisponible(String navegador) {
        String nombre = navegador.toLowerCase(Locale.ROOT);
        List<String> rutas = switch (nombre) {
            case "chrome" -> List.of(
                    valorEnv("CHROME_BIN"),
                    "C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe",
                    "C:\\Program Files (x86)\\Google\\Chrome\\Application\\chrome.exe",
                    "/usr/bin/google-chrome",
                    "/usr/bin/google-chrome-stable",
                    "/usr/bin/chromium",
                    "/usr/bin/chromium-browser",
                    "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome"
            );
            case "edge" -> List.of(
                    valorEnv("EDGE_BIN"),
                    "C:\\Program Files\\Microsoft\\Edge\\Application\\msedge.exe",
                    "C:\\Program Files (x86)\\Microsoft\\Edge\\Application\\msedge.exe",
                    "/usr/bin/microsoft-edge",
                    "/usr/bin/microsoft-edge-stable",
                    "/Applications/Microsoft Edge.app/Contents/MacOS/Microsoft Edge"
            );
            case "firefox" -> List.of(
                    valorEnv("FIREFOX_BIN"),
                    "C:\\Program Files\\Mozilla Firefox\\firefox.exe",
                    "C:\\Program Files (x86)\\Mozilla Firefox\\firefox.exe",
                    "/usr/bin/firefox",
                    "/Applications/Firefox.app/Contents/MacOS/firefox"
            );
            default -> List.of();
        };
        return rutas.stream()
                .filter(ruta -> ruta != null && !ruta.isBlank())
                .map(Path::of)
                .anyMatch(Files::exists);
    }

    private static String valorEnv(String nombre) {
        String valor = System.getenv(nombre);
        return valor == null ? "" : valor;
    }
}
