# Cumplimiento del sílabo 2026-II

**Curso:** Testing y Automatización de Pruebas Funcionales  
**Programa:** Desarrollo de Sistemas de Información — IESTP. “Manuel Núñez Butrón”, Juliaca  
**Sílabo verificado:** `Silabo2026II-TAPF.pdf` (80 horas, 24/08/2026 – 31/12/2026)  
**Fecha de verificación:** 22/12/2026  
**Alcance:** rama `main` (AnimeWorld) y ramas `semana-01` a `semana-16`, además de `testing-syllabus`, `entrega`, `desarrollo` y `respaldo/pre-elevacion`.

## 1. Veredicto resumido

El sílabo consta de 18 sesiones agrupadas en tres indicadores de logro (**C5.IL1**, **C5.IL2**, **C5.IL3**) y cuatro partes de cuatro semanas. La verificación encontró lo siguiente:

- **Las 16 ramas semanales existen, son acumulativas y son ancestros de `main`.** Cada una conserva su carpeta `docs/semana-NN/` con guía, matriz y rúbrica o lista de cotejo. Sin embargo, la evidencia semanal corresponde al proyecto **Biblio** (aplicación de biblioteca), no a AnimeWorld; tras la reescritura de `main` a AnimeWorld esas carpetas ya no están en el árbol de trabajo de `main`.
- **AnimeWorld (`main`) tiene implementadas las técnicas y herramientas del sílabo:** JUnit 5 con JaCoCo, pruebas de integración de API, Postman/Newman, Selenium IDE (proyecto importable), Selenium WebDriver con Chrome y Edge, localizadores tradicionales y relativos, `Select`, esperas, manejo de excepciones, Page Object Model, TestNG con `DataProvider`, pruebas sobre base de datos H2 y pipeline de CI.
- **Resultado de las pruebas reales del 22/12/2026 en `main`:** 55 pruebas JUnit, 0 fallos; 6 solicitudes Newman con 0 fallos; 7 pruebas TestNG con 0 fallos.
- **Cumplimiento global:** las sesiones 3–6 y 8–16 están cubiertas técnicamente en AnimeWorld. Las sesiones 1, 2 y 7 están parcialmente cubiertas (evidencia histórica en Biblio y/o ejecución manual pendiente). Las sesiones 17 (sustentación) y 18 (ingreso de notas) dependen de actividades del estudiante y del docente, fuera del código.

## 2. Indicadores de logro

| Indicador | Descripción del sílabo | Semanas | Evidencia en `main` (AnimeWorld) | Estado |
|---|---|---|---|---|
| **C5.IL1** | Describe técnicas de desarrollo de script en función del proceso formal de pruebas | 1–6 | `docs/pruebas.md`; 55 pruebas JUnit; `pom.xml` con JaCoCo; `testing/postman/` (Postman/Newman ejecutado); `docs/cumplimiento-silabo.md` | Cubierto en lo técnico; faltan en `main` el acta de socialización y el documento del método del camino básico |
| **C5.IL2** | Utiliza herramientas de automatización de acuerdo al desarrollo dirigido por test | 7–13 | `testing/selenium-ide/AnimeWorld.side`; `AnimeWorldUiSeleniumTest`; `NavegadoresSeleniumTest`; `SeleniumTecnicasAvanzadasTest` (RelativeLocator, `Select`, esperas, excepciones) | Cubierto salvo la ejecución manual de Selenium IDE |
| **C5.IL3** | Implementa estrategias de pruebas automatizadas en software con base a patrones de diseño | 14–17 | `pages/BasePage`, `LoginPage`, `HomePage` + `AnimeWorldPageObjectSeleniumTest`; `testing/testng/` (7 pruebas ejecutadas); `BaseDatosIntegrationTest` (8 pruebas) | Cubierto en 14–16; la sesión 17 (sustentación) queda a cargo del estudiante |

## 3. Matriz sesión por sesión

Leyenda: **Cubierto** = existe artefacto y se verificó su funcionamiento en `main`; **Parcial** = existe antecedente o falta ejecución/documento; **Pendiente/No aplica** = depende de una actividad externa al repositorio.

