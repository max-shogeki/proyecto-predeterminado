package pe.edu.iesptecnojuliaca.biblio.selenium;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.testng.TestNG;
import pe.edu.iesptecnojuliaca.biblio.selenium.testng.CicloVidaTestNG;
import pe.edu.iesptecnojuliaca.biblio.selenium.testng.ResumenListener;

import java.net.URL;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Semana 15 — Integración de la suite TestNG con la suite JUnit del proyecto.
 * JUnit inicia el contexto de Spring, publica la URL base y ejecuta el archivo
 * testng.xml mediante su API, comprobando el ciclo de vida y los resultados.
 */
@DisplayName("Semana 15 — Ciclo de vida con TestNG")
@Tag("funcional")
class TestNGSelfTest extends BaseSeleniumTest {

    @Test
    @DisplayName("CP-S15-01 — La suite TestNG ejecuta su ciclo de vida completo")
    void ejecutarSuiteTestNG() throws Exception {
        System.setProperty("biblio.baseUrl", urlBase());
        CicloVidaTestNG.limpiarEventos();
        ResumenListener listener = new ResumenListener();

        URL recurso = getClass().getClassLoader().getResource("testng.xml");
        assertNotNull(recurso, "debe existir src/test/resources/testng.xml");

        TestNG testng = new TestNG();
        testng.setTestSuites(List.of(Path.of(recurso.toURI()).toString()));
        testng.setOutputDirectory("target/testng-output");
        testng.addListener(listener);
        testng.run();

        assertFalse(testng.hasFailure(), "alguna prueba o configuración de TestNG falló");

        // 1 catálogo + 1 búsqueda + 1 sin resultados + 5 datos + 1 excepción + 2 invocaciones
        assertEquals(11, listener.pasadas(),
                "se esperan once invocaciones correctas de TestNG");
        assertEquals(0, listener.fallidas());
        assertEquals(0, listener.omitidas());

        List<String> eventos = CicloVidaTestNG.eventos();
        assertEquals("BeforeSuite", eventos.get(0));
        assertEquals("BeforeClass", eventos.get(1));
        assertEquals("AfterClass", eventos.get(eventos.size() - 2));
        assertEquals("AfterSuite", eventos.get(eventos.size() - 1));

        long antesDeCadaPrueba = eventos.stream().filter("BeforeMethod"::equals).count();
        long despuesDeCadaPrueba = eventos.stream().filter("AfterMethod"::equals).count();
        assertEquals(11, antesDeCadaPrueba, "cada invocación abre su propio navegador");
        assertEquals(antesDeCadaPrueba, despuesDeCadaPrueba,
                "cada navegador abierto debe cerrarse");
        assertTrue(eventos.indexOf("BeforeMethod") > eventos.indexOf("BeforeClass"),
                "BeforeMethod se ejecuta después de BeforeClass");
    }
}
