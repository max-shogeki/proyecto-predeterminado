# Ciclo de vida de pruebas con TestNG

## 1. Por qué TestNG además de JUnit

JUnit 5 resuelve bien las pruebas unitarias y de integración del proyecto. TestNG aporta:

- Ciclo de vida con **niveles de suite, clase y método** (`@BeforeSuite`, `@BeforeClass`, `@BeforeMethod`).
- **Agrupación** de pruebas (`groups`) para ejecutar subconjuntos (humo, regresión, datos).
- **Dependencias** entre métodos (`dependsOnMethods`).
- **`DataProvider`** para pruebas basadas en datos.
- **Repetición** de una prueba (`invocationCount`) y **timeout** propio (`timeOut`).
- **Listas de oyentes** (`ITestListener`) para reportes y métricas.

En Biblio conviven ambas tecnologías: la suite JUnit ejecuta la mayoría de las pruebas y un puente JUnit lanza la suite TestNG desde `testng.xml`, de modo que `./mvnw test` ejecuta todo con un solo comando.

## 2. Orden del ciclo de vida

```text
@BeforeSuite
  @BeforeClass
    @BeforeMethod
      @Test (invocación 1)
    @AfterMethod

    @BeforeMethod
      @Test (invocación 2)
    @AfterMethod
    ...
  @AfterClass
@AfterSuite
```

En `CicloVidaTestNG` cada paso se registra en una lista estática y `TestNGSelfTest` comprueba el orden:

```java
@BeforeSuite(alwaysRun = true)
public void antesDeLaSuite() { EVENTOS.add("BeforeSuite"); }

@BeforeMethod(alwaysRun = true)
public void abrirNavegador() {
    EVENTOS.add("BeforeMethod");
    driver = DriverFactory.crear("chrome");
    driver.get(System.getProperty("biblio.baseUrl") + "/");
}

@AfterMethod(alwaysRun = true)
public void cerrarNavegador() {
    EVENTOS.add("AfterMethod");
    if (driver != null) { driver.quit(); driver = null; }
}
```

Resultado esperado y verificado:

```text
BeforeSuite, BeforeClass, BeforeMethod × 11, AfterMethod × 11, AfterClass, AfterSuite
```

`alwaysRun = true` garantiza que la limpieza se ejecute aunque una prueba falle.

## 3. Aislamiento

| Nivel | Estrategia aplicada |
|---|---|
| Método | Navegador nuevo por invocación (`@BeforeMethod`) y `driver.quit()` (`@AfterMethod`) |
| Datos | `DataProvider` con filas independientes; sin estado compartido entre invocaciones |
| Sesión | La URL base se inyecta con la propiedad del sistema `biblio.baseUrl` |
| Orden | `priority` solo define el orden; las dependencias reales se declaran con `dependsOnMethods` |

Cerrar el navegador en cada método evita cookies, sesiones y caché residuales, el origen más común de fallos intermitentes.

## 4. `DataProvider`

```java
@DataProvider(name = "prestamos")
public Object[][] prestamos() {
    return new Object[][]{
            {"1", "2", "0", "AUTORIZADO"},
            {"1", "1", "2", "AUTORIZADO"},
            {"2", "1", "0", "DENEGADO"},
            {"1", "0", "0", "DENEGADO"},
            {"3", "1", "3", "DENEGADO"}
    };
}

@Test(dataProvider = "prestamos", groups = {"datos", "regresion"})
public void evaluarPrestamo(String idEstudiante, String stock, String activos, String esperado) {
    // ... completa el formulario y espera el resultado ...
    Assert.assertTrue(resultado.contains(esperado));
}
```

Cada fila produce una **invocación independiente** con su propio navegador. La regla de negocio validada es: stock mayor que cero, lector activo y menos de tres préstamos vigentes.

## 5. Grupos, prioridad y dependencias

```java
@Test(groups = {"humo"}, priority = 2, dependsOnMethods = "catalogoMuestraTresLibros")
public void buscarLibro() { ... }
```

