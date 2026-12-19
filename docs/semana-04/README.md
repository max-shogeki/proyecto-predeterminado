# Semana 4 — Desarrollo de pruebas unitarias con JUnit

| Elemento | Detalle |
|---|---|
| Tema | Pruebas unitarias (Arrange, Act, Assert); frameworks de pruebas unitarias; JUnit, anotaciones y aserciones |
| Indicador de logro | Implementa pruebas unitarias usando el framework JUnit |
| Instrumento | Rúbrica |

## Evidencias

1. **`PrestamoServiceTest`**: se conservan los casos CP01–CP05 del proyecto original y se completan con CP06–CP08, una prueba parametrizada con la tabla de decisión y los casos CP09–CP13 de `evaluarPrestamoPorId`.
2. **`LibroServiceTest`**: pruebas de `obtenerLibro`, `listarLibros`, ids válidos parametrizados e ids inexistentes.
3. **`BiblioApplicationTests`**: prueba de carga del contexto de Spring Boot.
4. **`pom.xml`**: se alinea JUnit a la versión gestionada por Spring Boot 4.0.8 (JUnit Jupiter 6.0.3), eliminando la dependencia explícita `junit-jupiter-engine 5.12.2` que mezclaba versiones de API y motor.
5. [Guía de JUnit: anotaciones, aserciones y buenas prácticas](junit-anotaciones-aserciones.md).
6. [Matriz de pruebas unitarias](matriz-pruebas-unitarias.md): inventario de las 32 ejecuciones, anotaciones, aserciones y trazabilidad.
7. [Rúbrica de la semana](rubrica.md).

## Resultado de la ejecución

```text
Tests run: 32, Failures: 0, Errors: 0, Skipped: 0
[jacoco] Analyzed bundle '' with 9 classes
BUILD SUCCESS
```

| Clase de prueba | Pruebas |
|---|---|
| `PrestamoServiceTest` (incluye clases internas `@Nested`) | 22 |
| `LibroServiceTest` | 9 |
| `BiblioApplicationTests` | 1 |
| **Total** | **32** |

## Cobertura (JaCoCo)

| Clase | Líneas | Ramas |
|---|---|---|
| `PrestamoService` | 16/16 (100 %) | 8/8 (100 %) |
| `LibroService` | 5/5 (100 %) | — |
| `LibroRepository` | 6/6 (100 %) | 4/4 (100 %) |
| **Total del proyecto** | **56/77 (72,7 %)** | **12/14 (85,7 %)** |

## Comandos

```bash
./mvnw test
# Reporte de cobertura: target/site/jacoco/index.html
```
