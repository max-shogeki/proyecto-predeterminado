# Semana 04 — Pruebas unitarias con JUnit 5

| Elemento | Detalle |
|---|---|
| Tema | Pruebas unitarias (Arrange, Act, Assert); frameworks de pruebas unitarias; JUnit, anotaciones y aserciones. |
| Indicador de logro | Implementa pruebas unitarias usando el framework JUnit. |
| Instrumento | [Rúbrica](rubrica.md) |
| Proyecto | AnimeWorld (`main`) |
| Fecha de verificación | 22/12/2026 |

El proyecto vigente es **AnimeWorld** (Spring Boot 4 / Java 21, catálogo de 125 animes, identidad visual oscura). Las ramas históricas `semana-01` a `semana-16` conservan la evidencia original del proyecto Biblio; esta carpeta documenta la evidencia equivalente de AnimeWorld en `main`.

Implementa la suite JUnit 5 completa del proyecto con estructura Arrange-Act-Assert, aserciones, pruebas parametrizadas y ciclo de vida.

## Evidencias en AnimeWorld

- `JikanServiceTest` (5) y `ListaServiceTest` (8): pruebas unitarias con JUnit 5/Jupiter, `@Test`, `@BeforeEach`, `@ParameterizedTest`, `@CsvSource` y Mockito.
- `AnimeWorldApiIntegrationTest` (17), `SeguridadIntegrationTest` (7) y `BaseDatosIntegrationTest` (8): `@SpringBootTest`, MockMvc, `@Transactional` y aserciones.
- `NavegadoresSeleniumTest`: `@ParameterizedTest` con `@ValueSource(strings = {"chrome", "edge"})`.
- Resultado real del 22/12/2026: 56 pruebas en 10 clases, 0 fallos, 0 errores, 0 omitidas; `BUILD SUCCESS`.

**Instrumento de evaluación:** [Rúbrica](rubrica.md)

## Verificación

Comando: `./mvnw.cmd clean test`. Reporte Surefire en `target/surefire-reports/`.

## Matriz de la semana

| Criterio o caso | Evidencia | Resultado |
|---|---|---|
| Unidad: `JikanServiceTest` (5) y `ListaServiceTest` (8) | `src/test/java/.../service/` | 13 pruebas, 0 fallos |
| Integración API y seguridad (24) | `AnimeWorldApiIntegrationTest`, `SeguridadIntegrationTest` | 24 pruebas, 0 fallos |
| Base de datos (8) | `BaseDatosIntegrationTest` | 8 pruebas, 0 fallos |
| Interfaz Selenium (10) | UI, POM, técnicas avanzadas y navegadores | 10 pruebas, 0 fallos |
| Total | Surefire | 56 pruebas, 0 fallos |

## Autoevaluación

- [x] Evidencia identificada y verificable en el repositorio.
- [x] Resultado de ejecución registrado con fecha (22/12/2026).
- [x] Instrumento de evaluación completo.
- [x] Documentación en español.
