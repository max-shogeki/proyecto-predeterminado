# Cumplimiento del sílabo 2026-II

**Curso:** Testing y Automatización de Pruebas Funcionales  
**Programa:** Desarrollo de Sistemas de Información — IESTP. “Manuel Núñez Butrón”, Juliaca  
**Sílabo verificado:** `Silabo2026II-TAPF.pdf` (80 horas, 24/08/2026 – 31/12/2026)  
**Fecha de verificación:** 22/12/2026  
**Alcance:** rama `main` (AnimeWorld), ramas `semana-01` a `semana-16`, `testing-syllabus`, `entrega`, `desarrollo` y `respaldo/pre-elevacion`.

## 1. Veredicto resumido

El sílabo consta de 18 sesiones agrupadas en tres indicadores de logro (**C5.IL1**, **C5.IL2**, **C5.IL3**) y cuatro partes de cuatro semanas. La verificación encontró lo siguiente:

- **Las 16 ramas semanales existen, son acumulativas y son ancestros de `main`.** Conservan la evidencia histórica del proyecto **Biblio** en `docs/semana-NN/`. El árbol de `main` (AnimeWorld) incorpora ahora su propio portafolio adaptado en `docs/semana-01/` a `docs/semana-17/`, con guía, matriz e instrumento de evaluación en cada carpeta.
- **AnimeWorld (`main`) implementa y verificó las técnicas y herramientas del sílabo:** JUnit 5 con JaCoCo, pruebas de integración de API, Postman/Newman, Selenium IDE con `selenium-side-runner`, Selenium WebDriver con Chrome y Edge, localizadores tradicionales y relativos, `Select`, esperas, manejo de excepciones, Page Object Model, TestNG con `DataProvider`, pruebas sobre base de datos H2 y pipeline de CI.
- **Resultado de las pruebas reales del 22/12/2026 en `main`:** 56 pruebas JUnit, 0 fallos; 6 solicitudes Newman con 0 fallos; 7 pruebas TestNG con 0 fallos; 1 escenario Selenium IDE aprobado. Cobertura JaCoCo: 93.3 % instrucciones, 64.0 % ramas, 89.3 % líneas.
- **Integración continua:** el workflow `.github/workflows/syllabus-tests.yml` finalizó con éxito en GitHub Actions (`run 51373412580`, rama `main`, commit `46dc925`).
- **Cumplimiento global:** las sesiones 1–16 están cubiertas en `main` con evidencia documental y ejecución real. La sesión 17 cuenta con la guía de sustentación y toda la evidencia técnica, pero **la sustentación oral corresponde al estudiante**; la sesión 18 (ingreso de notas) es una actividad administrativa del docente.

## 2. Indicadores de logro

| Indicador | Descripción del sílabo | Semanas | Evidencia en `main` (AnimeWorld) | Estado |
|---|---|---|---|---|
| **C5.IL1** | Describe técnicas de desarrollo de script en función del proceso formal de pruebas | 1–6 | `docs/semana-01` a `semana-06`; `docs/pruebas.md`; 56 pruebas JUnit; JaCoCo; `testing/postman/` (Newman ejecutado) | Cubierto |
| **C5.IL2** | Utiliza herramientas de automatización de acuerdo al desarrollo dirigido por test | 7–13 | `testing/selenium-ide/` (ejecutado con evidencia); `AnimeWorldUiSeleniumTest`; `NavegadoresSeleniumTest`; `SeleniumTecnicasAvanzadasTest`; `docs/semana-07` a `semana-13` | Cubierto |
| **C5.IL3** | Implementa estrategias de pruebas automatizadas en software con base a patrones de diseño | 14–17 | `pages/BasePage`, `LoginPage`, `HomePage` + `AnimeWorldPageObjectSeleniumTest`; `testing/testng/` (7 pruebas ejecutadas); `BaseDatosIntegrationTest`; `docs/sustentacion.md`; `docs/semana-14` a `semana-17` | Cubierto en 14–16; sesión 17 lista para sustentar |

## 3. Matriz sesión por sesión

Leyenda: **Cubierto** = existe artefacto en `main`, instrumento y verificación; **Parcial** = documentación lista pero depende de una actividad externa; **No aplica** = actividad administrativa.

