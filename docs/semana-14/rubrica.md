# Rúbrica — Semana 14: Page Object Model

Niveles: **Logrado (3)**, **En proceso (2)**, **Inicio (1)**.

| N.º | Criterio | Logrado (3) | En proceso (2) | Inicio (1) | Evidencia | Autoevaluación |
|---|---|---|---|---|---|---|
| 1 | Separa responsabilidades | Los localizadores y esperas están en Page Objects; las aserciones en las pruebas | Hay alguna mezcla | Todo está en la prueba | `pages/` y `PageObjectModelTest` | Logrado |
| 2 | Modela las páginas | Una clase por página con métodos de negocio | Una clase genérica para todo | No modela | `InicioPage`, `LaboratorioPage` | Logrado |
| 3 | Encapsula localizadores | Todos son privados y con nombre significativo | Algunos públicos | Localizadores dispersos | Constantes `private static final By` | Logrado |
| 4 | Encapsula esperas | Las esperas viven en `BasePage` o en métodos de acción | Esperas duplicadas | Usa pausas fijas | `BasePage`, `InicioPage`, `LaboratorioPage` | Logrado |
| 5 | Reutiliza una base | `BasePage` concentra driver, espera y utilidades | Reutilización parcial | Cada página repite todo | `BasePage` | Logrado |
| 6 | Devuelve datos, no elementos | Métodos devuelven `String`, `List<String>`, `boolean` o la misma página | Devuelve `WebElement` en algunos casos | Expone el DOM al test | Firmas de los métodos | Logrado |
| 7 | Pruebas legibles | Las pruebas se leen como flujos de usuario | Legibles con detalles técnicos | Repiten localizadores | `PageObjectModelTest` | Logrado |
| 8 | Ejecuta y documenta | Suite en verde y matriz de Page Objects | Fallos aislados | No documenta | 112 pruebas, `docs/semana-14/` | Logrado |

## Sustento

- **Criterio 1:** ninguna prueba de `PageObjectModelTest` contiene un `By` ni un `WebDriverWait`.
- **Criterio 2:** `InicioPage` cubre catálogo y préstamo; `LaboratorioPage` cubre interacciones y esperas.
- **Criterio 3:** todos los localizadores son `private static final By`.
- **Criterio 4:** las esperas están en `abrir`, `buscar`, `evaluarPrestamo`, `abrirDetalle`, `contarHasta`, etc.
- **Criterio 5:** `BasePage` centraliza el driver, la espera y los métodos `abrir`, `texto`, `elementos`, `estaVisible`.
- **Criterio 6:** los métodos devuelven datos o `this`; no se exponen `WebElement`.
- **Criterio 7:** `inicio.abrir().evaluarPrestamo("1", 2, 0)` y `laboratorio.contarHasta(3)` describen la intención.
- **Criterio 8:** `mvnw test` reporta **112 pruebas, 0 fallos**.