| Sem. | Tema del sílabo | Indicador | Instrumento | Evidencia en rama semanal (Biblio) | Evidencia en `main` (AnimeWorld) | Estado |
|---:|---|---|---|---|---|---|
| 1 | Socialización del sílabo; introducción a QA, QC y Testing | Identifica aspectos básicos de la unidad | Acta de socialización | `semana-01`: acta, introducción QA/QC/Testing, plan de calidad, rúbrica | Este documento; `README.md` con datos del curso | Parcial: el acta solo está en la rama `semana-01` (Biblio); no hay acta de AnimeWorld |
| 2 | Fundamentos y diseño de pruebas; casos de prueba; método del camino básico | Identifica pruebas automatizadas desde requerimientos | Lista de cotejo | `semana-02`: fundamentos, matriz de casos, camino básico, lista de cotejo | `docs/pruebas.md` con matriz de escenarios; 55 casos automatizados | Parcial: falta en `main` el documento específico del camino básico |
| 3 | Diseño de pruebas unitarias; caja blanca; cobertura | Aplica caja blanca al diseño de pruebas unitarias | Rúbrica | `semana-03`: caja blanca y cobertura, matriz | `pom.xml` con `jacoco-maven-plugin` 0.8.16 (`prepare-agent` + `report`); reporte `target/site/jacoco/index.html`; `JikanServiceTest`, `ListaServiceTest` | Cubierto en lo técnico; la matriz de caja blanca no está en `main` |
| 4 | Pruebas unitarias; JUnit, anotaciones y aserciones | Implementa pruebas unitarias con JUnit | Rúbrica | `semana-04`: guía JUnit, matriz | 55 pruebas JUnit 5 ejecutadas; `JikanServiceTest` (5), `ListaServiceTest` (8, con parametrizadas) y pruebas de integración | Cubierto |
| 5 | Pruebas de integración; API y peticiones; Postman | Implementa diseño de pruebas de integración con Postman | Rúbrica | `semana-05`: colección Postman, matriz | `testing/postman/AnimeWorld.postman_collection.json` (6 solicitudes); `testing/postman/README.md` | Cubierto |
| 6 | Postman y automatización con Newman | Implementa pruebas de integración automatizadas con Postman/Newman | Rúbrica | `semana-06`: Newman y datos CSV | `testing/postman/package.json`, `run-newman.ps1`; ejecución real: 6 solicitudes, 6 aserciones, 0 fallos | Cubierto |
| 7 | Pruebas funcionales; Selenium IDE | Identifica automatización con Selenium IDE | Rúbrica | `semana-07`: Selenium IDE, suite `.side` de Biblio | `testing/selenium-ide/AnimeWorld.side` (1 escenario, 8 comandos, login demo) | Parcial: archivo listo, ejecución manual en Selenium IDE pendiente |
| 8 | Selenium WebDriver; configuración y cross browser | Instala Selenium WebDriver para scripts funcionales | Lista de cotejo | `semana-08`: DriverFactory, cross browser | Selenium 4 + Chrome/Edge headless; `NavegadoresSeleniumTest` (2 casos parametrizados, ejecutado); `AnimeWorldUiSeleniumTest` (4) | Cubierto |
| 9 | Localizadores tradicionales y selectores básicos | Identifica elementos DOM e implementa iteraciones | Rúbrica | `semana-09`: localizadores y elementos | `AnimeWorldUiSeleniumTest` y `SeleniumTecnicasAvanzadasTest` con `By.id`, `By.cssSelector`, búsqueda e iteración | Cubierto |
| 10 | Interacción con elementos del DOM | Implementa iteraciones e interacciones | Rúbrica | `semana-10`: interacciones DOM | `SeleniumTecnicasAvanzadasTest` (escribir, seleccionar, enviar); UI tests de login, favoritos, lista, perfil y admin | Cubierto |
| 11 | Localizadores relativos y `Select` | Implementa estrategias avanzadas de localización | Rúbrica | `semana-11`: relativos y `Select` | `SeleniumTecnicasAvanzadasTest.localizadoresRelativosYSelectPermitenFiltrarElCatalogo` (`RelativeLocator.below`/`near`, `Select`) | Cubierto |
| 12 | Esperas implícitas, explícitas y fluidas | Implementa manejo de esperas | Rúbrica | `semana-12`: esperas | `SeleniumTecnicasAvanzadasTest.esperasExplicitaYFluidaSincronizanLaCargaDeLaPagina` (`WebDriverWait`, `FluentWait` 250 ms, implícita en 0); esperas en UI tests | Cubierto |
| 13 | Manejo de excepciones en Selenium | Implementa manejo de excepciones | Rúbrica | `semana-13`: excepciones | `SeleniumTecnicasAvanzadasTest.manejoDeExcepcionesInformaElementosAusentesYTimeouts` (`NoSuchElementException`, `TimeoutException`, visibilidad) | Cubierto |
| 14 | Patrones de diseño; Page Object Model | Aplica patrones de diseño en pruebas | Rúbrica | `semana-14`: POM | `pages/BasePage`, `LoginPage`, `HomePage`; `AnimeWorldPageObjectSeleniumTest` (1, ejecutado) | Cubierto |
| 15 | Ciclo de vida TestNG; `DataProvider`; aislamiento | Aplica ciclo de vida basado en TestNG | Rúbrica | `semana-15`: ciclo de vida TestNG, DataProvider | `testing/testng/` con TestNG 7.11, anotaciones `@BeforeSuite`/`@BeforeClass`/`@BeforeMethod`/`@Test`/`@AfterMethod`/`@AfterClass`/`@AfterSuite`, `@DataProvider` de 6 rutas; ejecución real: 7 pruebas, 0 fallos | Cubierto |
| 16 | Aislamiento de datos; pruebas basadas en datos; base de datos | Implementa validación de datos para integridad | Rúbrica | `semana-16`: esquema, JDBC, `@Sql`, `BaseDatosTest` | `BaseDatosIntegrationTest` (8 pruebas, H2 en memoria, `@Transactional`, restricciones únicas, idempotencia, borrado coherente); `DataInitializer`; `docs/base-datos.md` | Cubierto |
| 17 | Proyecto final: sustentación | Sustenta la automatización de una aplicación web | Rúbrica | Guía de presentación en rama `entrega` (Biblio) | `README.md`, `docs/`, suites JUnit/Newman/TestNG, este documento | Pendiente de sustentación por el estudiante |
| 18 | Ingreso de notas al sistema | — | Registro | — | — | No aplica al repositorio (actividad administrativa del docente) |

