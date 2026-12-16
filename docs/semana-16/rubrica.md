# Rúbrica — Semana 16: pruebas automatizadas con base de datos

Niveles: **Logrado (3)**, **En proceso (2)**, **Inicio (1)**.

| N.º | Criterio | Logrado (3) | En proceso (2) | Inicio (1) | Evidencia | Autoevaluación |
|---|---|---|---|---|---|---|
| 1 | Establece la conectividad | Configura el motor, el `DataSource` y verifica los metadatos | Conecta sin verificar | No logra conectarse | CP-S16-01, `pom.xml` | Logrado |
| 2 | Define el esquema | Tablas con PK, FK, `UNIQUE` y `CHECK` | Tablas sin restricciones | Esquema incompleto | `schema.sql` | Logrado |
| 3 | Implementa consultas | `JdbcTemplate` con `RowMapper` y parámetros | Consultas sin mapeo explícito | SQL concatenado | `LibroJdbcRepository`, `PrestamoJdbcRepository` | Logrado |
| 4 | Valida la integridad | Prueba `UNIQUE`, `CHECK` y `FK` con excepciones | Prueba solo una restricción | No prueba restricciones | CP-S16-08 a CP-S16-11, CP-S16-13 | Logrado |
| 5 | Controla transacciones | Demuestra commit y rollback | Menciona transacciones sin probarlas | No las usa | CP-S16-14 | Logrado |
| 6 | Aísla los datos | Base dedicada y scripts de reinicio por método | Aísla parcialmente | Las pruebas dependen del orden | `limpiar.sql`, `datos-prueba.sql` | Logrado |
| 7 | Aplica pruebas basadas en datos | `@ParameterizedTest` + `@CsvSource` con varios casos | Un solo caso parametrizado | Datos fijos repetidos | CP-S16-04 | Logrado |
| 8 | Ejecuta y documenta | Suite en verde y documentación completa | Ejecuta con fallos aislados | No documenta | 19 pruebas, 132 JUnit, `docs/semana-16/` | Logrado |

## Sustento

- **Criterio 1:** la prueba abre una conexión real a `jdbc:h2:mem:biblio-test` y comprueba producto, URL y validez.
- **Criterio 2:** `schema.sql` declara dos claves foráneas y tres restricciones `CHECK`, además de `UNIQUE` sobre el ISBN.
- **Criterio 3:** ambos repositorios usan `JdbcTemplate` con parámetros `?` y `RowMapper` explícito; no hay SQL concatenado.
- **Criterio 4:** se provocan violaciones de FK, `UNIQUE`, `CHECK` de año, stock y fechas, verificando además que la tabla quede intacta.
- **Criterio 5:** `TransactionTemplate` inserta y luego lanza una excepción; la fila no persiste y el ISBN no se encuentra.
- **Criterio 6:** `@Sql` restaura 3 libros, 3 estudiantes y 1 préstamo antes de cada método, con secuencias reiniciadas.
- **Criterio 7:** `@CsvSource` aporta cuatro ejecuciones de la consulta por categoría, incluida la categoría sin resultados.
- **Criterio 8:** `./mvnw test` reporta **132 pruebas JUnit** (19 de base de datos) y **11 invocaciones TestNG**, sin fallos.
