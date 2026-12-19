# Semana 15 — Ciclo de vida de pruebas automatizadas con TestNG

| Elemento | Detalle |
|---|---|
| Tema | Ciclo de vida de pruebas automatizadas con TestNG; manejo de datos con `DataProvider`; estrategias de aislamiento |
| Indicador de logro | Aplica el ciclo de vida de pruebas automatizadas basado en TestNG para un correcto funcionamiento |
| Instrumento | Rúbrica |

## Evidencias

1. **Dependencia TestNG 7.10.2** en [`pom.xml`](../../pom.xml), con el launcher de JUnit Platform alineado para que Surefire siga ejecutando la suite JUnit.
2. **Suite declarativa** [`src/test/resources/testng.xml`](../../src/test/resources/testng.xml) con los grupos `humo`, `regresion` y `datos`.
3. **`CicloVidaTestNG`** (`src/test/java/.../selenium/testng/CicloVidaTestNG.java`): 6 métodos con `DataProvider` (5 filas) e `invocationCount = 2`, que suman 11 invocaciones.
4. **`ResumenListener`**: `ITestListener` que cuenta aprobadas, fallidas y omitidas.
5. **`TestNGSelfTest`**: prueba JUnit que inicia el contexto de Spring, publica `biblio.baseUrl` y ejecuta la suite TestNG verificando el ciclo de vida.
6. [Guía del ciclo de vida en TestNG](ciclo-vida-testng.md).
7. [Matriz de anotaciones](matriz-anotaciones.md) y [rúbrica](rubrica.md).
8. Capa de interfaz 15 registrada en [evolución de capas](../interfaz/capas.md): fondo con degradado, profundidad de cabecera y contraste de etiquetas.

## Anotaciones utilizadas

| Anotación | Método | Efecto observado |
|---|---|---|
| `@BeforeSuite` | `antesDeLaSuite()` | Primera marca del ciclo, una sola vez |
| `@BeforeClass` | `antesDeLaClase()` | Se ejecuta antes del primer método de la clase |
| `@BeforeMethod` | `abrirNavegador()` | Abre un navegador nuevo antes de **cada** invocación |
| `@AfterMethod` | `cerrarNavegador()` | Cierra el navegador después de cada invocación |
| `@AfterClass` | `despuesDeLaClase()` | Se ejecuta al terminar la clase |
| `@AfterSuite` | `despuesDeLaSuite()` | Última marca del ciclo |
| `@DataProvider` | `prestamos()` | Cinco combinaciones de préstamo |
| `@Test(groups, priority, dependsOnMethods, timeOut, expectedExceptions, invocationCount)` | 6 métodos | Orden, dependencias, grupos y repeticiones |

## Casos de prueba

| Caso | Escenario | Verificación |
|---|---|---|
| CP-S15-01 | Ejecución completa de la suite | 11 invocaciones aprobadas, 0 fallos, ciclo de vida ordenado |

### Invocaciones de la suite TestNG

| Método | Invocaciones | Grupo |
|---|---|---|
| `catalogoMuestraTresLibros` | 1 | `humo` |
| `buscarLibro` | 1 | `humo` (depende del catálogo) |
| `buscarSinResultados` | 1 | `regresion` |
| `evaluarPrestamo` | 5 (`DataProvider`) | `datos`, `regresion` |
| `elementoInexistente` | 1 | `humo` (`expectedExceptions`) |
| `modalSeAbreYCierra` | 2 (`invocationCount`) | `humo` |
| **Total** | **11** | |

## Resultados verificados

```text
TestNG: Total tests run: 11, Passes: 11, Failures: 0, Skips: 0
JUnit : Tests run: 113, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

| Grupo | Pruebas | Resultado |
|---|---|---|
| Semanas 3–4 (unitarias) | 32 | Correctas |
| Semana 8 (WebDriver) | 5 | Correctas |
| Semana 9 (localizadores y elementos) | 19 | Correctas |
| Semana 10 (interacciones DOM) | 10 | Correctas |
| Semana 11 (relativos y Select) | 12 | Correctas |
| Semana 12 (esperas) | 9 | Correctas |
| Semana 13 (excepciones) | 10 | Correctas |
| Semana 14 (POM) | 15 | Correctas |
| Semana 15 (puente JUnit → TestNG) | 1 | Correcta |
| **Total JUnit** | **113** | **0 fallos** |
| Suite TestNG (invocaciones) | 11 | **0 fallos** |

## Cómo ejecutar

```bash
./mvnw test -Dtest=TestNGSelfTest   # ejecuta testng.xml desde JUnit
./mvnw test                         # suite completa (JUnit + TestNG)
```

Los reportes de TestNG se generan en `target/testng-output/` (`index.html`, `emailable-report.html`, `testng-results.xml`).

> **Nota de configuración:** cuando TestNG y JUnit Platform conviven en el classpath, Surefire debe usar el proveedor `surefire-junit-platform`. El `pom.xml` declara además `junit-platform-launcher` sin versión (gestionado por Spring Boot 4.0.8, 6.0.3) para que el launcher coincida con el motor Jupiter y la suite JUnit no falle en la fase de descubrimiento.
