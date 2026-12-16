# Rúbrica — Semana 15: ciclo de vida de pruebas con TestNG

Niveles: **Logrado (3)**, **En proceso (2)**, **Inicio (1)**.

| N.º | Criterio | Logrado (3) | En proceso (2) | Inicio (1) | Evidencia | Autoevaluación |
|---|---|---|---|---|---|---|
| 1 | Configura TestNG | Integra la dependencia y una suite `testng.xml` ejecutable | Solo agrega la dependencia | No configura TestNG | `pom.xml`, `testng.xml` | Logrado |
| 2 | Aplica el ciclo de vida | Usa `@BeforeSuite`, `@BeforeClass`, `@BeforeMethod` y sus `@After` con orden verificado | Usa solo `@BeforeMethod`/`@AfterMethod` | No distingue niveles | `CicloVidaTestNG`, CP-S15-01 | Logrado |
| 3 | Garantiza aislamiento | Navegador nuevo por invocación y cierre en `@AfterMethod` con `alwaysRun` | Cierra a veces | Reutiliza el navegador entre pruebas | 11 aperturas = 11 cierres | Logrado |
| 4 | Maneja datos con `DataProvider` | Cinco filas ligadas a la regla de negocio, cada una como invocación independiente | Un `DataProvider` con datos triviales | No usa `DataProvider` | `prestamos()` | Logrado |
| 5 | Agrupa y ordena | Usa `groups`, `priority` y `dependsOnMethods` con criterio | Usa uno de los tres | No agrupa | Anotaciones de `@Test` | Logrado |
| 6 | Controla fallos esperados y tiempos | `expectedExceptions` y `timeOut` verificados | Usa uno de los dos | No los usa | `elementoInexistente`, `buscarSinResultados` | Logrado |
| 7 | Reporta resultados | Listener propio y reportes en `target/testng-output` | Solo reporte por defecto | No genera reportes | `ResumenListener` | Logrado |
| 8 | Ejecuta y documenta | Suite en verde desde un solo comando y documentación completa | Ejecuta con advertencias | No documenta | 11/11 TestNG, 113 JUnit, `docs/semana-15/` | Logrado |

## Sustento

- **Criterio 1:** TestNG 7.10.2 en `pom.xml`; `testng.xml` con tres grupos; el launcher de JUnit Platform queda alineado en 6.0.3.
- **Criterio 2:** `TestNGSelfTest` comprueba el orden `BeforeSuite → BeforeClass → BeforeMethod × 11 → AfterMethod × 11 → AfterClass → AfterSuite`.
- **Criterio 3:** cada invocación crea su propio `ChromeDriver`; el conteo de aperturas y cierres coincide en 11.
- **Criterio 4:** el `DataProvider` cubre caso base, límite inferior, lector inactivo, sin stock y límite alcanzado.
- **Criterio 5:** `buscarLibro` depende de `catalogoMuestraTresLibros`; `priority` ordena los seis métodos; los grupos permiten ejecución selectiva.
- **Criterio 6:** `expectedExceptions` valida `NoSuchElementException`; `timeOut` de 15 s protege la búsqueda sin resultados.
- **Criterio 7:** `ResumenListener` cuenta 11 aprobadas, 0 fallidas y 0 omitidas; los reportes HTML/XML se escriben en `target/testng-output`.
- **Criterio 8:** `./mvnw test` reporta **113 pruebas JUnit** y **11 invocaciones TestNG**, sin fallos.