| Sem. | Tema del sílabo | Indicador | Instrumento en `main` | Evidencia en `main` (AnimeWorld) | Estado |
|---:|---|---|---|---|---|
| 1 | Socialización del sílabo; introducción a QA, QC y Testing | Identifica aspectos básicos de la unidad | [Acta de socialización](semana-01/acta-socializacion.md) | [Semana 01](semana-01/README.md): acta, conceptos QA/QC/Testing, estrategia de calidad | Cubierto (firmas al imprimir) |
| 2 | Fundamentos y diseño de pruebas; casos de prueba; método del camino básico | Identifica pruebas automatizadas desde requerimientos | [Lista de cotejo](semana-02/lista-cotejo.md) | [Semana 02](semana-02/README.md): diseño de casos, camino básico sobre `ListaService.guardar`; `docs/pruebas.md` | Cubierto |
| 3 | Diseño de pruebas unitarias; caja blanca; cobertura | Aplica caja blanca al diseño de pruebas unitarias | [Rúbrica](semana-03/rubrica.md) | [Semana 03](semana-03/README.md): JaCoCo 0.8.16; 93.3 % instrucciones, 64.0 % ramas, 89.3 % líneas; `JikanServiceTest`, `ListaServiceTest` | Cubierto |
| 4 | Pruebas unitarias; JUnit, anotaciones y aserciones | Implementa pruebas unitarias con JUnit | [Rúbrica](semana-04/rubrica.md) | [Semana 04](semana-04/README.md): 56 pruebas JUnit 5, parametrizadas y con aserciones | Cubierto |
| 5 | Pruebas de integración; API y peticiones; Postman | Implementa diseño de pruebas de integración con Postman | [Rúbrica](semana-05/rubrica.md) | [Semana 05](semana-05/README.md): colección Postman de 6 solicitudes; 17 pruebas de API y 7 de seguridad | Cubierto |
| 6 | Postman y automatización con Newman | Implementa pruebas de integración automatizadas con Postman/Newman | [Rúbrica](semana-06/rubrica.md) | [Semana 06](semana-06/README.md): `npm run test:api`; 6 solicitudes, 6 aserciones, 0 fallos | Cubierto |
| 7 | Pruebas funcionales; Selenium IDE | Identifica automatización con Selenium IDE | [Rúbrica](semana-07/rubrica.md) | [Semana 07](semana-07/README.md): `AnimeWorld.side` ejecutado con `selenium-side-runner`; 1 prueba aprobada; evidencias en `testing/selenium-ide/evidencias/` | Cubierto |
| 8 | Selenium WebDriver; configuración y cross browser | Instala Selenium WebDriver para scripts funcionales | [Lista de cotejo](semana-08/lista-cotejo.md) | [Semana 08](semana-08/README.md): Selenium 4; `NavegadoresSeleniumTest` (Chrome y Edge); 10 pruebas Selenium en total | Cubierto |
| 9 | Localizadores tradicionales y selectores básicos | Identifica elementos DOM e implementa iteraciones | [Rúbrica](semana-09/rubrica.md) | [Semana 09](semana-09/README.md): `LoginPage`, `HomePage`, `AnimeWorldUiSeleniumTest` con `By.id` y CSS | Cubierto |
| 10 | Interacción con elementos del DOM | Implementa iteraciones e interacciones | [Rúbrica](semana-10/rubrica.md) | [Semana 10](semana-10/README.md): `BasePage.click/type`, `Select`, flujos E2E de registro, favoritos, lista, perfil y admin | Cubierto |
| 11 | Localizadores relativos y `Select` | Implementa estrategias avanzadas de localización | [Rúbrica](semana-11/rubrica.md) | [Semana 11](semana-11/README.md): `RelativeLocator.below`/`near`, `Select` en `SeleniumTecnicasAvanzadasTest` | Cubierto |
| 12 | Esperas implícitas, explícitas y fluidas | Implementa manejo de esperas | [Rúbrica](semana-12/rubrica.md) | [Semana 12](semana-12/README.md): `WebDriverWait`, `FluentWait` 250 ms, implícita en 0; `BasePage.wait` | Cubierto |
| 13 | Manejo de excepciones en Selenium | Implementa manejo de excepciones | [Rúbrica](semana-13/rubrica.md) | [Semana 13](semana-13/README.md): `NoSuchElementException`, `TimeoutException`, `StaleElementReferenceException`; nota sobre `ElementNotVisibleException` | Cubierto |
| 14 | Patrones de diseño; Page Object Model | Aplica patrones de diseño en pruebas | [Rúbrica](semana-14/rubrica.md) | [Semana 14](semana-14/README.md): `pages/BasePage`, `LoginPage`, `HomePage`; prueba POM ejecutada | Cubierto |
| 15 | Ciclo de vida TestNG; `DataProvider`; aislamiento | Aplica ciclo de vida basado en TestNG | [Rúbrica](semana-15/rubrica.md) | [Semana 15](semana-15/README.md): suite independiente TestNG 7.11 con ciclo de vida y `@DataProvider`; 7 pruebas, 0 fallos | Cubierto |
| 16 | Aislamiento de datos; pruebas basadas en datos; base de datos | Implementa validación de datos para integridad | [Rúbrica](semana-16/rubrica.md) | [Semana 16](semana-16/README.md): `BaseDatosIntegrationTest` (8), H2 en memoria, `@Transactional`, restricciones e idempotencia | Cubierto |
| 17 | Proyecto final: sustentación | Sustenta la automatización de una aplicación web | [Rúbrica](semana-17/rubrica.md) | [Semana 17](semana-17/README.md) y [Guía de sustentación](sustentacion.md); guion, demo y resultados reales | Parcial: documentación lista, sustentación oral pendiente |
| 18 | Ingreso de notas al sistema | — | — | — | No aplica al repositorio (actividad del docente) |

