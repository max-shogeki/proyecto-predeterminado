package pe.edu.iesptecnojuliaca.biblio.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import pe.edu.iesptecnojuliaca.biblio.model.LibroRegistro;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

/**
 * Semana 16 — Repositorio JDBC de libros sobre H2.
 * Usa JdbcTemplate para consultas, inserciones con clave generada y actualizaciones.
 */
@Repository
public class LibroJdbcRepository {

    private static final String COLUMNAS =
            "id, titulo, autor, categoria, anio, stock, isbn";

    private static final RowMapper<LibroRegistro> MAPPER = (rs, fila) -> new LibroRegistro(
            rs.getLong("id"),
            rs.getString("titulo"),
            rs.getString("autor"),
            rs.getString("categoria"),
            rs.getInt("anio"),
            rs.getInt("stock"),
            rs.getString("isbn"));

    private final JdbcTemplate jdbc;

    public LibroJdbcRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<LibroRegistro> listar() {
        return jdbc.query("SELECT " + COLUMNAS + " FROM libro ORDER BY id", MAPPER);
    }

    public Optional<LibroRegistro> buscarPorIsbn(String isbn) {
        return jdbc.query("SELECT " + COLUMNAS + " FROM libro WHERE isbn = ?", MAPPER, isbn)
                .stream()
                .findFirst();
    }

    public List<LibroRegistro> listarPorCategoria(String categoria) {
        return jdbc.query("SELECT " + COLUMNAS + " FROM libro WHERE categoria = ? ORDER BY titulo",
                MAPPER, categoria);
    }

    public Optional<LibroRegistro> buscarPorId(long id) {
        return jdbc.query("SELECT " + COLUMNAS + " FROM libro WHERE id = ?", MAPPER, id)
                .stream()
                .findFirst();
    }

    public long insertar(String titulo, String autor, String categoria,
                         int anio, int stock, String isbn) {
        KeyHolder clave = new GeneratedKeyHolder();
        jdbc.update(conexion -> {
            PreparedStatement sentencia = conexion.prepareStatement(
                    "INSERT INTO libro (titulo, autor, categoria, anio, stock, isbn) "
                            + "VALUES (?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            sentencia.setString(1, titulo);
            sentencia.setString(2, autor);
            sentencia.setString(3, categoria);
            sentencia.setInt(4, anio);
            sentencia.setInt(5, stock);
            sentencia.setString(6, isbn);
            return sentencia;
        }, clave);

        Number id = clave.getKey();
        if (id == null) {
            throw new IllegalStateException("H2 no devolvió la clave generada del libro");
        }
        return id.longValue();
    }

    public int actualizarStock(long id, int stock) {
        return jdbc.update("UPDATE libro SET stock = ? WHERE id = ?", stock, id);
    }

    public int eliminar(long id) {
        return jdbc.update("DELETE FROM libro WHERE id = ?", id);
    }

    public int contar() {
        Integer total = jdbc.queryForObject("SELECT COUNT(*) FROM libro", Integer.class);
        return total == null ? 0 : total;
    }
}
