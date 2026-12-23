# Guía de sustentación — AnimeWorld

**Curso:** Testing y Automatización de Pruebas Funcionales (2026-II)  
**Proyecto final:** AnimeWorld — Spring Boot 4 / Java 21  
**Sesión:** 17 (sustentación de la automatización de una aplicación web)  
**Duración sugerida:** 15 minutos de exposición + demostración y preguntas

## 1. Preparación previa

1. Tener JDK 21 configurado (`JAVA_HOME`).
2. Tener Google Chrome instalado; Microsoft Edge es opcional para el caso cross browser.
3. Tener Node.js disponible solo si se ejecutarán Newman y `selenium-side-runner`.
4. Desde la raíz del repositorio, empaquetar la aplicación:

```powershell
.\mvnw.cmd -q -DskipTests package
java -jar target\animeworld-1.0.0.jar
```

5. Abrir <http://localhost:8080> y comprobar que responde.
6. Tener abiertas las evidencias clave: `docs/cumplimiento-silabo.md`, `docs/pruebas.md`, `README.md` y `docs/sustentacion.md`.

Credenciales de demostración:

| Rol | Usuario | Contraseña |
|---|---|---|
| Administrador | `admin` | `Admin123!` |
| Usuario | `demo` | `Demo123!` |

## 2. Guion de 15 minutos

| Minuto | Contenido | Evidencia |
|---|---|---|
| 0–2 | Presentación de AnimeWorld, curso y sílabo: 125 animes, 18 géneros, 55 pruebas JUnit, identidad visual oscura y portada editorial. | `README.md`, `docs/cumplimiento-silabo.md` |
| 2–5 | Estrategia de calidad, indicadores C5.IL1–C5.IL3, pruebas unitarias, cobertura JaCoCo y caja blanca. | `docs/pruebas.md`, `docs/semana-03/README.md`, `docs/semana-04/README.md`, `target/site/jacoco/index.html` |
| 5–7 | Integración de API: colección Postman ejecutada con Newman y suite TestNG con `DataProvider`. | `testing/postman/`, `testing/testng/`, `docs/semana-05` a `semana-06`, `semana-15` |
| 7–10 | Pruebas funcionales: Selenium IDE, WebDriver en Chrome y Edge, localizadores relativos, `Select`, esperas, excepciones y Page Object Model. | `testing/selenium-ide/`, `AnimeWorldUiSeleniumTest`, `NavegadoresSeleniumTest`, `SeleniumTecnicasAvanzadasTest`, `pages/` |
| 10–12 | Base de datos H2, aislamiento transaccional, idempotencia y pipeline de integración continua. | `BaseDatosIntegrationTest`, `docs/base-datos.md`, `.github/workflows/syllabus-tests.yml` |
| 12–15 | Demostración en vivo, cierre, brechas honestas y preguntas. | Aplicación en ejecución y esta guía |

## 3. Demostración en vivo

### 3.1 Aplicación

- Abrir `http://localhost:8080`: portada editorial con hero, cifras del catálogo, secciones numeradas y 18 géneros.
- Abrir `http://localhost:8080/explorar.html`: buscar «Frieren» y mostrar filtros.
- Abrir una ficha (por ejemplo la de Frieren) y señalar la información en español, episodios, personajes, galería y reseñas.
- Iniciar sesión con `demo` y mostrar favoritos y Mi lista; opcionalmente iniciar sesión con `admin` y abrir el panel.

### 3.2 Suites de prueba

La aplicación debe estar levantada en `http://localhost:8080` para las suites externas.

```powershell
# Suite JUnit completa (55 pruebas, incluye Selenium y base de datos)
.\mvnw.cmd clean test

# Postman con Newman (6 solicitudes)
cd testing\postman
npm install
npm run test:api
cd ..\..

# TestNG con DataProvider (7 pruebas)
.\mvnw.cmd -f testing\testng\pom.xml test

# Selenium IDE con selenium-side-runner (1 escenario)
cd testing\selenium-ide
npm install
npm run test:ide
```

> Advertencia: no ejecutar `clean test` mientras el JAR esté en marcha, porque `clean` intenta borrar `target\animeworld-1.0.0.jar` y el archivo está en uso. Para la demo se puede ejecutar primero la suite JUnit, luego empaquetar y arrancar el JAR, y después las suites externas.

## 4. Resultados reales que se pueden citar

| Suite | Resultado verificado el 22/12/2026 |
|---|---|
| JUnit 5 (`mvnw.cmd clean test`) | 55 pruebas, 0 fallos, 0 errores, 0 omitidas; `BUILD SUCCESS` |
| JaCoCo | 93.3 % instrucciones, 64.0 % ramas, 89.3 % líneas, 86.6 % métodos |
| Newman (`testing/postman`) | 6 solicitudes, 6 scripts de prueba y 6 aserciones aprobadas, 0 fallos |
| TestNG (`testing/testng`) | 7 pruebas aprobadas, 0 fallos |
| Selenium IDE (`testing/selenium-ide`) | 1 suite y 1 prueba aprobadas, 0 fallos |
| Integración continua | Workflow «Validación del sílabo - AnimeWorld» exitoso en GitHub Actions, run `51247806845` sobre `main` |
| Verificación del JAR y base persistente | 125 fichas, 3,110 episodios, 1,000 personajes, 1,284 elementos de galería, 615 relaciones, 175 premios y 2,660 imágenes locales con 0 fallos |

## 5. Preguntas frecuentes del jurado

**¿Por qué las ramas `semana-01` a `semana-16` hablan de Biblio?**  
Porque fueron el proyecto integrador original de esas semanas. AnimeWorld es el proyecto vigente en `main`; la carpeta `docs/semana-01` … `docs/semana-17` de `main` adapta la evidencia a AnimeWorld y `docs/cumplimiento-silabo.md` explica la relación y las brechas.

**¿Cómo se demuestra que las pruebas no tocan la base real?**  
Las pruebas usan H2 en memoria (`animeworld-test` y `animeworld-ui`) con `create-drop` y `@Transactional`; la base persistente `data/animeworld.mv.db` solo se usa al arrancar la aplicación.

**¿Por qué hay una suite TestNG separada de JUnit?**  
Para demostrar el ciclo de vida y el `DataProvider` de TestNG sin mezclar motores de prueba en el mismo módulo Maven.

**¿Qué pasa si no está Microsoft Edge?**  
`NavegadoresSeleniumTest` omite el caso de Edge mediante una suposición de JUnit; el caso de Chrome sigue ejecutándose.

**¿Cuál es la brecha principal?**  
La evidencia histórica de las semanas 1–16 pertenece a Biblio y la sesión 17 depende de la sustentación oral. El resto de contenidos y herramientas del sílabo está implementado y verificado en AnimeWorld.

## 6. Lista de verificación antes de sustentar

- [ ] JDK 21 y Chrome disponibles; aplicación empaquetada.
- [ ] `docs/semana-01` a `docs/semana-17` presentes en `main`.
- [ ] `docs/cumplimiento-silabo.md` revisado y actualizado.
- [ ] Resultados de las suites ejecutados o respaldados por las evidencias del repositorio.
- [ ] Cuentas `demo` y `admin` probadas.
- [ ] Rúbrica de la sesión 17 impresa o disponible para la evaluación.
