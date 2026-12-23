# Semana 15 — Ciclo de vida de pruebas con TestNG y DataProvider

| Elemento | Detalle |
|---|---|
| Tema | Anotaciones y aserciones; ciclo de vida de pruebas automatizadas con TestNG; manejo de datos con DataProvider. |
| Indicador de logro | Aplica el ciclo de vida a pruebas automatizadas basado en TestNG para un correcto funcionamiento. |
| Instrumento | [Rúbrica](rubrica.md) |
| Proyecto | AnimeWorld (`main`) |
| Fecha de verificación | 22/12/2026 |

El proyecto vigente es **AnimeWorld** (Spring Boot 4 / Java 21, catálogo de 125 animes, identidad visual oscura). Las ramas históricas `semana-01` a `semana-16` conservan la evidencia original del proyecto Biblio; esta carpeta documenta la evidencia equivalente de AnimeWorld en `main`.

Mantiene una suite TestNG independiente con anotaciones de ciclo de vida, aserciones propias y pruebas guiadas por datos.

## Evidencias en AnimeWorld

- `testing/testng/pom.xml`: TestNG 7.11.0, compilación Java 21 y suite XML.
- `testing/testng/testng.xml` y `testing/testng/src/test/java/.../AnimeWorldApiTestNG.java`.
- Anotaciones: `@BeforeSuite`, `@BeforeClass`, `@BeforeMethod`, `@Test`, `@AfterMethod`, `@AfterClass`, `@AfterSuite`; `@DataProvider(name = "rutasPublicas")` con 6 rutas/códigos HTTP.
- Resultado real del 22/12/2026: `Tests run: 7, Failures: 0, Errors: 0, Skipped: 0 -- in TestSuite`, `BUILD SUCCESS`.

**Instrumento de evaluación:** [Rúbrica](rubrica.md)

## Verificación

Comando: `./mvnw.cmd -f testing/testng/pom.xml test` con AnimeWorld en `http://localhost:8080`. Resultado real: 7 pruebas, 0 fallos.

## Matriz de la semana

| Criterio o caso | Evidencia | Resultado |
|---|---|---|
| Ciclo de vida completo | `@BeforeSuite` … `@AfterSuite` | Verificado |
| Prueba basada en datos | `@DataProvider` con 6 filas de rutas y códigos | 6/6 aprobadas |
| Aserciones TestNG | Código HTTP, cuerpo no vacío y búsqueda «Frieren» | 7/7 aprobadas |
| Reporte | `testing/testng/target/surefire-reports/` | Generado |

## Autoevaluación

- [x] Evidencia identificada y verificable en el repositorio.
- [x] Resultado de ejecución registrado con fecha (22/12/2026).
- [x] Instrumento de evaluación completo.
- [x] Documentación en español.
