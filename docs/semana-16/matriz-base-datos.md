# Matriz de pruebas de base de datos — Semana 16

## Objetos bajo prueba

| Objeto | Tipo | Responsabilidad |
|---|---|---|
| `schema.sql` | Script DDL | Tablas, claves y restricciones |
| `data.sql` | Script DML | Datos semilla del aplicativo |
| `LibroJdbcRepository` | Repositorio | Consultas, inserción, actualización y borrado de libros |
| `PrestamoJdbcRepository` | Repositorio | Registro, devolución y consultas de préstamos |
| `LibroRegistro`, `PrestamoDetalle` | Records | Modelos de lectura con `RowMapper` |
| `limpiar.sql`, `datos-prueba.sql` | Scripts de prueba | Aislamiento de datos |

## Matriz de casos

| Caso | Objeto | Entrada | Acción | Resultado esperado | Tipo |
|---|---|---|---|---|---|
| CP-S16-01 | `DataSource` | URL `jdbc:h2:mem:biblio-test` | Abrir conexión y leer metadatos | Producto H2, URL correcta, conexión válida | Conectividad |
| CP-S16-02 | `LibroJdbcRepository.listar` | Semilla | Consultar todos | 3 libros con títulos, stock e ISBN esperados | Consulta |
| CP-S16-03 | `buscarPorIsbn` | `978-0002` | Consultar uno | Campos mapeados correctamente | Mapeo |
| CP-S16-04 | `listarPorCategoria` | 4 categorías | Consultar filtrado | 1, 1, 1 y 0 resultados | Datos (`@CsvSource`) |
| CP-S16-05 | `insertar` | Libro nuevo válido | Insertar | Id > 0 y 4 libros | Inserción |
| CP-S16-06 | `actualizarStock` | Id 2, stock 5 / Id 99 | Actualizar | 1 fila / 0 filas | Actualización |
| CP-S16-07 | `eliminar` | Libro 3 sin préstamo | Borrar | 1 fila y 2 libros | Borrado |
| CP-S16-08 | `eliminar` | Libro 1 con préstamo | Borrar | `DataIntegrityViolationException`, tabla intacta | Integridad (FK) |
| CP-S16-09 | `insertar` | ISBN `978-0001` repetido | Insertar | `DataIntegrityViolationException` | Integridad (UNIQUE) |
| CP-S16-10 | `insertar` | Año 1800 | Insertar | `DataIntegrityViolationException` | Integridad (CHECK) |
| CP-S16-11 | `insertar` | Stock −1 | Insertar | `DataIntegrityViolationException` | Integridad (CHECK) |
| CP-S16-12 | `PrestamoJdbcRepository.registrar` | Libro 2, estudiante 2 | Registrar | Id > 0, 2 préstamos, 1 activo | Inserción |
| CP-S16-13 | `devolver` | Devolución previa al préstamo | Actualizar | `DataIntegrityViolationException`, sigue activo | Integridad (CHECK) |
| CP-S16-14 | `TransactionTemplate` | Inserción + excepción | Ejecutar transacción | Rollback, 3 libros, ISBN ausente | Transacción |
| CP-S16-15 | `listarConDetalle` | Préstamo semilla | `JOIN` | Título, estudiante y fechas correctos | Consulta con JOIN |
| CP-S16-16 | Scripts de aislamiento | Ejecución posterior a otras pruebas | Leer estado base | 3 libros, 1 préstamo, stock 2, 1 estudiante con préstamos | Aislamiento |

## Cobertura de restricciones

| Restricción | Definición | Caso que la valida |
|---|---|---|
| `PRIMARY KEY` | `estudiante.id`, `libro.id`, `prestamo.id` | Todos |
| `NOT NULL` | Columnas obligatorias | CP-S16-05, CP-S16-12 |
| `UNIQUE` | `libro.isbn` | CP-S16-09 |
| `CHECK` | `anio BETWEEN 1900 AND 2100` | CP-S16-10 |
| `CHECK` | `stock >= 0` | CP-S16-11 |
| `CHECK` | `fecha_devolucion >= fecha_prestamo` | CP-S16-13 |
| `FOREIGN KEY` | `prestamo.libro_id → libro.id` | CP-S16-08 |
| `FOREIGN KEY` | `prestamo.estudiante_id → estudiante.id` | Cobertura indirecta |

## Datos semilla

| Tabla | Filas | Detalle |
|---|---|---|
| `estudiante` | 3 | 1 Juan (activo), 2 Maria (inactiva), 3 Carlos (activo) |
| `libro` | 3 | Java desde cero (2), Spring Boot básico (1), Testing de Software (3) |
| `prestamo` | 1 | Libro 1 a estudiante 1, del 2026-03-02 al 2026-03-10 |

## Aislamiento

| Aspecto | Valor |
|---|---|
| URL de la base | `jdbc:h2:mem:biblio-test;DB_CLOSE_DELAY=-1` |
| Usuario | `sa` |
| Inicialización | `spring.sql.init.mode=always` |
| Scripts por método | `limpiar.sql` → `datos-prueba.sql` |
| Secuencias | `libro.id` y `prestamo.id` reiniciadas a 1 |
| Alcance | Contexto de Spring propio para las pruebas de base de datos |

## Resultados

```text
Tests run: 19, Failures: 0, Errors: 0, Skipped: 0
```

Los 19 resultados provienen de 16 métodos: tres de ellos son filas adicionales del `@CsvSource` de CP-S16-04.