## 4. Instrumentos de evaluación

| Instrumento | Sesiones | Cantidad en el sílabo | Ubicación verificada |
|---|---|---:|---|
| Acta de socialización | 1 | 1 | Rama `semana-01` (`docs/semana-01/acta-socializacion.md`); no está en `main` |
| Lista de cotejo | 2, 8 | 2 | Ramas `semana-02` y `semana-08` (`docs/semana-NN/lista-cotejo.md`); no están en `main` |
| Rúbrica | 3–7, 9–17 | 13 | Ramas `semana-03` a `semana-07` y `semana-09` a `semana-16` (`docs/semana-NN/rubrica.md`); la sesión 17 no tiene rúbrica propia en `main` |

Conclusión: los instrumentos existen en las ramas semanales del proyecto Biblio, pero **no fueron replicados como documentos en el árbol de `main` de AnimeWorld**. Para una entrega que evalúe el portafolio sobre AnimeWorld, conviene copiarlos/adaptarlos o dejar constancia de que Biblio fue el proyecto integrador de las semanas 1–16.

## 5. Pruebas reales ejecutadas el 22/12/2026

### 5.1 Suite JUnit 5 (Maven)

Comando: `.\mvnw.cmd clean test`

```text
AnimeWorldApiIntegrationTest       17  (0 fallos)
AnimeWorldPageObjectSeleniumTest    1  (0 fallos)
AnimeWorldUiSeleniumTest            4  (0 fallos)
NavegadoresSeleniumTest             2  (0 fallos)  Chrome y Edge headless
SeleniumTecnicasAvanzadasTest       3  (0 fallos)
BaseDatosIntegrationTest            8  (0 fallos)
SeguridadIntegrationTest            7  (0 fallos)
JikanServiceTest                    5  (0 fallos)
ListaServiceTest                    8  (0 fallos)
Total                              55  (0 fallos, 0 errores, 0 omitidas) - BUILD SUCCESS
```

También se generó el reporte JaCoCo en `target/site/jacoco/index.html`.

