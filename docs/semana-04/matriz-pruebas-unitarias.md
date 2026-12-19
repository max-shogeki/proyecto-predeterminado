# Matriz de pruebas unitarias — Semana 4

Inventario de las 32 ejecuciones JUnit de la semana, anotaciones empleadas y trazabilidad con el diseño de la [semana 2](../semana-02/matriz-casos-prueba.md) y la [semana 3](../semana-03/matriz-caja-blanca.md).

## 1. Inventario de pruebas

| Clase / grupo | Caso | Método | Entrada | Esperado | Ejecuciones |
|---|---|---|---|---|---|
| `PrestamoServiceTest` › `PuedePrestar` | CP01 | `noDebePrestarSinStock` | `(0, true, 0)` | `false` | 1 |
| | CP02 | `noDebePrestarSiLectorInactivo` | `(1, false, 0)` | `false` | 1 |
| | CP03 | `noDebePrestarSiTieneTresPrestamosActivos` | `(1, true, 3)` | `false` | 1 |
| | CP04 | `debePrestarSiCumpleTodasLasCondiciones` | `(1, true, 0)` | `true` | 1 |
| | CP05 | `debePrestarSiTieneDosPrestamosActivos` | `(1, true, 2)` | `true` | 1 |
| | CP06 | `debePrestarCasoNominal` | `(5, true, 1)` | `true` | 1 |
| | CP07 | `condicionesInvalidasDevuelvenFalse` | `(-1, true, 0)` y `(1, true, 4)` | `false` en ambas | 1 (`assertAll`) |
| | CP08 | `tablaDeDecision` | 10 filas `@CsvSource` | `true`/`false` | 10 |
| `PrestamoServiceTest` › `EvaluarPrestamoPorId` | CP09 | `autorizaEstudianteActivo` | `(1L, 2, 1)` | `true` | 1 |
| | CP10 | `deniegaEstudianteInactivo` | `(2L, 1, 0)` | `false` | 1 |
| | CP11 | `deniegaSinStock` | `(3L, 0, 0)` | `false` | 1 |
| | CP12 | `deniegaLimiteDePrestamos` | `(3L, 1, 3)` | `false` | 1 |
| | CP13 | `deniegaEstudianteInexistente` | `(99L, 1, 0)` | `false` | 1 |
| `LibroServiceTest` | CP-L01 | `obtenerLibroPorId` | `2` | `"Spring Boot básico"` | 1 |
| | CP-L02 | `listarLibrosDevuelveCatalogoCompleto` | — | 3 libros en orden | 1 |
| | CP-L03 | `obtenerLibroPorIdValido` | ids `1, 2, 3` | título correspondiente | 3 |
| | CP-L04 | `obtenerLibroInexistenteDevuelveNull` | ids `0, -1, 4, 99` | `null` | 4 |
| `BiblioApplicationTests` | CTX-01 | `contextLoads` | — | contexto Spring cargado | 1 |
| **Total** | | | | | **32** |

> `@Nested` agrupa `PuedePrestar` y `EvaluarPrestamoPorId`; el total de ejecuciones se obtiene de `@ParameterizedTest` (10 + 3 + 4) y de las pruebas simples.

## 2. Anotaciones JUnit utilizadas

| Anotación | Ámbito | Uso en el proyecto |
|---|---|---|
| `@Test` | Método | Marca cada caso unitario |
| `@DisplayName` | Clase / método | Nombre legible en reportes y en el IDE |
| `@Nested` | Clase interna | Separa `puedePrestar` de `evaluarPrestamoPorId` |
| `@Tag("unitario")` | Clase | Agrupa las pruebas unitarias para filtros de Maven |
| `@BeforeEach` | Método | Crea repositorio y servicio nuevos antes de cada prueba (aislamiento) |
| `@AfterEach` | Método | Libera las referencias al terminar |
| `@ParameterizedTest` + `@CsvSource` | Método | Tabla de decisión CP08 e ids válidos CP-L03 |
| `@ParameterizedTest` + `@ValueSource` | Método | Ids inexistentes CP-L04 |
| `@SpringBootTest` | Clase | Carga el contexto real de Spring Boot |

## 3. Aserciones y su propósito

| Aserción | Casos | Qué verifica |
|---|---|---|
| `assertTrue` | CP04–CP06, CP08 (esperado `true`), CP09 | El préstamo se autoriza |
| `assertFalse` | CP01–CP03, CP07, CP08 (esperado `false`), CP10–CP13 | El préstamo se deniega |
| `assertAll` | CP07, CP-L02 | Ejecuta varias aserciones y reporta todos los fallos |
| `assertNotNull` | CP-L01, CP-L03 | El libro consultado existe |
| `assertEquals` | CP-L01, CP-L02, CP-L03, CP08 (comparación booleana) | Título, cantidad y orden esperados |
| `assertNull` | CP-L04 | Un id inexistente no devuelve libro |

## 4. Trazabilidad con la cobertura

| Clase de producción | Pruebas que la ejercitan | Cobertura esperada (JaCoCo) |
|---|---|---|
| `PrestamoService` | CP01–CP13 | 16/16 líneas (100 %), 8/8 ramas (100 %) |
| `LibroService` | CP-L01 a CP-L04 | 5/5 líneas (100 %) |
| `LibroRepository` | CP-L01 a CP-L04 | 6/6 líneas (100 %), 4/4 ramas (100 %) |
| `BiblioApplication` | `contextLoads` | contexto cargado correctamente |
| **Total del proyecto** | 32 ejecuciones | 56/77 líneas (72,7 %), 12/14 ramas (85,7 %) |

## 5. Criterios de calidad aplicados

- Cada prueba es independiente: `@BeforeEach` reinicializa repositorio y servicio.
- Los nombres indican condición y resultado esperado (`noDebePrestar…`, `debePrestar…`).
- Los valores límite (`0`, `2`, `3`, `4`, `-1`, ids `0` y `99`) están representados.
- Las pruebas parametrizadas conservan el número de caso y el valor de entrada en el nombre mostrado.
- Las versiones JUnit están alineadas a JUnit Jupiter 6.0.3 gestionado por Spring Boot 4.0.8.
