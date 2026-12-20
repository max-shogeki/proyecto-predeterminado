package pe.edu.iesptecnojuliaca.biblio.model;

import java.util.List;

/**
 * Libro del catálogo de Biblio.
 * Conserva el constructor original de cuatro datos para las pruebas existentes
 * y agrega los metadatos que enriquecen la ficha de la interfaz.
 */
public class Libro {
    private String titulo;
    private String autor;
    private String categoria;
    private int anio;
    private int id;
    private int stock;
    private String isbn;
    private String resumen;
    private String ubicacion;
    private List<String> etiquetas;
    private int paginas;
    private String edicion;
    private String idioma;
    private boolean destacado;

    public Libro(String titulo, String autor, String categoria, int anio) {
        this(0, titulo, autor, categoria, anio, 1, "", "", "Estantería general",
                List.of(), 0, "1.ª edición", "Español", false);
    }

    public Libro(int id, String titulo, String autor, String categoria, int anio,
                 int stock, String isbn, String resumen, String ubicacion,
                 List<String> etiquetas, int paginas, String edicion,
                 String idioma, boolean destacado) {
        this.id = id;
        this.titulo = titulo;
        this.autor = autor;
        this.categoria = categoria;
        this.anio = anio;
        this.stock = stock;
        this.isbn = isbn;
        this.resumen = resumen;
        this.ubicacion = ubicacion;
        this.etiquetas = etiquetas == null ? List.of() : List.copyOf(etiquetas);
        this.paginas = paginas;
        this.edicion = edicion;
        this.idioma = idioma;
        this.destacado = destacado;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getAutor() {
        return autor;
    }

    public String getCategoria() {
        return categoria;
    }

    public int getAnio() {
        return anio;
    }

    public int getId() {
        return id;
    }

    public int getStock() {
        return stock;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getResumen() {
        return resumen;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public List<String> getEtiquetas() {
        return etiquetas;
    }

    public int getPaginas() {
        return paginas;
    }

    public String getEdicion() {
        return edicion;
    }

    public String getIdioma() {
        return idioma;
    }

    public boolean isDestacado() {
        return destacado;
    }

    public boolean isDisponible() {
        return stock > 0;
    }
}