## 4. Instrumentos de evaluación

| Instrumento | Sesiones | Cantidad | Ubicación en `main` |
|---|---|---:|---|
| [Acta de socialización](semana-01/acta-socializacion.md) | 1 | 1 | `docs/semana-01/acta-socializacion.md` |
| [Lista de cotejo](semana-02/lista-cotejo.md) | 2, 8 | 2 | `docs/semana-02/lista-cotejo.md`, `docs/semana-08/lista-cotejo.md` |
| [Rúbricas](semana-03/rubrica.md) | 3–7, 9–17 | 14 | `docs/semana-NN/rubrica.md` (semanas 3, 4, 5, 6, 7, 9, 10, 11, 12, 13, 14, 15, 16 y 17) |

Las ramas históricas `semana-01` a `semana-16` conservan además sus propios instrumentos del proyecto Biblio. En `main` todos los instrumentos están adaptados a AnimeWorld y referencian evidencia verificable.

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
Total                              56  (0 fallos, 0 errores, 0 omitidas) - BUILD SUCCESS
```

Cobertura JaCoCo (`target/site/jacoco/index.html`): 93.3 % instrucciones, 64.0 % ramas, 89.3 % líneas y 86.6 % métodos.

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

### 5.4 Selenium IDE con selenium-side-runner

Comando: `cd testing\selenium-ide; npm install; npm run test:ide` con la aplicación en `http://localhost:8080`:

```text
PASS
Running suite Flujos básicos de autenticación
  √ Running test Inicio de sesión demo (4533 ms)
Test Suites: 1 passed, 1 total
Tests:       1 passed, 1 total
```

Evidencias guardadas en `testing/selenium-ide/evidencias/ejecucion-2026-12-22.txt` y `resultado-2026-12-22.json`. Se cambió `assertLocation` por `assertTitle` y se ajustó `assertText` al span del nombre de usuario para compatibilidad con Selenium IDE y `selenium-side-runner`.

### 5.5 Verificación de la aplicación empaquetada y base persistente

Con el JAR en el puerto 8080 se verificó el catálogo completo: 125 fichas, 3,110 episodios, 1,000 personajes, 1,284 elementos de galería, 615 relaciones, 175 premios y 2,660 imágenes locales con 0 fallos. La lista del usuario `demo` en la base persistente local muestra 7 entradas porque conserva 6 de la semilla más 1 entrada añadida previamente en esa base; no es un defecto de la siembra.

### 5.6 Integración continua

El workflow `.github/workflows/syllabus-tests.yml` se ejecutó en GitHub Actions sobre `main` (run `51373412580`, commit `46dc925`) y finalizó en **success**: descarga, Java 21, Chrome, Node, JUnit, empaquetado, arranque del JAR, TestNG, Newman, Selenium IDE y publicación de reportes. Las ejecuciones anteriores de la rama `testing-syllabus` fallaban en el paso de JUnit; quedaron superadas por las correcciones integradas en `main`.

### 5.7 Evidencia histórica de `semana-16` (Biblio)

La ejecución registrada en la rama `semana-16` sobre Biblio dio 132 pruebas JUnit con **1 fallo**: `TestNGSelfTest.ejecutarSuiteTestNG` (la suite TestNG interna obtuvo 10 aciertos de 11 invocaciones). Ese proyecto no es el vigente y se conserva solo como antecedente histórico; no afecta a AnimeWorld, donde TestNG aprobó 7/7.

## 6. Brechas y acciones pendientes

| Brecha | Impacto | Acción |
|---|---|---|
| Sustentación oral (sesión 17) | Depende del estudiante | Presentar con `docs/sustentacion.md`; firmar la rúbrica de `docs/semana-17/rubrica.md` |
| Ingreso de notas (sesión 18) | Actividad administrativa | El docente registra las notas en el sistema institucional |
| Firma del acta de socialización | Documento formal | Completar nombres y firmas en `docs/semana-01/acta-socializacion.md` al imprimir o entregar |
| 1 fallo histórico en la suite TestNG interna de Biblio (`semana-16`) | Solo afecta al proyecto anterior | No presente Biblio como suite vigente; si se muestra, señalar que AnimeWorld lo reemplazó y que su TestNG pasa 7/7 |

## 7. Conclusión

AnimeWorld cumple con los contenidos, instrumentos y herramientas exigidos por el sílabo 2026-II. Las sesiones 1–16 están documentadas y verificadas en `main`; las pruebas reales (56 JUnit, 6 Newman, 7 TestNG y 1 Selenium IDE, todas sin fallos) y el pipeline de CI en verde respaldan el cumplimiento técnico. Queda pendiente la sustentación oral del estudiante (sesión 17), el ingreso de notas (sesión 18) y completar las firmas del acta.
