# Pruebas automatizadas con base de datos (JDBC + H2)

## 1. Por qué probar la capa de datos

Una prueba funcional de interfaz puede pasar aunque la base de datos esté corrupta: la interfaz muestra datos en memoria y el defecto aparece en producción. Las pruebas de base de datos verifican:

- Que el esquema exista y tenga las restricciones correctas.
- Que las consultas devuelvan lo esperado.
- Que las operaciones respeten la integridad referencial.
- Que las transacciones reviertan ante fallos.
- Que cada prueba trabaje con un estado conocido.

## 2. Conectividad: de JDBC a `JdbcTemplate`

JDBC puro exige abrir conexiones, preparar sentencias, recorrer `ResultSet` y cerrar recursos:

```java
try (Connection conexion = dataSource.getConnection();
     PreparedStatement ps = conexion.prepareStatement("SELECT * FROM libro");
     ResultSet rs = ps.executeQuery()) {
    while (rs.next()) { /* ... */ }
}
```

`JdbcTemplate` elimina el código repetitivo y traduce las `SQLException` a excepciones de Spring:

```java
List<LibroRegistro> libros = jdbc.query(
        "SELECT id, titulo, autor, categoria, anio, stock, isbn FROM libro ORDER BY id",
        (rs, fila) -> new LibroRegistro(
                rs.getLong("id"), rs.getString("titulo"), rs.getString("autor"),
                rs.getString("categoria"), rs.getInt("anio"),
                rs.getInt("stock"), rs.getString("isbn")));
```

En Biblio, `spring-boot-starter-jdbc` aporta `JdbcTemplate` y HikariCP; H2 (`runtime`) aporta el motor en memoria.

## 3. Esquema con restricciones

```sql
CREATE TABLE libro (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    titulo     VARCHAR(120) NOT NULL,
    autor      VARCHAR(80)  NOT NULL,
    categoria  VARCHAR(60)  NOT NULL,
    anio       INT          NOT NULL CHECK (anio BETWEEN 1900 AND 2100),
    stock      INT          NOT NULL DEFAULT 1 CHECK (stock >= 0),
    isbn       VARCHAR(20)  NOT NULL UNIQUE
);

CREATE TABLE prestamo (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    libro_id          BIGINT NOT NULL,
    estudiante_id     BIGINT NOT NULL,
    fecha_prestamo    DATE   NOT NULL,
    fecha_devolucion  DATE,
    CONSTRAINT fk_prestamo_libro FOREIGN KEY (libro_id) REFERENCES libro (id),
    CONSTRAINT fk_prestamo_estudiante FOREIGN KEY (estudiante_id) REFERENCES estudiante (id),
    CONSTRAINT ck_fechas CHECK (fecha_devolucion IS NULL OR fecha_devolucion >= fecha_prestamo)
);
```

| Restricción | Qué protege | Prueba |
|---|---|---|
| `PRIMARY KEY` | Unicidad de cada fila | CP-S16-05 |
| `NOT NULL` | Campos obligatorios | Cobertura implícita |
| `UNIQUE (isbn)` | Un ISBN por libro | CP-S16-09 |
| `CHECK (anio ...)` | Años plausibles | CP-S16-10 |
| `CHECK (stock >= 0)` | Sin stock negativo | CP-S16-11 |
| `FOREIGN KEY` | No borrar libros prestados | CP-S16-08 |
| `CHECK (fechas)` | Devolución posterior al préstamo | CP-S16-13 |

Spring Boot ejecuta `schema.sql` y `data.sql` al iniciar porque el motor es embebido (`spring.sql.init.mode=embedded` por defecto).

## 4. Inserción con clave generada

```java
KeyHolder clave = new GeneratedKeyHolder();
jdbc.update(conexion -> {
    PreparedStatement ps = conexion.prepareStatement(
            "INSERT INTO libro (titulo, autor, categoria, anio, stock, isbn) VALUES (?,?,?,?,?,?)",
            Statement.RETURN_GENERATED_KEYS);
    // ... setString / setInt ...
    return ps;
}, clave);
long id = clave.getKey().longValue();
```

La prueba verifica que el id sea mayor que cero y que el registro pueda recuperarse:

```java
long id = libros.insertar("Patrones de diseño", "Erich Gamma",
        "Ingeniería de Software", 1994, 1, "978-0004");
assertEquals("Patrones de diseño", libros.buscarPorId(id).orElseThrow().titulo());
```

## 5. Integridad referencial

