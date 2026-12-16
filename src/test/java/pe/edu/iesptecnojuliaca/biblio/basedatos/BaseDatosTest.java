package pe.edu.iesptecnojuliaca.biblio.basedatos;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import pe.edu.iesptecnojuliaca.biblio.model.LibroRegistro;
import pe.edu.iesptecnojuliaca.biblio.model.PrestamoDetalle;
import pe.edu.iesptecnojuliaca.biblio.repository.LibroJdbcRepository;
import pe.edu.iesptecnojuliaca.biblio.repository.PrestamoJdbcRepository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Semana 16 — Pruebas automatizadas con base de datos.
 * Verifica conectividad JDBC/H2, consultas, claves generadas, restricciones de
 * integridad, transacciones y aislamiento de datos entre pruebas.
 */
@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:biblio-test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.sql.init.mode=always"
})
@Sql(scripts = {"/sql/limpiar.sql", "/sql/datos-prueba.sql"})
@DisplayName("Semana 16 — Pruebas con base de datos")
@Tag("integracion")
class BaseDatosTest {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private LibroJdbcRepository libros;

    @Autowired
    private PrestamoJdbcRepository prestamos;

    @Autowired
    private PlatformTransactionManager gestorTransacciones;

    @Test
    @DisplayName("CP-S16-01 — La conexión JDBC apunta a una base H2 en memoria")
    void conexionH2() throws Exception {
        try (Connection conexion = dataSource.getConnection()) {
            DatabaseMetaData metadatos = conexion.getMetaData();

            assertTrue(metadatos.getDatabaseProductName().toUpperCase().contains("H2"),
                    "el motor debe ser H2 pero fue " + metadatos.getDatabaseProductName());
            assertTrue(conexion.getMetaData().getURL().contains("biblio-test"),
                    "la prueba debe usar su propia base de datos");
            assertTrue(conexion.isValid(2), "la conexión debe responder en menos de 2 segundos");
        }
    }

    @Test
    @DisplayName("CP-S16-02 — Los datos semilla contienen los tres libros del catálogo")
    void datosSembrados() {
        List<LibroRegistro> catalogo = libros.listar();

        assertEquals(3, catalogo.size());
        assertEquals(List.of("Java desde cero", "Spring Boot básico", "Testing de Software"),
                catalogo.stream().map(LibroRegistro::titulo).toList());
        assertEquals(2, catalogo.get(0).stock());
        assertEquals("978-0001", catalogo.get(0).isbn());
    }

    @Test
    @DisplayName("CP-S16-03 — El RowMapper traduce las columnas al registro de dominio")
    void mapeoDeColumnas() {
        LibroRegistro libro = libros.buscarPorIsbn("978-0002").orElseThrow();

        assertEquals("Spring Boot básico", libro.titulo());
        assertEquals("Ana Torres", libro.autor());
        assertEquals("Desarrollo Web", libro.categoria());
        assertEquals(2025, libro.anio());
        assertEquals(1, libro.stock());
    }

    @ParameterizedTest(name = "categoría {0} → {1} libro(s)")
    @CsvSource({
            "Programación, 1",
            "Desarrollo Web, 1",
            "Pruebas de Software, 1",
            "Historia, 0"
    })
    @DisplayName("CP-S16-04 — Consultas basadas en datos por categoría")
    void consultaPorCategoria(String categoria, int esperados) {
        assertEquals(esperados, libros.listarPorCategoria(categoria).size());
    }

    @Test
    @DisplayName("CP-S16-05 — Insertar un libro devuelve la clave generada")
    void insertarLibro() {
        long id = libros.insertar("Patrones de diseño", "Erich Gamma",
                "Ingeniería de Software", 1994, 1, "978-0004");

        assertTrue(id > 0, "H2 debe devolver la clave autogenerada");
        assertEquals(4, libros.contar());
        assertEquals("Patrones de diseño",
                libros.buscarPorId(id).orElseThrow().titulo());
    }

    @Test
    @DisplayName("CP-S16-06 — Actualizar el stock afecta exactamente una fila")
    void actualizarStock() {
        int filas = libros.actualizarStock(2, 5);

        assertEquals(1, filas);
        assertEquals(5, libros.buscarPorId(2).orElseThrow().stock());
        assertEquals(0, libros.actualizarStock(99, 1), "un id inexistente no actualiza filas");
    }

    @Test
    @DisplayName("CP-S16-07 — Eliminar un libro sin préstamos deja dos registros")
    void eliminarLibroSinPrestamos() {
        assertEquals(1, libros.eliminar(3));
        assertEquals(2, libros.contar());
    }

