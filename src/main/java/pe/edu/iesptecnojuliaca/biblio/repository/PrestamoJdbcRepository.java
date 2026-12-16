package pe.edu.iesptecnojuliaca.biblio.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import pe.edu.iesptecnojuliaca.biblio.model.PrestamoDetalle;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

/**
 * Semana 16 — Repositorio JDBC de préstamos.
 * Ejercita claves foráneas, restricciones CHECK y consultas con JOIN.
 */
@Repository
public class PrestamoJdbcRepository {

    private final JdbcTemplate jdbc;

    public PrestamoJdbcRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public long registrar(long libroId, long estudianteId, LocalDate fechaPrestamo) {
        KeyHolder clave = new GeneratedKeyHolder();
        jdbc.update(conexion -> {
            PreparedStatement sentencia = conexion.prepareStatement(
                    "INSERT INTO prestamo (libro_id, estudiante_id, fecha_prestamo) VALUES (?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            sentencia.setLong(1, libroId);
            sentencia.setLong(2, estudianteId);
            sentencia.setDate(3, Date.valueOf(fechaPrestamo));
            return sentencia;
        }, clave);

        Number id = clave.getKey();
        if (id == null) {
            throw new IllegalStateException("H2 no devolvió la clave generada del préstamo");
        }
        return id.longValue();
    }

    public int devolver(long id, LocalDate fechaDevolucion) {
        return jdbc.update("UPDATE prestamo SET fecha_devolucion = ? WHERE id = ?",
                Date.valueOf(fechaDevolucion), id);
    }

    public int contar() {
        Integer total = jdbc.queryForObject("SELECT COUNT(*) FROM prestamo", Integer.class);
        return total == null ? 0 : total;
    }

    public int contarActivosPorEstudiante(long estudianteId) {
        Integer total = jdbc.queryForObject(
                "SELECT COUNT(*) FROM prestamo WHERE estudiante_id = ? AND fecha_devolucion IS NULL",
                Integer.class, estudianteId);
        return total == null ? 0 : total;
    }

    public List<PrestamoDetalle> listarConDetalle() {
        return jdbc.query("""
                        SELECT p.id, l.titulo, e.nombre, p.fecha_prestamo, p.fecha_devolucion
                        FROM prestamo p
                        JOIN libro l ON l.id = p.libro_id
                        JOIN estudiante e ON e.id = p.estudiante_id
                        ORDER BY p.id
                        """,
                (rs, fila) -> new PrestamoDetalle(
                        rs.getLong("id"),
                        rs.getString("titulo"),
                        rs.getString("nombre"),
                        rs.getDate("fecha_prestamo").toLocalDate(),
                        rs.getDate("fecha_devolucion") == null
                                ? null
                                : rs.getDate("fecha_devolucion").toLocalDate()));
    }
}
