package pe.edu.iesptecnojuliaca.biblio.selenium;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import pe.edu.iesptecnojuliaca.biblio.selenium.pages.InicioPage;
import pe.edu.iesptecnojuliaca.biblio.selenium.pages.LaboratorioPage;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Semana 14 — Pruebas escritas con Page Object Model.
 * Las pruebas expresan intenciones del usuario; los localizadores y las esperas
 * quedan encapsulados en InicioPage y LaboratorioPage.
 */
@DisplayName("Semana 14 — Page Object Model")
@Tag("funcional")
class PageObjectModelTest extends BaseSeleniumTest {

    private InicioPage inicio;
    private LaboratorioPage laboratorio;

    @BeforeEach
    void crearPaginas() {
        inicio = new InicioPage(driver, urlBase());
        laboratorio = new LaboratorioPage(driver, urlBase());
    }

    @Test
    @DisplayName("CP-S14-01 — La página de inicio muestra el catálogo completo")
    void paginaDeInicio() {
        inicio.abrir();

        assertEquals("Biblioteca Virtual - IESTP Manuel Núñez Butrón", inicio.tituloPrincipal());
        assertEquals(3, inicio.totalLibros());
        assertEquals(3, inicio.filasVisibles());
        assertEquals(List.of("Java desde cero", "Spring Boot básico", "Testing de Software"),
                inicio.titulos());
        assertEquals(List.of("Carlos Pérez", "Ana Torres", "Luis Ramos"), inicio.autores());
    }

    @Test
    @DisplayName("CP-S14-02 — Buscar un libro y limpiar el filtro")
    void buscarLibro() {
        inicio.abrir().buscar("Spring");

        assertEquals(1, inicio.filasVisibles());
        assertEquals(List.of("Spring Boot básico"), inicio.titulos());

        inicio.limpiarFiltros();
        assertEquals(3, inicio.filasVisibles());
    }

    @Test
    @DisplayName("CP-S14-03 — Una búsqueda sin coincidencias muestra el aviso")
    void busquedaSinResultados() {
        inicio.abrir().buscar("ZZZ");

        assertEquals(0, inicio.filasVisibles());
        assertTrue(inicio.sinResultadosVisible());
    }

    @Test
    @DisplayName("CP-S14-04 — Filtrar por categoría deja un solo libro")
    void filtrarPorCategoria() {
        inicio.abrir().seleccionarCategoria("Desarrollo Web");

        assertEquals(1, inicio.filasVisibles());
        assertEquals("Spring Boot básico", inicio.titulos().get(0));
    }

    @Test
    @DisplayName("CP-S14-05 — Abrir y cerrar el detalle de un libro")
    void detalleDeLibro() {
        inicio.abrir().abrirDetalle(0);

        assertEquals("Java desde cero", inicio.tituloDelDetalle());
        assertEquals("Carlos Pérez", inicio.autorDelDetalle());
        assertTrue(inicio.modalVisible());

        inicio.cerrarDetalle();
        assertFalse(inicio.modalVisible());
    }

    @Test
    @DisplayName("CP-S14-06 — Evaluar un préstamo autorizado")
    void prestamoAutorizado() {
        inicio.abrir().evaluarPrestamo("1", 2, 0);

        assertEquals("✅ Préstamo AUTORIZADO", inicio.resultadoPrestamo());
    }

    @Test
    @DisplayName("CP-S14-07 — Evaluar un préstamo denegado")
    void prestamoDenegado() {
        inicio.abrir().evaluarPrestamo("2", 1, 0);

        assertEquals("❌ Préstamo DENEGADO", inicio.resultadoPrestamo());
    }

    @Test
    @DisplayName("CP-S14-08 — Hover sobre la caja revela el texto")
    void hoverEnLaboratorio() {
        laboratorio.abrir();

        assertEquals("Texto revelado al pasar el mouse", laboratorio.revelarTextoConHover());
    }

    @Test
    @DisplayName("CP-S14-09 — Dos dobles clics incrementan el contador")
    void dobleClicEnLaboratorio() {
        laboratorio.abrir();

        assertEquals("2", laboratorio.hacerDobleClic(2));
    }

    @Test
    @DisplayName("CP-S14-10 — Arrastrar la caja a la zona de destino")
    void arrastreEnLaboratorio() {
        laboratorio.abrir();

        assertEquals("Libro arrastrado correctamente", laboratorio.arrastrarCaja());
        assertTrue(laboratorio.cajaEnZonaDestino());
    }

    @Test
    @DisplayName("CP-S14-11 — Enviar texto con la tecla Enter")
    void tecladoEnLaboratorio() {
        laboratorio.abrir();

        assertEquals("Enviado: Page Object", laboratorio.enviarConEnter("Page Object"));
    }

    @Test
    @DisplayName("CP-S14-12 — Abrir y aceptar una alerta nativa")
    void alertaEnLaboratorio() {
        laboratorio.abrir();

        assertEquals("Bienvenido al laboratorio Biblio", laboratorio.abrirYAceptarAlerta());
    }

    @Test
    @DisplayName("CP-S14-13 — Seleccionar varios géneros")
    void selectEnLaboratorio() {
        laboratorio.abrir();

        assertEquals(List.of("Novela", "Historia"),
                laboratorio.seleccionarGeneros("Novela", "Historia"));
    }

    @Test
    @DisplayName("CP-S14-14 — Esperar el contador con FluentWait encapsulado")
    void esperaEnLaboratorio() {
        laboratorio.abrir();

        assertEquals("3", laboratorio.contarHasta(3));
    }

    @Test
    @DisplayName("CP-S14-15 — Mostrar un botón oculto")
    void elementoOcultoEnLaboratorio() {
        laboratorio.abrir();
        assertFalse(laboratorio.botonOcultoVisible());

        laboratorio.mostrarBotonOculto();
        assertTrue(laboratorio.botonOcultoVisible());
    }
}
