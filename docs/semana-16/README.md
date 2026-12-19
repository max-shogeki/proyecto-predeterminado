# Semana 16 — Pruebas automatizadas con base de datos

| Elemento | Detalle |
|---|---|
| Tema | Estrategias de aislamiento de datos; definición de pruebas basadas en datos; conectividad y consultas a base de datos |
| Indicador de logro | Implementa estrategias de validación de datos para asegurar la integridad de las pruebas funcionales |
| Instrumento | Rúbrica |

## Evidencias

1. **Esquema relacional** [`schema.sql`](../../src/main/resources/schema.sql): tablas `estudiante`, `libro` y `prestamo` con claves primarias, claves foráneas, `UNIQUE` y `CHECK`.
2. **Datos semilla** [`data.sql`](../../src/main/resources/data.sql): 3 estudiantes, 3 libros y 1 préstamo.
3. **Repositorios JDBC**:
   - `LibroJdbcRepository`: consultas, `RowMapper`, inserción con clave generada, actualización y borrado.
   - `PrestamoJdbcRepository`: registro de préstamos, devoluciones y consulta con `JOIN`.
4. **Modelos de lectura** `LibroRegistro` y `PrestamoDetalle` (records).
5. **Aislamiento con `@Sql`**: [`limpiar.sql`](../../src/test/resources/sql/limpiar.sql) y [`datos-prueba.sql`](../../src/test/resources/sql/datos-prueba.sql) se ejecutan antes de cada prueba.
6. **`BaseDatosTest`** (`src/test/java/.../basedatos/BaseDatosTest.java`): 16 métodos que generan 19 ejecuciones (3 provienen de un `@CsvSource`).
7. [Guía de pruebas con base de datos](pruebas-base-datos.md).
8. [Matriz de casos](matriz-base-datos.md) y [rúbrica](rubrica.md).
9. Capa de interfaz 16 registrada en [evolución de capas](../interfaz/capas.md): pie diferenciado, versión destacada y ajuste responsive.

## Configuración

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-jdbc</artifactId>
</dependency>
<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <scope>runtime</scope>
</dependency>
```

La prueba usa una base propia, separada de la del aplicativo:

```java
@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:biblio-test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.sql.init.mode=always"
})
@Sql(scripts = {"/sql/limpiar.sql", "/sql/datos-prueba.sql"})
class BaseDatosTest { ... }
```

## Esquema

```text
estudiante (id PK, nombre, activo)
libro      (id PK auto, titulo, autor, categoria, anio CHECK 1900-2100, stock CHECK >= 0, isbn UNIQUE)
prestamo   (id PK auto, libro_id FK, estudiante_id FK, fecha_prestamo, fecha_devolucion CHECK >= fecha_prestamo)
```

## Casos de prueba

| Caso | Escenario | Verificación |
|---|---|---|
| CP-S16-01 | Conexión JDBC | El motor es H2 y la URL pertenece a `biblio-test` |
| CP-S16-02 | Datos semilla | 3 libros con títulos, stock e ISBN esperados |
| CP-S16-03 | `RowMapper` | Cada columna se traduce al campo correcto |
| CP-S16-04 | Consulta por categoría (`@CsvSource`) | 1, 1, 1 y 0 resultados según la categoría |
| CP-S16-05 | Inserción | Clave generada mayor que cero y 4 libros |
| CP-S16-06 | Actualización | El stock cambia y un id inexistente afecta 0 filas |
| CP-S16-07 | Borrado válido | Quedan 2 libros |
| CP-S16-08 | Borrado con FK | `DataIntegrityViolationException` y tabla intacta |
| CP-S16-09 | ISBN duplicado | `DataIntegrityViolationException` |
| CP-S16-10 | Año 1800 | `CHECK` rechaza el valor |
| CP-S16-11 | Stock negativo | `CHECK` rechaza el valor |
| CP-S16-12 | Registro de préstamo | 2 préstamos y 1 activo para el estudiante 2 |
| CP-S16-13 | Devolución anterior al préstamo | `CHECK` de fechas rechaza la actualización |
| CP-S16-14 | Rollback | La fila insertada no persiste tras la excepción |
| CP-S16-15 | `JOIN` | Título, estudiante y fechas del préstamo |
| CP-S16-16 | Aislamiento | Los datos vuelven al estado semilla en cada prueba |

## Resultados verificados

```text
BaseDatosTest : Tests run: 19, Failures: 0, Errors: 0, Skipped: 0
Suite JUnit   : Tests run: 132, Failures: 0, Errors: 0, Skipped: 0
Suite TestNG  : Total tests run: 11, Passes: 11, Failures: 0, Skips: 0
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
| Semana 15 (puente TestNG) | 1 | Correcta |
| Semana 16 (base de datos) | 19 | Correctas |
| **Total JUnit** | **132** | **0 fallos** |
| Suite TestNG (invocaciones) | 11 | **0 fallos** |

## Estrategias de aislamiento aplicadas

| Estrategia | Implementación |
|---|---|
| Base de datos dedicada | `jdbc:h2:mem:biblio-test` solo para las pruebas |
| Reinicio de datos | `@Sql` ejecuta `limpiar.sql` y `datos-prueba.sql` antes de cada método |
| Secuencias reiniciadas | `ALTER TABLE ... ALTER COLUMN id RESTART WITH 1` |
| Estado conocido | Los contadores de cada prueba parten de 3 libros, 3 estudiantes y 1 préstamo |
| Transacción controlada | `TransactionTemplate` demuestra el rollback ante un fallo |
| Alcance de la prueba | No se modifica la base del aplicativo en ejecución |

## Cómo ejecutar

```bash
./mvnw test -Dtest=BaseDatosTest   # solo pruebas de base de datos
./mvnw test                        # suite completa (JUnit + TestNG)
```

La consola de H2 se puede habilitar temporalmente con `spring.h2.console.enabled=true` para inspeccionar el esquema durante el desarrollo.