`libros.eliminar(1)` falla porque el libro tiene un préstamo. Spring traduce la violación a `DataIntegrityViolationException`:

```java
assertThrows(DataIntegrityViolationException.class, () -> libros.eliminar(1));
assertEquals(3, libros.contar(), "la eliminación rechazada no altera la tabla");
```

Verificar también que la tabla quedó **intacta** es tan importante como verificar la excepción.

## 6. Transacciones

Sin transacción, dos sentencias pueden dejar datos a medias. `TransactionTemplate` delimita la unidad de trabajo:

```java
TransactionTemplate transaccion = new TransactionTemplate(gestorTransacciones);

assertThrows(IllegalStateException.class, () -> transaccion.execute(estado -> {
    libros.insertar("Temporal", "Autor", "Programación", 2026, 1, "978-0007");
    throw new IllegalStateException("fallo simulado antes del commit");
}));

assertEquals(3, libros.contar(), "la fila insertada debe revertirse");
```

Regla: la transacción se revierte ante cualquier excepción no comprobada. Capturar la excepción **dentro** de la transacción haría que se confirme, salvo que se marque `estado.setRollbackOnly()`.

## 7. Estrategias de aislamiento de datos

| Estrategia | Ventaja | Limitación | Uso en Biblio |
|---|---|---|---|
| Base en memoria por ejecución | Rápida y desechable | No prueba el motor real | H2 `jdbc:h2:mem:biblio-test` |
| `@Sql` antes de cada método | Estado explícito y reproducible | Más lento que `@Transactional` | `limpiar.sql` + `datos-prueba.sql` |
| `@Transactional` en la prueba | Rollback automático | No sirve si la prueba necesita confirmar | No aplicado (se necesitan commits reales) |
| Reinicio de secuencias | Ids predecibles | Depende del motor | `ALTER TABLE ... RESTART WITH 1` |
| Contenedores (Testcontainers) | Motor idéntico a producción | Requiere Docker y más tiempo | Fuera del alcance del curso |
| Base por clase de prueba | Menos interferencias | Más contextos de Spring | Propiedad `biblio-test` exclusiva |

Se eligió `@Sql` porque permite probar **commits reales** (inserciones, borrados y rollbacks) sin que una prueba contamine a la siguiente.

## 8. Pruebas basadas en datos

`@ParameterizedTest` con `@CsvSource` ejecuta el mismo cuerpo con varias entradas:

```java
@ParameterizedTest(name = "categoría {0} → {1} libro(s)")
@CsvSource({"Programación, 1", "Desarrollo Web, 1", "Pruebas de Software, 1", "Historia, 0"})
void consultaPorCategoria(String categoria, int esperados) {
    assertEquals(esperados, libros.listarPorCategoria(categoria).size());
}
```

Cuatro filas producen cuatro ejecuciones independientes y reportadas por separado.

## 9. Consultas con `JOIN`

```java
SELECT p.id, l.titulo, e.nombre, p.fecha_prestamo, p.fecha_devolucion
FROM prestamo p
JOIN libro l ON l.id = p.libro_id
JOIN estudiante e ON e.id = p.estudiante_id
ORDER BY p.id
```

El `RowMapper` maneja `fecha_devolucion` nula (préstamo activo) sin `NullPointerException`.

## 10. Antipatrones

| Antipatrón | Consecuencia | Alternativa |
|---|---|---|
| Compartir una base con producción | Riesgo de pérdida de datos | Base dedicada en memoria |
| Depender del orden de ejecución | Fallos intermitentes | `@Sql` que restaura el estado |
| Ocultar `SQLException` | Se pierde la causa | Dejar que Spring la traduzca |
| Probar solo el camino feliz | Las restricciones quedan sin verificar | Probar `UNIQUE`, `CHECK` y `FK` |
| Concatenar valores en el SQL | Inyección SQL | Parámetros `?` |
| Reutilizar datos insertados por otra prueba | Acoplamiento oculto | Datos semilla por método |

## 11. Resultados y aprendizajes

- H2 responde en memoria y permite ejecutar 19 comprobaciones en menos de 10 segundos.
- Las restricciones `CHECK`, `UNIQUE` y `FOREIGN KEY` se comprobaron con excepciones reales.
- `TransactionTemplate` revierte correctamente la inserción cuando el proceso falla antes del commit.
- `@Sql` garantiza que cada prueba comience con 3 libros, 3 estudiantes y 1 préstamo, sin importar el orden.
- El uso de una URL propia (`biblio-test`) evita interferir con el aplicativo en ejecución y con las pruebas Selenium.