| Atributo | Uso en Biblio |
|---|---|
| `groups` | `humo` (flujo básico), `regresion` (casos negativos y datos), `datos` (`DataProvider`) |
| `priority` | Orden de ejecución dentro de la clase (menor primero) |
| `dependsOnMethods` | `buscarLibro` falla si el catálogo no cargó |
| `timeOut` | `buscarSinResultados` aborta a los 15 s |
| `expectedExceptions` | `elementoInexistente` espera `NoSuchElementException` |
| `invocationCount` | `modalSeAbreYCierra` se ejecuta dos veces |

## 6. Suite declarativa

[`testng.xml`](../../src/test/resources/testng.xml):

```xml
<suite name="biblio-funcional" verbose="1">
    <test name="ciclo-de-vida">
        <groups>
            <run>
                <include name="humo"/>
                <include name="regresion"/>
                <include name="datos"/>
            </run>
        </groups>
        <classes>
            <class name="pe.edu.iesptecnojuliaca.biblio.selenium.testng.CicloVidaTestNG"/>
        </classes>
    </test>
</suite>
```

Ejecución desde JUnit:

```java
TestNG testng = new TestNG();
testng.setTestSuites(List.of(Path.of(recurso.toURI()).toString()));
testng.setOutputDirectory("target/testng-output");
testng.addListener(listener);
testng.run();
assertFalse(testng.hasFailure());
assertEquals(11, listener.pasadas());
```

La suite también puede ejecutarse por separado con el runner de TestNG si se agrega el plugin de Surefire correspondiente; en este proyecto se prefiere el puente JUnit para no fragmentar el comando de ejecución.

## 7. Listeners

`ResumenListener` implementa `ITestListener`:

```java
@Override public void onTestSuccess(ITestResult r) { pasadas++; }
@Override public void onTestFailure(ITestResult r) { fallidas++; }
@Override public void onTestSkipped(ITestResult r)  { omitidas++; }
```

Los listeners permiten:

- Adjuntar capturas de pantalla en el momento del fallo.
- Publicar métricas en un sistema externo.
- Generar reportes propios sin depender del formato por defecto.

## 8. Problemas encontrados y solución

| Problema | Causa | Solución |
|---|---|---|
| `getPassedTests()` no compila | TestNG 7 eliminó esos métodos de `TestNG` | Contar resultados con `ITestListener` y usar `hasFailure()` |
| JUnit Platform no descubre pruebas al agregar TestNG | El launcher y el motor Jupiter quedaban desalineados | Declarar `junit-platform-launcher` (versión gestionada, 6.0.3) y fijar el proveedor `surefire-junit-platform` |
| Una invocación del `DataProvider` fallaba | Se usaba el estudiante `99`, ausente del `<select>` | Sustituir por una fila válida: estudiante `3` con tres préstamos (denegado) |
| Los reportes TestNG no se generaban | `setUseDefaultListeners(false)` | Dejar los listeners por defecto y escribir en `target/testng-output` |

## 9. Comparación JUnit 5 ↔ TestNG

| Aspecto | JUnit 5 | TestNG |
|---|---|---|
| Antes de la suite | `@BeforeAll` (por clase) | `@BeforeSuite` (global) |
| Antes de cada método | `@BeforeEach` | `@BeforeMethod` |
| Datos | `@ParameterizedTest` + `@MethodSource` | `@DataProvider` |
| Grupos | `@Tag` | `groups` |
| Dependencias | No nativas | `dependsOnMethods` |
| Repetición | `@RepeatedTest` | `invocationCount` |
| Timeout | `@Timeout` | `timeOut` |
| Excepción esperada | `assertThrows` | `expectedExceptions` |
| Reportes | Surefire / JaCoCo | `test-output` propio |

## 10. Buenas prácticas

1. Abrir y cerrar el navegador por método de prueba para garantizar aislamiento.
2. Usar `alwaysRun = true` en la limpieza.
3. Mantener los `DataProvider` con datos legibles y ligados a la regla de negocio.
4. No abusar de `dependsOnMethods`: si dos pruebas dependen, quizá sean una sola.
5. Nombrar los grupos por propósito (`humo`, `regresion`), no por autor.
6. Ubicar los reportes en `target/` para no versionar artefactos.
7. Documentar el orden del ciclo de vida con una prueba que lo verifique.
