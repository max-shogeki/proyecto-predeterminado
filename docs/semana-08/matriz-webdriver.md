# Matriz de pruebas con Selenium WebDriver — Semana 8

Trazabilidad de la instalación, configuración del driver, ciclo de vida y ejecución cross-browser.

## 1. Configuración técnica

| Elemento | Implementación | Verificación |
|---|---|---|
| Dependencia | `selenium-java` con versión gestionada por Boot 4.0.8 (4.37.0), scope `test` | `pom.xml` |
| Resolución de driver | Selenium Manager automático | `DriverFactory` javadoc |
| Navegadores soportados | Chrome, Edge y Firefox | `DriverFactory.crear` |
| Modo headless | `--headless=new` (Chrome/Edge), `-headless` (Firefox) | `opcionesChrome/Edge/Firefox` |
| Ventana | 1366 × 900 | `DriverFactory.ANCHO/ALTO` |
| Tiempos | `pageLoadTimeout` 30 s, `scriptTimeout` 20 s | `configurarTiempos` |
| Disponibilidad | Rutas Windows/Linux/macOS y variables `CHROME_BIN`, `EDGE_BIN`, `FIREFOX_BIN` | `estaDisponible` |
| Servidor de prueba | `@SpringBootTest(RANDOM_PORT)` + `@LocalServerPort` | `BaseSeleniumTest`, `CrossBrowserTest` |
| Ciclo de vida | `@BeforeEach` abre y navega; `@AfterEach` cierra con `driver.quit()` | `BaseSeleniumTest` |

## 2. Casos de prueba

| Caso | Clase | Navegador(es) | Acción | Verificación | Ejecuciones |
|---|---|---|---|---|---|
| CP-S08-01 | `DriverSmokeTest` | Chrome headless | Abrir `/` | Título `Biblio TAPF — Biblioteca Virtual`; `#titulo-principal` y `#seccion-catalogo` visibles | 1 |
| CP-S08-02 | `DriverSmokeTest` | Chrome headless | Esperar filas `.fila-libro` | 3 libros; primer título `Java desde cero` | 1 |
| CP-S08-03 | `DriverSmokeTest` | Chrome headless | Consultar capacidades | `browserName` es Chrome o Edge | 1 |
| CP-S08-04 | `CrossBrowserTest` | Chrome y Edge | Abrir `/` en cada navegador | Título correcto, nombre de navegador reportado (`chrome` / `microsoftedge`), 3 filas y `#btn-evaluar` visible | 2 |
| Suite previa | Pruebas unitarias de semanas 3–4 | — | Ejecución acumulada | 32 pruebas sin regresiones | 32 |
| | | | | **Total** | **37** |

> `CP-S08-04` es una `@ParameterizedTest` con `@ValueSource(strings = {"chrome", "edge"})`; si un navegador no está instalado, `Assumptions.assumeTrue` omite la ejecución en lugar de fallar.

## 3. Resultados de la ejecución

| Grupo | Pruebas | Resultado |
|---|---|---|
| Unitarias (semanas 3–4) | 32 | Correctas |
| Selenium WebDriver — humo | 3 | Correctas (Chrome 159 headless) |
| Selenium WebDriver — cross browser | 2 | Correctas (Chrome y Edge headless) |
| **Total** | **37** | **0 fallos, 0 errores, 0 omitidas** |

## 4. Hallazgos y tratamiento

| Hallazgo | Causa | Decisión |
|---|---|---|
| Advertencia de Selenium sobre implementación CDP | La versión de Chrome supera la mapeada por Selenium 4.37 | No afecta: no se usan APIs de DevTools; se documenta en la guía |
| Posible ausencia de Firefox/Edge en otros equipos | Depende del entorno del estudiante | Se usa `estaDisponible` + `Assumptions` y se documenta en solución de problemas |
| Riesgo de procesos huérfanos | Navegador no cerrado | `driver.quit()` en `@AfterEach` de la base |

## 5. Criterios de aceptación

- Un solo `DriverFactory` centraliza la creación de drivers y opciones.
- Cada prueba abre y cierra su navegador; el servidor usa puerto aleatorio.
- La misma prueba se ejecuta en al menos dos navegadores.
- La capa de interfaz 08 no modificó selectores ni textos verificados.
