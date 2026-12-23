package pe.edu.iesptecnojuliaca.animeworld.model;

import jakarta.persistence.Basic;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "animes",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_anime_titulo", columnNames = "titulo"),
                @UniqueConstraint(name = "uk_anime_mal_id", columnNames = "mal_id")
        },
        indexes = {
                @Index(name = "idx_anime_anio", columnList = "anio"),
                @Index(name = "idx_anime_puntuacion", columnList = "puntuacion"),
                @Index(name = "idx_anime_popularidad", columnList = "popularidad")
        })
public class Anime {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String titulo;

    @Column(length = 200)
    private String tituloOriginal;

    @Column(length = 2500)
    private String sinopsis;

    @Column(length = 500)
    private String imagenUrl;

    @Column(length = 500)
    private String bannerUrl;

    @Column(nullable = false)
    private Integer anio;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Temporada temporada;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoAnime estado = EstadoAnime.FINALIZADO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoAnime tipo = TipoAnime.TV;

    @Column(nullable = false)
    private Integer episodios = 1;

    private Integer duracionMin = 24;

    @Column(nullable = false)
    private Double puntuacion = 0.0;

    @Column(nullable = false)
    private Long popularidad = 0L;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "estudio_id")
    private Estudio estudio;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "anime_generos",
            joinColumns = @JoinColumn(name = "anime_id"),
            inverseJoinColumns = @JoinColumn(name = "genero_id"),
            uniqueConstraints = @UniqueConstraint(name = "uk_anime_genero",
                    columnNames = {"anime_id", "genero_id"}))
    private Set<Genero> generos = new HashSet<>();

    @Column(length = 500)
    private String trailerUrl;

    @Column(name = "mal_id")
    private Long malId;

    @Lob
    @Basic(fetch = FetchType.LAZY)
    @Column(name = "ficha_json")
    private String fichaJson;

    @Column(nullable = false)
    private Instant fechaCreacion = Instant.now();

    @OneToMany(mappedBy = "anime", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("numero ASC")
    private List<Episodio> listaEpisodios = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getTituloOriginal() {
        return tituloOriginal;
    }

    public void setTituloOriginal(String tituloOriginal) {
        this.tituloOriginal = tituloOriginal;
    }

    public String getSinopsis() {
        return sinopsis;
    }

    public void setSinopsis(String sinopsis) {
        this.sinopsis = sinopsis;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }

    public String getBannerUrl() {
        return bannerUrl;
    }

    public void setBannerUrl(String bannerUrl) {
        this.bannerUrl = bannerUrl;
    }

    public Integer getAnio() {
        return anio;
    }

    public void setAnio(Integer anio) {
        this.anio = anio;
    }

    public Temporada getTemporada() {
        return temporada;
    }

    public void setTemporada(Temporada temporada) {
        this.temporada = temporada;
    }

    public EstadoAnime getEstado() {
        return estado;
    }

    public void setEstado(EstadoAnime estado) {
        this.estado = estado;
    }

    public TipoAnime getTipo() {
        return tipo;
    }

    public void setTipo(TipoAnime tipo) {
        this.tipo = tipo;
    }

    public Integer getEpisodios() {
        return episodios;
    }

    public void setEpisodios(Integer episodios) {
        this.episodios = episodios;
    }

    public Integer getDuracionMin() {
        return duracionMin;
    }

    public void setDuracionMin(Integer duracionMin) {
        this.duracionMin = duracionMin;
    }

    public Double getPuntuacion() {
        return puntuacion;
    }

    public void setPuntuacion(Double puntuacion) {
        this.puntuacion = puntuacion;
    }

    public Long getPopularidad() {
        return popularidad;
    }

    public void setPopularidad(Long popularidad) {
        this.popularidad = popularidad;
    }

    public Estudio getEstudio() {
        return estudio;
    }

    public void setEstudio(Estudio estudio) {
        this.estudio = estudio;
    }

    public Set<Genero> getGeneros() {
        return generos;
    }

    public void setGeneros(Set<Genero> generos) {
        this.generos = generos;
    }

    public String getTrailerUrl() {
        return trailerUrl;
    }

    public void setTrailerUrl(String trailerUrl) {
        this.trailerUrl = trailerUrl;
    }

    public Long getMalId() {
        return malId;
    }

    public void setMalId(Long malId) {
        this.malId = malId;
    }

    public String getFichaJson() {
        return fichaJson;
    }

    public void setFichaJson(String fichaJson) {
        this.fichaJson = fichaJson;
    }

    public Instant getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(Instant fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public List<Episodio> getListaEpisodios() {
        return listaEpisodios;
    }

    public void setListaEpisodios(List<Episodio> listaEpisodios) {
        this.listaEpisodios = listaEpisodios;
    }
}
