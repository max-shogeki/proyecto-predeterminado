# Page Object Model (POM)

## 1. El problema de las pruebas acopladas

Cuando una prueba contiene localizadores, esperas y detalles del DOM, cualquier cambio de la interfaz obliga a editar muchas pruebas:

```java
driver.findElement(By.id("buscar-libro")).sendKeys("Spring");
driver.findElement(By.id("btn-buscar")).click();
WebDriverWait espera = new WebDriverWait(driver, Duration.ofSeconds(10));
espera.until(ExpectedConditions.numberOfElementsToBe(
        By.cssSelector("#tabla-libros tbody tr.fila-libro"), 1));
```

Si el `id` del buscador cambia, si la tabla se renderiza distinto o si aparece un nuevo paso, hay que repetir la corrección en cada prueba. El **Page Object Model** separa dos responsabilidades:

| Responsabilidad | Dónde vive |
|---|---|
| Cómo interactuar con la página (localizadores, esperas, acciones) | Page Object |
| Qué se espera del negocio (aserción y flujo) | Prueba |

## 2. Estructura aplicada

```text
pages/
├── BasePage.java          # WebDriver, WebDriverWait, abrir(), texto(), visible()
├── InicioPage.java        # catálogo, búsqueda, filtro, modal, préstamo
└── LaboratorioPage.java   # hover, doble clic, arrastre, alerta, Select, esperas
```

### `BasePage`

```java
public abstract class BasePage {
    protected final WebDriver driver;
    protected final WebDriverWait wait;
    private final String urlBase;

    protected BasePage(WebDriver driver, String urlBase) {
        this.driver = driver;
        this.urlBase = urlBase;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    protected void abrir(String ruta) { driver.get(urlBase + ruta); }

    protected WebElement visible(By localizador) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(localizador));
    }
}
```

Ventajas:

- Una sola configuración de espera.
- Métodos comunes (`abrir`, `texto`, `elementos`, `estaVisible`).
- Las páginas concretas no repiten `driver.get(...)` ni `WebDriverWait`.

### `InicioPage`

Los localizadores son **privados** y las acciones públicas expresan intenciones:

```java
private static final By BUSCADOR = By.id("buscar-libro");
private static final By FILAS = By.cssSelector("#tabla-libros tbody tr.fila-libro");

public InicioPage buscar(String texto) {
    WebElement campo = driver.findElement(BUSCADOR);
    campo.clear();
    campo.sendKeys(texto);
    wait.until(d -> texto.equals(d.findElement(BUSCADOR).getDomProperty("value")));
    return this;
}

public List<String> titulos() {
    conseguirFilas();
    return elementos(FILAS).stream()
            .map(fila -> fila.findElement(By.className("titulo-libro")).getText())
            .toList();
}

public InicioPage evaluarPrestamo(String idEstudiante, int stock, int prestamosActivos) {
    new Select(driver.findElement(ESTUDIANTE)).selectByValue(idEstudiante);
    // ... escribir stock y préstamos ...
    driver.findElement(BOTON_EVALUAR).click();
    wait.until(d -> {
        String valor = d.findElement(RESULTADO).getText();
        return valor.contains("AUTORIZADO") || valor.contains("DENEGADO") ? valor : null;
    });
    return this;
}
```

La prueba queda legible:

```java
inicio.abrir().evaluarPrestamo("1", 2, 0);
assertEquals("✅ Préstamo AUTORIZADO", inicio.resultadoPrestamo());
```

## 3. Principios de diseño

| Principio | Aplicación en Biblio |
|---|---|
| Una clase por página o componente relevante | `InicioPage`, `LaboratorioPage` |
| Localizadores privados | Las pruebas no conocen ningún `By` |
| Métodos con lenguaje de negocio | `buscar`, `evaluarPrestamo`, `abrirDetalle`, `contarHasta` |
| Esperas dentro del Page Object | El test nunca crea `WebDriverWait` |
| Retorno de datos, no de `WebElement` | `titulos()` devuelve `List<String>` |
| Sin aserciones en el Page Object | Las aserciones viven en la prueba |
| Navegación explícita | `abrir()` y `abrirDetalle()` devuelven la página |
| Sin estado compartido | Cada prueba crea sus Page Objects con su driver |

## 4. Page Factory y `@FindBy`

Selenium ofrece `PageFactory` con anotaciones:

```java
public class InicioPage {
    @FindBy(id = "buscar-libro")
    private WebElement buscador;

    public InicioPage(WebDriver driver) {
        PageFactory.initElements(driver, this);
    }
}
```

Es una alternativa válida, pero en este proyecto se usan localizadores `By` porque:

- Funcionan igual con esperas explícitas y localizadores relativos.
- Evitan problemas de `StaleElementReferenceException` por elementos “cacheables”.
- Hacen explícito cuándo se vuelve a buscar el elemento.

## 5. Cuándo un Page Object es demasiado grande

Si una página tiene muchas secciones, conviene dividirla en **componentes**:

```text
InicioPage
├── CatalogoComponent
├── PrestamoComponent
└── ModalDetalleComponent
```

En Biblio, `InicioPage` agrupa catálogo y préstamo porque comparten la misma página y pocas operaciones; si creciera, se separaría en componentes con el mismo patrón.

## 6. Antipatrones

| Antipatrón | Problema | Corrección |
|---|---|---|
| “God page” con toda la aplicación | Difícil de mantener | Una clase por página o componente |
| Exponer `WebElement` al test | El test vuelve a acoplarse al DOM | Devolver datos o la misma página |
| Poner aserciones en el Page Object | Mezcla responsabilidades | Aserciones solo en la prueba |
| Repetir `Thread.sleep` en cada método | Lentitud y fragilidad | Esperas explícitas en el Page Object |
| Localizadores duplicados | Cambios en varios sitios | Constantes privadas |
| Navegar dentro de un getter | Efectos secundarios inesperados | Métodos de acción explícitos (`abrir`, `irA...`) |

## 7. Resultados y aprendizajes

- 15 pruebas nuevas usan exclusivamente Page Objects; ninguna contiene un `By`.
- Los cambios de localizadores quedan aislados en una clase.
- Las esperas se concentran en `BasePage` y en los métodos de acción.
- Los métodos devuelven datos (`List<String>`, `String`, `boolean`) o la misma página para encadenar.
- La legibilidad mejora: la prueba describe el flujo del usuario, no la estructura del HTML.

## 8. Solución de problemas

| Síntoma | Causa probable | Solución |
|---|---|---|
| `NullPointerException` en un Page Object | Se usó antes de inicializarlo | Crear la página en `@BeforeEach` con el driver activo |
| `StaleElementReferenceException` | Se guardó un `WebElement` como campo | Guardar el `By` y buscar en cada método |
| La prueba falla solo al cambiar el orden | Estado compartido entre métodos | Crear páginas por prueba y abrir la URL al inicio |
| El Page Object tiene aserciones | Mezcla de responsabilidades | Mover las aserciones a la prueba |
| Cambió un `id` y fallan todas las pruebas | Localizadores dispersos | Centralizar en constantes del Page Object |
