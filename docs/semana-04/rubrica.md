# Rúbrica — Semana 4: desarrollo de pruebas unitarias con JUnit

Niveles: **Logrado (3)**, **En proceso (2)**, **Inicio (1)**.

| N.º | Criterio | Logrado (3) | En proceso (2) | Inicio (1) | Evidencia | Autoevaluación |
|---|---|---|---|---|---|---|
| 1 | Implementa pruebas unitarias con JUnit | 32 ejecuciones en verde distribuidas en tres clases de prueba | Menos de 20 ejecuciones o alguna clase incompleta | Pruebas que no compilan | `PrestamoServiceTest`, `LibroServiceTest`, `BiblioApplicationTests` | Logrado |
| 2 | Aplica Arrange – Act – Assert | Las pruebas preparan datos con `@BeforeEach`, ejecutan y asertan con mensaje | Algunas pruebas mezclan fases | No sigue la estructura | `PrestamoServiceTest` líneas 30–100 | Logrado |
| 3 | Usa anotaciones JUnit adecuadas | `@Test`, `@Nested`, `@DisplayName`, `@Tag`, `@BeforeEach`, `@AfterEach` y `@ParameterizedTest` | Usa solo `@Test` | No usa anotaciones | `matriz-pruebas-unitarias.md` §2 | Logrado |
| 4 | Selecciona aserciones apropiadas | Combina `assertTrue/False`, `assertAll`, `assertNotNull`, `assertEquals`, `assertNull` | Usa una sola aserción | No verifica resultados | `matriz-pruebas-unitarias.md` §3 | Logrado |
| 5 | Diseña pruebas parametrizadas | Tabla de decisión CP08 con 10 filas y CP-L03/CP-L04 con `@CsvSource` y `@ValueSource` | Solo una parametrizada | No parametriza | `PrestamoServiceTest` CP08, `LibroServiceTest` CP-L03/L04 | Logrado |
| 6 | Conserva y amplía los casos del proyecto base | CP01–CP05 originales intactos y CP06–CP13 agregados | Conserva sin ampliar | Elimina casos | `PrestamoServiceTest` | Logrado |
| 7 | Alinea versiones y dependencias | JUnit Jupiter 6.0.3 gestionado por Boot 4.0.8, sin `junit-jupiter-engine` explícito | Dependencias duplicadas | Versiones incompatibles | `pom.xml` | Logrado |
| 8 | Verifica carga del contexto y cobertura | `contextLoads` en verde, JaCoCo 56/77 líneas y 12/14 ramas | Ejecuta sin revisar cobertura | No ejecuta | `target/site/jacoco/index.html` | Logrado |

## Sustento

- **Criterio 1:** `./mvnw clean test` reporta `Tests run: 32, Failures: 0, Errors: 0, Skipped: 0`.
- **Criterio 2:** `PrestamoServiceTest` conserva comentarios `// Arrange`, `// Act` y `// Assert`; el Arrange se centraliza en `@BeforeEach`.
- **Criterio 3 y 4:** el inventario de anotaciones y aserciones está en `matriz-pruebas-unitarias.md` §2–§3.
- **Criterio 5:** CP08 ejecuta diez combinaciones que cubren R1–R4; CP-L03 valida los tres ids y CP-L04 cuatro ids inválidos.
- **Criterio 6:** los métodos `noDebePrestarSinStock`, `noDebePrestarSiLectorInactivo`, `noDebePrestarSiTieneTresPrestamosActivos`, `debePrestarSiCumpleTodasLasCondiciones` y `debePrestarSiTieneDosPrestamosActivos` coinciden con el zip original.
- **Criterio 7:** `pom.xml` no declara motor JUnit explícito; Surefire 3.5.6 descubre JUnit Platform mediante `spring-boot-starter-webmvc-test`.
- **Criterio 8:** `BiblioApplicationTests` carga el contexto; el reporte JaCoCo muestra `PrestamoService`, `LibroService` y `LibroRepository` al 100 %.
