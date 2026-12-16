# Selenium WebDriver — instalación, configuración y cross browser

## 1. ¿Qué es Selenium WebDriver?

Selenium WebDriver es la API de automatización de navegadores de Selenium. Permite programar en Java (u otros lenguajes) la apertura del navegador, la navegación, la búsqueda de elementos, las interacciones y las validaciones. A diferencia de Selenium IDE, WebDriver se integra con JUnit/TestNG, Maven y patrones de diseño como Page Object Model.

## 2. Instalación y configuración

### Dependencia Maven

```xml
<dependency>
    <groupId>org.seleniumhq.selenium</groupId>
    <artifactId>selenium-java</artifactId>
    <scope>test</scope>
</dependency>
```

Spring Boot 4.0.8 gestiona la versión **4.37.0**. No se declara versión explícita para mantener la coherencia con el BOM.

### Driver del navegador

Desde Selenium 4.6, **Selenium Manager** detecta el navegador instalado, descarga el driver compatible y configura la ruta automáticamente. No es necesario descargar `chromedriver` ni `msedgedriver` manualmente.

Si el equipo no tiene acceso a Internet en la primera ejecución, se puede instalar el driver manualmente y definir la ruta con `webdriver.chrome.driver` o `webdriver.edge.driver`.

## 3. DriverFactory

`DriverFactory` centraliza la creación de drivers:

```java
public static WebDriver crear(String navegador) {
    return switch (navegador.toLowerCase()) {
        case "chrome" -> new ChromeDriver(opcionesChrome());
        case "edge" -> new EdgeDriver(opcionesEdge());
        case "firefox" -> new FirefoxDriver(opcionesFirefox());
        default -> throw new IllegalArgumentException("Navegador no soportado: " + navegador);
    };
}
```

Opciones de Chrome/Edge:

- `--headless=new`: ejecuta sin interfaz gráfica (apto para terminal y CI).
- `--window-size=1366,900`: tamaño determinista para pruebas.
- `--no-sandbox`, `--disable-dev-shm-usage`: compatibilidad con contenedores Linux.
- `--disable-gpu`, `--disable-notifications`: evitan efectos externos.

También configura `pageLoadTimeout` (30 s), `scriptTimeout` (20 s) y el tamaño de ventana.

### Detección de navegadores instalados

`DriverFactory.estaDisponible("chrome" | "edge" | "firefox")` revisa rutas habituales en Windows, Linux y macOS (y variables `CHROME_BIN`, `EDGE_BIN`, `FIREFOX_BIN`). Así, una prueba cross-browser puede **omiterse** en un equipo sin ese navegador en lugar de fallar.

## 4. BaseSeleniumTest

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public abstract class BaseSeleniumTest {
    @LocalServerPort protected int puerto;
    protected WebDriver driver;

    protected String urlBase() { return "http://localhost:" + puerto; }

    @BeforeEach
    void abrirNavegador() {
        driver = DriverFactory.crear(navegador());
        driver.get(urlBase() + "/");
    }

    @AfterEach
    void cerrarNavegador() {
        if (driver != null) driver.quit();
    }
}
```

- **Puerto aleatorio:** evita conflictos con una aplicación ya levantada en 8080.
- **Contexto compartido:** Spring reutiliza el contexto entre clases con la misma configuración.
- **Ciclo de vida por prueba:** cada prueba abre y cierra su propio navegador, garantizando aislamiento.

## 5. Pruebas implementadas

### DriverSmokeTest (Chrome headless)

| Caso | Verificación |
|---|---|
| CP-S08-01 | El título de la página es `Biblio TAPF — Biblioteca Virtual`; la cabecera y la sección de catálogo están visibles |
| CP-S08-02 | La tabla se carga desde `/libros`; hay 3 filas y el primer título es `Java desde cero` |
| CP-S08-03 | `getCapabilities().getBrowserName()` corresponde al navegador en ejecución |

### CrossBrowserTest (Chrome y Edge)

| Caso | Verificación |
|---|---|
| CP-S08-04 | La misma prueba se ejecuta en Chrome y Edge: título correcto, 3 libros visibles y botón de evaluación presente |

`@ParameterizedTest` con `@ValueSource(strings = {"chrome", "edge"})` ejecuta la prueba una vez por navegador. `Assumptions.assumeTrue(...)` omite el caso cuando el navegador no está instalado.

## 6. Resultados

```text
Tests run: 37, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

- Chrome 159.0.8154.59 (headless) y Edge 158.0.4370.61 (headless).
- Advertencia esperada: Selenium no encuentra una implementación CDP para la versión exacta del navegador. **No afecta** a las pruebas, porque no se usan APIs de Chrome DevTools; solo se utiliza WebDriver estándar.

## 7. Buenas prácticas aplicadas

- Reutilización de opciones de navegador mediante `DriverFactory`.
- Headless por defecto para ejecución reproducible en terminal/CI.
- Cierre del driver en `@AfterEach` para evitar procesos huérfanos.
- Uso de puerto aleatorio en las pruebas.
- Omitir (no fallar) pruebas cross-browser cuando falta un navegador.
- Localizadores por `id` y CSS estables, definidos en la interfaz.

## 8. Solución de problemas

| Síntoma | Causa / solución |
|---|---|
| `SessionNotCreatedException` | Navegador y driver incompatibles; actualizar navegador o dejar que Selenium Manager lo resuelva con conexión a Internet |
| `WebDriverException: cannot find Chrome binary` | Chrome no está instalado o no está en una ruta estándar; definir `CHROME_BIN` |
| Las pruebas se omiten (`Skipped`) | El navegador no fue detectado por `DriverFactory.estaDisponible`; verificar la ruta |
| `Unable to find CDP implementation` | Advertencia; solo importa si se usan APIs de DevTools. Las pruebas estándar funcionan |
| Procesos de Chrome quedan abiertos | Asegurar `driver.quit()` en `@AfterEach`; evitar cerrar la JVM abruptamente |
