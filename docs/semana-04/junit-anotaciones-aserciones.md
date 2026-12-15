# JUnit 5/6 — anotaciones, aserciones y buenas prácticas

## 1. ¿Qué es JUnit?

JUnit es el framework estándar para escribir y ejecutar pruebas unitarias en Java. Cada prueba es un método anotado con `@Test` que prepara el escenario, ejecuta la unidad bajo prueba y compara el resultado obtenido con el esperado. Maven lo ejecuta a través de `maven-surefire-plugin` durante la fase `test`.

En Spring Boot 4.0.8, `spring-boot-starter-webmvc-test` incluye JUnit Jupiter 6.0.3 (API, parámetros y motor) y Surefire 3.5.6 los descubre automáticamente.

## 2. Estructura Arrange – Act – Assert

```java
@Test
@DisplayName("CP04 — debe prestar cuando cumple todas las condiciones")
void debePrestarSiCumpleTodasLasCondiciones() {
    // Arrange: preparar datos y dependencias
    EstudianteRepository repo = new EstudianteRepository();
    PrestamoService servicio = new PrestamoService(repo);

    // Act: ejecutar el método bajo prueba
    boolean resultado = servicio.puedePrestar(1, true, 0);

    // Assert: verificar el resultado
    assertTrue(resultado, "Debería retornar true porque todo está correcto");
}
```

## 3. Anotaciones utilizadas

| Anotación | Uso | Dónde se aplica en el proyecto |
|---|---|---|
| `@Test` | Marca un método como caso de prueba | Todos los métodos de prueba |
| `@DisplayName` | Nombre legible de la clase, grupo o prueba | Clases y métodos de `PrestamoServiceTest` y `LibroServiceTest` |
| `@BeforeEach` | Se ejecuta antes de **cada** prueba; prepara el escenario | `setUp()` crea `EstudianteRepository`, `LibroService`, etc. |
| `@AfterEach` | Se ejecuta después de **cada** prueba; libera recursos | `tearDown()` |
| `@Nested` | Agrupa pruebas relacionadas en una clase interna | `PuedePrestar` y `EvaluarPrestamoPorId` |
| `@Tag` | Etiqueta pruebas para filtrarlas (p. ej. `unitario`) | Clases de servicio |
| `@ParameterizedTest` | Ejecuta la misma prueba con varios conjuntos de datos | `tablaDeDecision`, `obtenerLibroPorIdValido`, `obtenerLibroInexistenteDevuelveNull` |
| `@CsvSource` | Fuente de datos en formato CSV | Tabla de decisión y títulos de libros |
| `@ValueSource` | Fuente de datos de un solo tipo (p. ej. enteros) | Ids fuera de rango |
| `@SpringBootTest` | Levanta el contexto de Spring Boot | `BiblioApplicationTests` |

> `@BeforeAll`, `@AfterAll` y `@Disabled` no se usaron en las pruebas unitarias; se emplean cuando se requiere un recurso costoso compartido o para deshabilitar temporalmente una prueba documentando el motivo.

## 4. Aserciones utilizadas

| Aserción | Verifica | Ejemplo |
|---|---|---|
| `assertEquals(esperado, actual)` | Igualdad | `assertEquals("Spring Boot básico", resultado.getTitulo())` |
| `assertTrue(condición, mensaje)` | La condición es verdadera | `assertTrue(servicio.puedePrestar(5, true, 1))` |
| `assertFalse(condición, mensaje)` | La condición es falsa | `assertFalse(servicio.puedePrestar(0, true, 0), "...")` |
| `assertNull(objeto)` | El objeto es `null` | `assertNull(libroService.obtenerLibro(99))` |
| `assertNotNull(objeto)` | El objeto no es `null` | `assertNotNull(libroService.obtenerLibro(2))` |
| `assertAll(encabezado, ejecutables...)` | Ejecuta varias aserciones y reporta **todos** los fallos | `condicionesInvalidasDevuelvenFalse`, `listarLibrosDevuelveCatalogoCompleto` |
| `assertIterableEquals` / `assertThrows` | Igualdad de colecciones / excepción esperada | Disponibles para futuras ampliaciones (semanas 8+) |

## 5. Pruebas parametrizadas

En lugar de repetir el mismo código para cada dato, `@ParameterizedTest` ejecuta la prueba una vez por cada fila de la fuente de datos:

```java
@ParameterizedTest(name = "[{index}] stock={0}, activo={1}, préstamos={2} → {3}")
@CsvSource({
        "0,  true,  2, false",
        "1,  false, 2, false",
        "1,  true,  2, true",
        "5,  true,  1, true"
})
void tablaDeDecision(int stock, boolean lectorActivo, int prestamosActivos, boolean esperado) {
    assertTrue(esperado == servicio.puedePrestar(stock, lectorActivo, prestamosActivos));
}
```

La fila completa de la tabla de decisión se ejecuta como 10 invocaciones independientes, lo que mejora la legibilidad del reporte y facilita agregar nuevos valores límite.

## 6. Casos implementados

| Caso | Descripción | Prueba |
|---|---|---|
| CP01–CP05 | Casos originales del archivo `biblio` (sin stock, lector inactivo, 3 préstamos, éxito, 2 préstamos) | `PrestamoServiceTest.PuedePrestar` |
| CP06 | Caso nominal: stock 5, 1 préstamo activo | `debePrestarCasoNominal` |
| CP07 | Stock negativo y 4 préstamos → `false` (con `assertAll`) | `condicionesInvalidasDevuelvenFalse` |
| CP08 | Tabla de decisión parametrizada (10 combinaciones) | `tablaDeDecision` |
| CP09–CP13 | Estudiante activo, inactivo, sin stock, límite de préstamos e inexistente | `EvaluarPrestamoPorId` |
| CP-L01–CP-L04 | Consulta individual, catálogo completo, ids válidos parametrizados e ids inexistentes | `LibroServiceTest` |
| Contexto | Carga de la aplicación Spring Boot | `BiblioApplicationTests` |

## 7. Buenas prácticas aplicadas

- Un comportamiento por prueba y nombres descriptivos (`noDebePrestarSinStock`).
- Preparación común en `@BeforeEach` para evitar duplicación.
- Uso de valores límite y particiones equivalentes, no solo casos felices.
- Mensajes de fallo claros en las aserciones.
- Pruebas rápidas y sin dependencias externas (repositorios en memoria).
- Uso de `@Nested` y `@DisplayName` para que el reporte sea legible.