    @Test
    @DisplayName("CP-S16-08 — La clave foránea impide eliminar un libro prestado")
    void eliminarLibroConPrestamoFalla() {
        assertThrows(DataIntegrityViolationException.class, () -> libros.eliminar(1));
        assertEquals(3, libros.contar(), "la eliminación rechazada no altera la tabla");
    }

    @Test
    @DisplayName("CP-S16-09 — El ISBN duplicado viola la restricción UNIQUE")
    void isbnDuplicadoFalla() {
        assertThrows(DataIntegrityViolationException.class, () ->
                libros.insertar("Copia", "Autor", "Programación", 2026, 1, "978-0001"));
        assertEquals(3, libros.contar());
    }

    @Test
    @DisplayName("CP-S16-10 — El CHECK del año rechaza valores fuera de rango")
    void anioFueraDeRangoFalla() {
        assertThrows(DataIntegrityViolationException.class, () ->
                libros.insertar("Antiguo", "Anónimo", "Historia", 1800, 1, "978-0005"));
    }

    @Test
    @DisplayName("CP-S16-11 — El CHECK del stock rechaza valores negativos")
    void stockNegativoFalla() {
        assertThrows(DataIntegrityViolationException.class, () ->
                libros.insertar("Inválido", "Autor", "Programación", 2026, -1, "978-0006"));
    }

    @Test
    @DisplayName("CP-S16-12 — Registrar un préstamo lo contabiliza como activo")
    void registrarPrestamo() {
        long id = prestamos.registrar(2, 2, LocalDate.of(2026, 5, 10));

        assertTrue(id > 0);
        assertEquals(2, prestamos.contar());
        assertEquals(1, prestamos.contarActivosPorEstudiante(2));
        assertEquals(0, prestamos.contarActivosPorEstudiante(3),
                "el estudiante sin préstamos activos debe contarse como cero");
    }

    @Test
    @DisplayName("CP-S16-13 — La devolución anterior al préstamo viola el CHECK de fechas")
    void fechaDevolucionInvalidaFalla() {
        long id = prestamos.registrar(2, 2, LocalDate.of(2026, 5, 10));

        assertThrows(DataIntegrityViolationException.class,
                () -> prestamos.devolver(id, LocalDate.of(2026, 5, 1)));
        assertEquals(1, prestamos.contarActivosPorEstudiante(2),
                "el préstamo sigue activo tras el rechazo");
    }

    @Test
    @DisplayName("CP-S16-14 — La transacción revierte la inserción cuando ocurre un fallo")
    void rollbackTransaccional() {
        TransactionTemplate transaccion = new TransactionTemplate(gestorTransacciones);

        assertThrows(IllegalStateException.class, () -> transaccion.execute(estado -> {
            libros.insertar("Temporal", "Autor", "Programación", 2026, 1, "978-0007");
            throw new IllegalStateException("fallo simulado antes del commit");
        }));

        assertEquals(3, libros.contar(), "la fila insertada debe revertirse");
        assertTrue(libros.buscarPorIsbn("978-0007").isEmpty());
    }

    @Test
    @DisplayName("CP-S16-15 — El JOIN devuelve el detalle completo del préstamo")
    void consultaConJoin() {
        List<PrestamoDetalle> detalle = prestamos.listarConDetalle();

        assertEquals(1, detalle.size());
        PrestamoDetalle prestamo = detalle.get(0);
        assertEquals("Java desde cero", prestamo.titulo());
        assertEquals("Juan Perez", prestamo.estudiante());
        assertEquals(LocalDate.of(2026, 3, 2), prestamo.fechaPrestamo());
        assertEquals(LocalDate.of(2026, 3, 10), prestamo.fechaDevolucion());
    }

    @Test
    @DisplayName("CP-S16-16 — El aislamiento restaura el estado base antes de cada prueba")
    void aislamientoEntrePruebas() {
        assertNotNull(jdbc);
        assertEquals(3, libros.contar(), "cada prueba comienza con tres libros");
        assertEquals(1, prestamos.contar(), "cada prueba comienza con un préstamo");
        assertEquals(2, libros.buscarPorId(1).orElseThrow().stock(),
                "el stock vuelve a su valor semilla");
        assertEquals(1, jdbc.queryForObject(
                        "SELECT COUNT(DISTINCT estudiante_id) FROM prestamo", Integer.class),
                "solo el estudiante 1 tiene préstamos");
    }
}