### 5.2 Postman / Newman

Aplicación empaquetada y levantada en `http://localhost:8080`; comando `npm run test:api` dentro de `testing/postman`:

```text
requests: 6 ejecutadas, 0 fallidas
test-scripts: 6, 0 fallidas
assertions: 6, 0 fallidas
exit=0, informe en testing/postman/reports/newman-report.json
```

Se corrigió la colección original: las variables locales `const data` chocaban con la variable `data` reservada por Newman y se renombraron a `const resp`; tras el ajuste pasaron CSRF, login demo, sesión, catálogo, validación 409 y autorización 403.

### 5.3 TestNG con DataProvider

Comando: `.\mvnw.cmd -f testing\testng\pom.xml test` con la aplicación en `http://localhost:8080`:

```text
Tests run: 7, Failures: 0, Errors: 0, Skipped: 0 -- in TestSuite
BUILD SUCCESS
```

Incluye seis rutas del `@DataProvider` y la búsqueda «Frieren».

### 5.4 Verificación de la aplicación empaquetada y base persistente

Con el JAR en el puerto 8080 se verificó el catálogo completo: 125 fichas, 3,110 episodios, 1,000 personajes, 1,284 elementos de galería, 615 relaciones, 175 premios y 2,660 imágenes locales con 0 fallos. La lista del usuario `demo` en la base persistente local muestra 7 entradas porque conserva 6 de la semilla más 1 entrada añadida previamente en esa base; no es un defecto de la siembra.

### 5.5 Evidencia histórica de `semana-16` (Biblio)

La ejecución registrada en la rama `semana-16` sobre Biblio dio 132 pruebas JUnit con **1 fallo**: `TestNGSelfTest.ejecutarSuiteTestNG` (la suite TestNG interna obtuvo 10 aciertos de 11 invocaciones). Ese proyecto no es el vigente y no se ejecutaron allí Newman ni Selenium IDE; se deja constancia para no presentar como verificado lo que no lo está.

## 6. Brechas y acciones recomendadas

| Brecha | Impacto | Acción sugerida |
|---|---|---|
| La evidencia semanal 1–16 y las rúbricas están en Biblio, no en AnimeWorld | El portafolio por semanas no corresponde al proyecto actual | Adaptar `docs/semana-NN/` a AnimeWorld o declarar formalmente que Biblio fue el proyecto de las semanas y AnimeWorld el proyecto final |
| No están en `main` el acta de socialización, la lista de cotejo de la sesión 2 y el documento del camino básico | Sesiones 1–3 parcialmente documentadas | Incorporar esos instrumentos a `docs/` o enlazarlos desde esta matriz |
| Selenium IDE no se ejecutó | Sesión 7 sin evidencia de ejecución real | Importar `testing/selenium-ide/AnimeWorld.side`, ejecutar el escenario demo y guardar la captura del resultado |
| El pipeline `.github/workflows/syllabus-tests.yml` no se ha ejecutado en GitHub Actions | Integración continua no verificada en remoto | Publicar `main` y revisar la ejecución del workflow; corregir si falla |
| Sesión 17 (sustentación) y sesión 18 (notas) | Dependen de actividades presenciales/administrativas | Preparar la sustentación con `README.md`, `docs/pruebas.md` y esta matriz; el ingreso de notas lo realiza el docente |
| 1 fallo histórico en la suite TestNG interna de Biblio (`semana-16`) | Antecedente no limpio en el proyecto anterior | No afecta a AnimeWorld, donde TestNG ejecutó 7/7; si se presenta Biblio, corregir `TestNGSelfTest` |

## 7. Conclusión

AnimeWorld cumple con los contenidos y las herramientas exigidos por el sílabo 2026-II: las 55 pruebas JUnit, las 6 solicitudes Newman y las 7 pruebas TestNG del 22/12/2026 lo respaldan, junto con los artefactos POM, Selenium avanzado, base de datos y CI. El cumplimiento no es total en el plano documental: las evidencias semanales 1–16 y los instrumentos de evaluación pertenecen a las ramas del proyecto Biblio, y quedan pendientes la ejecución manual de Selenium IDE, la primera ejecución del pipeline en GitHub Actions y la sustentación del estudiante.
