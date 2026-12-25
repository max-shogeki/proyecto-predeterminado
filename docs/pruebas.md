# Pruebas de AnimeWorld

## Estrategia

La suite automatizada de AnimeWorld está organizada en niveles unitarios, integración API, seguridad, persistencia y funcionales de navegador. El inventario actual incluye 56 métodos JUnit 5 en 10 clases, ejecutados completos el 22/12/2026 con 0 fallos, 0 errores y 0 omitidos.

| Nivel | Herramientas | Clases | Pruebas |
|---|---|---|---:|
| Unidad | JUnit 5, servidor HTTP falso (`com.sun.net.httpserver`) | `JikanServiceTest`, `ListaServiceTest` | 13 |
| Integración de API | Spring Boot Test + MockMvc + Spring Security Test | `AnimeWorldApiIntegrationTest` | 17 |
| Seguridad | Spring Boot Test + MockMvc | `SeguridadIntegrationTest` | 7 |
| Base de datos | Spring Boot Test + repositorios JPA + H2 en memoria | `BaseDatosIntegrationTest` | 8 |
| Interfaz (funcional E2E) | Selenium WebDriver + Chrome headless | `AnimeWorldUiSeleniumTest` | 4 |
| Interfaz con patrón POM | Selenium WebDriver + Page Object Model | `AnimeWorldPageObjectSeleniumTest` | 1 |
| Técnicas avanzadas Selenium | RelativeLocator, Select, FluentWait, WebDriverWait y excepciones | `SeleniumTecnicasAvanzadasTest` | 3 |
| Navegadores (cross browser) | Selenium WebDriver + Chrome y Edge headless | `NavegadoresSeleniumTest` | 2 |
| **Total JUnit 5** | | **10 clases** | **56** |

Las pruebas del módulo principal usan JUnit 5 (Jupiter). Se añadió una prueba E2E que demuestra el patrón Page Object Model; `BasePage`, `LoginPage` y `HomePage` encapsulan localizadores, esperas e interacciones. La suite TestNG se mantiene en un módulo Maven independiente para no mezclar motores con JUnit. El soporte común está en `src/test/java/pe/edu/iesptecnojuliaca/animeworld/support/PruebasApi.java`: inicia sesión como `demo` o `admin` mediante peticiones reales y genera el token CSRF con `csrfCookie()`.

## Entorno de pruebas

`src/test/resources/application.properties`:

```properties
spring.application.name=animeworld-test
spring.datasource.url=jdbc:h2:mem:animeworld-test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
spring.datasource.username=sa
spring.datasource.password=
spring.datasource.driver-class-name=org.h2.Driver
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.open-in-view=false
spring.sql.init.mode=never
spring.h2.console.enabled=false
app.jikan.base-url=http://localhost:9
app.jikan.timeout-seconds=1
app.jikan.cache-minutes=1
```

- La base de pruebas es H2 en memoria con `create-drop`: no toca `data/animeworld.mv.db`.
- Jikan apunta a `http://localhost:9` (puerto cerrado), de modo que las pruebas de integración que consultan `/api/jikan/buscar` ejercitan el respaldo local sin depender de Internet.
- Las pruebas Selenium levantan el contexto en un puerto aleatorio (`@SpringBootTest(webEnvironment = RANDOM_PORT)`) y usan una base en memoria propia (`animeworld-ui`).
- `DataInitializer` se ejecuta en cada contexto y deja los datos semilla listos para las pruebas.

## Cómo ejecutar

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-21.0.12.1'

# Suite completa
.\mvnw.cmd test

# Limpieza + suite completa (recomendado antes de entregar)
.\mvnw.cmd clean test

# Una clase o un método concreto
.\mvnw.cmd test "-Dtest=AnimeWorldApiIntegrationTest"
.\mvnw.cmd test "-Dtest=AnimeWorldUiSeleniumTest#portadaMuestraHeroeTendenciasYExplorarFiltraPorBusqueda"
```

Requisitos para Selenium: Google Chrome instalado; Microsoft Edge es opcional para el caso cross browser (si no está, la prueba se omite con una suposición de JUnit). En el entorno de desarrollo se ejecutó con Chrome 159 y Selenium 4.37 (Selenium Manager resolvió el controlador; en el equipo ya estaba en la caché de Selenium). Las pruebas de interfaz usan `--headless=new`, `--window-size=1440,1000`, `--no-sandbox` y `--disable-dev-shm-usage`.

> No redirigir la salida de Maven a un archivo dentro de `target\` cuando se ejecute `clean test`: Maven intenta borrar `target` y el archivo en uso provoca un fallo. Usar un archivo temporal fuera del proyecto (por ejemplo `$env:TEMP\salida-pruebas.log`).

## Herramientas adicionales incorporadas

### Page Object Model (POM)

La prueba `AnimeWorldPageObjectSeleniumTest` utiliza `BasePage`, `LoginPage` y `HomePage` en `src/test/java/pe/edu/iesptecnojuliaca/animeworld/pages/`. `BasePage` concentra esperas explícitas, escritura y clics; las otras clases encapsulan los elementos de sus páginas.

### TestNG: ciclo de vida, aserciones y DataProvider

La suite independiente está en `testing/testng/`. Incluye `@BeforeSuite`, `@BeforeClass`, `@BeforeMethod`, `@Test`, `@AfterMethod`, `@AfterClass` y `@AfterSuite`. El método `endpointDevuelveCodigoEsperado` recibe seis combinaciones de rutas y códigos HTTP desde `@DataProvider`; además prueba una búsqueda del catálogo. Las aserciones de TestNG verifican códigos HTTP, contenido no vacío y resultados de búsqueda. Ejecuta desde la raíz: `./mvnw -f testing/testng/pom.xml test` (Windows: `.\mvnw.cmd -f testing/testng/pom.xml test`). La aplicación debe estar iniciada.

### Postman y Newman

La colección `testing/postman/AnimeWorld.postman_collection.json` cubre CSRF, login, sesión, catálogo, validación de parámetros y autorización. Ejecuta `npm install` y `npm run test:api` dentro de `testing/postman`, con la aplicación levantada. Los detalles están en `testing/postman/README.md`.

### Selenium IDE

El proyecto importable `testing/selenium-ide/AnimeWorld.side` contiene la suite «Flujos básicos de autenticación» con el caso «Inicio de sesión demo» (8 comandos). Se puede importar en Selenium IDE o ejecutar con `selenium-side-runner` mediante `testing/selenium-ide/package.json`, `.side.yml` y `README.md`. Evidencia real del 22/12/2026 en `testing/selenium-ide/evidencias/`: un caso aprobado, 0 fallos. El escenario usa `assertTitle` y `assertText` sobre el nombre del usuario para ser compatible con Selenium IDE y con el runner.

## Resultado real de la última ejecución

Comando ejecutado el **22/12/2026**:

```powershell
.\mvnw.cmd clean test
```

Salida real de Surefire (resumen por clase):

```text
[INFO] Tests run: 17, Failures: 0, Errors: 0, Skipped: 0 -- in pe.edu.iesptecnojuliaca.animeworld.AnimeWorldApiIntegrationTest
[INFO] Tests run: 1,  Failures: 0, Errors: 0, Skipped: 0 -- in pe.edu.iesptecnojuliaca.animeworld.AnimeWorldPageObjectSeleniumTest
[INFO] Tests run: 4,  Failures: 0, Errors: 0, Skipped: 0 -- in pe.edu.iesptecnojuliaca.animeworld.AnimeWorldUiSeleniumTest
[INFO] Tests run: 8,  Failures: 0, Errors: 0, Skipped: 0 -- in pe.edu.iesptecnojuliaca.animeworld.BaseDatosIntegrationTest
[INFO] Tests run: 2,  Failures: 0, Errors: 0, Skipped: 0 -- in pe.edu.iesptecnojuliaca.animeworld.NavegadoresSeleniumTest
[INFO] Tests run: 7,  Failures: 0, Errors: 0, Skipped: 0 -- in pe.edu.iesptecnojuliaca.animeworld.SeguridadIntegrationTest
[INFO] Tests run: 3,  Failures: 0, Errors: 0, Skipped: 0 -- in pe.edu.iesptecnojuliaca.animeworld.SeleniumTecnicasAvanzadasTest
[INFO] Tests run: 5,  Failures: 0, Errors: 0, Skipped: 0 -- in pe.edu.iesptecnojuliaca.animeworld.service.JikanServiceTest
[INFO] Tests run: 8,  Failures: 0, Errors: 0, Skipped: 0 -- in pe.edu.iesptecnojuliaca.animeworld.service.ListaServiceTest
[INFO] Tests run: 56, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

`NavegadoresSeleniumTest` abre la portada editorial en Chrome y en Edge headless (2 casos parametrizados) y verifica el título del hero, los 18 chips de género, la zona de usuario con «Iniciar sesión» y el enlace `Admin` oculto para invitados.

### Suites externas ejecutadas el 22/12/2026

Con el JAR empaquetado (`.\mvnw.cmd -q -DskipTests package`) levantado en `http://localhost:8080`:

| Suite | Comando | Resultado real |
|---|---|---|
| Postman / Newman | `npm run test:api` dentro de `testing/postman` | 6 solicitudes ejecutadas, 6 scripts de prueba y 6 aserciones aprobadas, 0 fallos (`exit=0`) |
| TestNG con DataProvider | `.\mvnw.cmd -f testing\testng\pom.xml test` | 7 pruebas ejecutadas (6 rutas del `DataProvider` + búsqueda «Frieren»), 0 fallos, `BUILD SUCCESS` |
| Selenium IDE | `npm run test:ide` dentro de `testing/selenium-ide` | 1 suite y 1 prueba aprobadas (`Inicio de sesión demo`), 0 fallos (`exit=0`); evidencias en `testing/selenium-ide/evidencias/` |

Newman necesitó corregir los scripts de prueba de la colección: la variable local `const data` chocaba con la variable reservada `data` de Newman y se reemplazó por `const resp`; la colección resultante guarda `csrfToken`, inicia sesión como `demo`, conserva la cookie de sesión y valida el `403` del panel administrativo.

### Integración continua

El pipeline `.github/workflows/syllabus-tests.yml` se ejecutó sobre `main` (commit `46dc925`, run `51373412580`) y finalizó con éxito en GitHub Actions: JUnit, empaquetado, arranque del JAR, TestNG, Newman, Selenium IDE y publicación de reportes. El flujo usa versiones vigentes de las acciones de GitHub (`checkout@v7`, `setup-java@v6`, `setup-node@v7`, `setup-chrome@v2`, `upload-artifact@v7`), `npm ci` con los lockfiles de Postman y Selenium IDE y Node.js 22. Las ejecuciones antiguas de la rama `testing-syllabus` fallaban en JUnit y quedaron superadas por las correcciones integradas en `main`.

Reportes generados:

- Surefire: `target/surefire-reports/` (archivos `.txt` y `.xml` por clase).
- Cobertura JaCoCo: `target/site/jacoco/index.html` y `target/jacoco.exec` (el plugin `jacoco-maven-plugin` 0.8.16 se ejecuta en `prepare-agent` y `report` durante la fase `test`).

## Matriz de pruebas

### 1. `AnimeWorldApiIntegrationTest` — integración de API (17)

| Prueba | Qué valida |
|---|---|
| `portadaPublicaDevuelveSeccionesYEstadisticasDelCatalogo` | `/api/animes/inicio` devuelve destacado, populares, mejor valorados, temporada, recientes, géneros y estadísticas coherentes con la semilla (18 géneros) |
| `listadoPublicoPaginaOrdenaYExponeFiltrosDisponibles` | `/api/animes` pagina, ordena y `/api/animes/filtros` expone años, estados, tipos, temporadas, estudios y máximos |
| `busquedaYFiltrosCombinadosDevuelvenResultadosCoherentes` | Búsqueda `q` + filtros de género/estado/tipo/año; orden inválido y parámetro de enum inválido responden `409` |
| `detalleDevuelveEpisodiosResenasSimilaresYEstadoAnonimo` | `/api/animes/{id}` devuelve episodios, reseñas, similares, promedios y campos de sesión anónima; id inexistente `404` |
| `registroCreaUsuarioConPasswordCifradoYDejaSesionIniciada` | Registro `201`, sesión iniciada, contraseña cifrada en BD y visible en `/api/auth/me` |
| `registroInvalidoYDuplicadosDevuelvenErroresClaros` | Validaciones `400` con `errores` y duplicados de username/email `409` |
| `loginInvalidoDevuelve401YPerfilSeActualizaConSesion` | Login incorrecto `401`, actualización de perfil con sesión y sin sesión `401` |
| `favoritosAlternaYListaLosAnimesDelUsuario` | `POST` alterna favorito, `GET` lista los favoritos del usuario y `totalFavoritos` refleja el conteo global |
| `listaPersonalGuardaActualizaCompletaYQuitaSeguimiento` | `PUT` crea/actualiza, `COMPLETADO` sin progreso completa episodios, `PENDIENTE` reinicia a 0, límites de progreso, `DELETE` quita |
| `resenasSeCreanActualizanPorUsuarioYSeEliminanSoloLasPropias` | Upsert de reseña, actualización, propiedad (`propia`), eliminación propia y `404` al borrar la de otro usuario |
| `portadaAmpliadaExponeHeroSeccionesYGenerosDestacados` | `/api/animes/inicio` incluye `hero`, `tendencias`, `proximosEstrenos`, `recomendados`, `popularesHistoricos` y los 18 géneros con animes representativos |
| `detalleExponeFichaCompletaConGaleriaLocalSinDuplicados` | La ficha devuelve personajes, temporadas, galería local sin repetidas, curiosidades, premios, relaciones y episodios reales (28 de Frieren) |
| `filtrosAvanzadosSeCombinanConGenerosNuevos` | Filtros por temporada, estudio, puntuación mínima y popularidad mínima; géneros nuevos Mecha (2), Musical (4) e Histórico (11); temporada inválida `409` |
| `resenasRecientesSonPublicasParaLaComunidad` | `GET /api/resenas/recientes` es público y devuelve las 4 reseñas demo con anime y usuario |
| `administradorGestionaGenerosYAnimesConReglasDeIntegridad` | CRUD admin de géneros y animes, rechazo de duplicados y de borrar género con animes (`409`) |
| `administradorGestionaUsuariosYModeraResenas` | Listado de usuarios, cambio de rol/estado, protección del último admin, moderación de reseñas (`404` si ya no existe) |
| `jikanConRespaldoLocalRespondeSinPerderElCatalogo` | `/api/jikan/buscar` con Jikan inaccesible devuelve `fuente: "local"` y resultados del catálogo |

### 2. `SeguridadIntegrationTest` — seguridad (7)

| Prueba | Qué valida |
|---|---|
| `recursosPublicosYPaginasEstaticasSonAccesiblesSinSesion` | Rutas públicas y recursos estáticos `200`; `/mi-lista.html`, `/favoritos.html` y `/admin.html` redirigen a `/login.html` sin sesión |
| `laApiPrivadaSinSesionResponde401EnJson` | `/api/favoritos`, `/api/lista` y `PUT /api/auth/perfil` sin sesión devuelven `401` JSON (incluye token CSRF en el PUT para llegar al entry point) |
| `csrfEsObligatorioParaOperacionesDeEscritura` | `GET /api/auth/csrf` emite cookie y token; login y `POST /api/favoritos` sin CSRF devuelven `403`; con CSRF llega al servicio (`404` con anime inexistente) |
| `usuarioNormalNoPuedeAccederAlPanelDeAdministracion` | Un `USER` recibe `403` en `/api/admin/usuarios`, `/api/admin/resenas`, `POST /api/admin/generos` y `DELETE /api/admin/animes/1` |
| `administradorAccedeAlPanelYLaSesionSeMantieneEntrePeticiones` | El rol `ADMIN` accede a endpoints y páginas protegidas y la sesión persiste entre peticiones |
| `loginPorEmailYLogoutFuncionanConCsrf` | Login con correo, logout con CSRF y `/api/auth/me` posterior como anónimo |
| `elTokenCsrfDelEndpointCoincideConLaCookieEmitida` | El token devuelto por `/api/auth/csrf` coincide con la cookie `XSRF-TOKEN` emitida |

### 3. `BaseDatosIntegrationTest` — base de datos (8)

| Prueba | Qué valida |
|---|---|
| `elEsquemaSeCreaYSembraElCatalogoYLaActividadDemo` | Tablas creadas y semilla completa: 18 géneros, 125 animes, 53 estudios, más de 1,000 episodios reales (3,110 en total), 2 usuarios, 4 reseñas, 3 favoritos y 6 entradas de lista |
| `lasContrasenasSeAlmacenanCifradasConBcrypt` | Los hashes empiezan por `$2` (BCrypt), no son texto plano y `matches` verifica las contraseñas demo |
| `lasRelacionesEntreEntidadesSeRecuperanCorrectamente` | Relaciones anime-estudio, anime-géneros, anime-episodios, reseña-usuario/anime, favoritos y lista |
| `elInicializadorEsIdempotenteYNoDuplicaDatos` | Ejecutar `DataInitializer` dos veces no duplica filas ni restablece datos |
| `noSePuedenDuplicarNombresDeUsuario` | Restricción única de username/email a nivel de base |
| `noSePuedeRepetirUnFavoritoParaElMismoUsuarioYAnime` | Restricción única de favoritos |
| `noSePuedeRepetirUnaResenaDelMismoUsuarioParaElMismoAnime` | Restricción única de reseñas |
| `eliminarUnAnimeLimpiaSuActividadRelacionada` | `AnimeService.eliminar` borra reseñas, favoritos, entradas de lista y episodios asociados sin dejar huérfanos |

### 4. `JikanServiceTest` — unidad (5)

| Prueba | Qué valida |
|---|---|
| `parseaLaRespuestaDeJikanYExtraeCamposPrincipales` | Mapeo completo de la respuesta de Jikan al DTO propio |
| `reutilizaLaCacheEnConsultasRepetidasDentroDelTtl` | La caché evita llamadas repetidas al servidor falso dentro del TTL |
| `usaElCatalogoLocalCuandoJikanRespondeConError` | Respuesta HTTP de error del servidor falso → respaldo local |
| `ignoraConsultasDemasiadoCortasSinLlamarAlServidor` | `q` de menos de 2 caracteres devuelve lista vacía sin llamar al servidor |
| `usaRespaldoLocalSiLaRespuestaNoEsJsonValido` | Respuesta no JSON → respaldo local |

El servidor falso se levanta con `com.sun.net.httpserver.HttpServer` en un puerto efímero, cuenta las peticiones recibidas y responde según la prueba.

### 5. `ListaServiceTest` — unidad (8)

Usa repositorios simulados (Mockito) y prueba las reglas de `ListaService` sin levantar Spring:

| Prueba | Qué valida |
|---|---|
| `completadoSinProgresoExplicitoMarcaTodosLosEpisodios` | `COMPLETADO` sin `progreso` asigna el total de episodios del anime |
| `pendienteSinProgresoExplicitoReiniciaElProgresoACero` | `PENDIENTE` sin `progreso` deja el progreso en 0 |
| `elProgresoSeLimitaAlRangoValido` (4 casos parametrizados) | Valores por debajo de 0, por encima del total y dentro del rango se ajustan a `0..episodios` |
| `conservaLaPuntuacionPersonalPreviaCuandoLaActualizacionNoLaIndica` | Si no se envía `puntuacionPersonal`, se mantiene la anterior |
| `eliminarUnAnimeQueNoEstaEnLaListaInformaRecursoNoEncontrado` | Lanza `RecursoNoEncontradoException` si la entrada no existe |

### 6. `AnimeWorldUiSeleniumTest` — interfaz (4)

Ejecutan Chrome headless contra un servidor real en puerto aleatorio. Esperan explícitamente con `WebDriverWait` y hacen scroll instantáneo antes de pulsar botones (el sitio usa `scroll-behavior: smooth`).

| Prueba | Flujo verificado |
|---|---|
| `portadaMuestraHeroeTendenciasYExplorarFiltraPorBusqueda` | Portada muestra hero, tendencias y estadísticas; en Explorar se busca "Frieren" y se muestra el resultado con su enlace a la ficha |
| `registroFavoritoYMiListaFuncionanDeExtremoAExtremo` | Registro de un usuario nuevo desde la UI, búsqueda de "Chainsaw Man", apertura de la ficha, marcado de favorito, aparición en `/favoritos.html`, lista vacía en Mi lista, alta de seguimiento (`VIENDO`, progreso 3, nota 9) y edición posterior a `COMPLETADO` desde la propia lista |
| `demoIniciaSesionConsultaSuListaResenaYEditaSuPerfil` | Login con `demo` (botón de credenciales demo), lista con 6 entradas y pestañas por estado (filtro `COMPLETADO` deja 2), edición de perfil desde el modal, y ficha de Frieren con su reseña propia, seguimiento `COMPLETADO`, similares y al menos 12 episodios |
| `administradorAccedeAlPanelGestionaTabsYPruebaElRespaldoLocalDeJikan` | Login como `admin`, enlace `Admin` visible, panel con 6 indicadores y 125 animes en la tabla, pestaña de géneros con 18 filas, apertura y cierre del modal de nuevo anime, y pestaña Jikan con búsqueda "Frieren" que muestra el respaldo local |

## Verificación manual de extremo a extremo con el JAR

Además de la suite automatizada, la aplicación empaquetada (`.\mvnw.cmd -q -DskipTests package`) se arrancó con la base persistente real (`data/animeworld.mv.db`) en el puerto 8093 y se comprobó con un script de humo:

- Arranque correcto y estadísticas: 125 animes, 18 géneros, 2 usuarios, 4 reseñas, 3 favoritos, 10 animes en emisión y 5,136 episodios totales del catálogo (suma de `episodios` de cada anime; la ficha local sincroniza 3,110 episodios reales).
- Catálogo e imágenes: se consultaron las 125 fichas (`/api/animes/{id}`) y se verificaron 3,110 episodios, 1,000 personajes, 1,284 elementos de galería (sin duplicados por anime), 615 relaciones, 175 premios y 124 animes con relaciones (solo `perfect-blue` no tiene relaciones en la fuente). Se comprobaron por HTTP las 2,660 URLs de imagen locales únicas (portadas, banners, galería, personajes y episodios): todas respondieron `200` con `Content-Type` de imagen, 0 fallos y 0 enlaces externos.
- Filtros: temporada `OTONO` devolvió 45 animes; `puntuacionMin=9` devolvió 4; `popularidadMin=900000` devolvió 6; estudio Madhouse devolvió 13; géneros nuevos Mecha (2), Musical (4) e Histórico (11); una temporada inválida respondió `409`.
- Sesión y comunidad: login real de `demo` y `admin` con CSRF; `/api/auth/me` devolvió el usuario autenticado; `demo` conservó sus 3 favoritos, 6 entradas de lista, reseña propia en Frieren y seguimiento `COMPLETADO`; `PUT /api/auth/perfil` respondió `200`; `/api/resenas/recientes` devolvió las 4 reseñas demo; `/perfil.html` respondió `200` con sesión y `302` a `/login.html` sin ella; `/admin.html` respondió `302` para `demo` y `200` para `admin`; `/api/admin/estadisticas`, `/api/admin/usuarios` y `/api/admin/resenas` respondieron `200` para `admin`.
- Seguridad e idempotencia: las páginas públicas respondieron `200`; `/api/favoritos` sin sesión respondió `401`; `/perfil.html`, `/mi-lista.html`, `/favoritos.html` y `/admin.html` sin sesión redirigieron a `/login.html`. Tras reiniciar el JAR con la misma base persistente se mantuvieron los conteos (125 animes, 18 géneros, 3,110 episodios en fichas, Frieren con 28 episodios) y el script de humo volvió a pasar completo.

## Notas sobre el mantenimiento de las pruebas

- **CSRF en MockMvc**: usar siempre `PruebasApi.csrfCookie()` (cookie + cabecera obtenidas de `GET /api/auth/csrf`) en lugar de `SecurityMockMvcRequestPostProcessors.csrf()`. Este último reemplaza el repositorio CSRF compartido por el filtro y provoca que las peticiones siguientes del mismo contexto no encuentren el token correcto.
- **Tipos numéricos en JsonPath**: `jsonPath("$.campo")` puede devolver `Integer`, `Long` o `Double` según el valor; el helper y las pruebas comparan con `Number`/`intValue()`/`longValue()` para evitar fallos por tipo.
- **`totalFavoritos`**: en `FavoritoEstadoDto` y en el detalle es el conteo global de favoritos del anime, no el total de favoritos del usuario.
- **Selenium y scroll suave**: el helper `hacerClic` desplaza instantáneamente el elemento al centro antes de hacer clic; esperar solo `elementToBeClickable` puede pulsar mientras la página sigue desplazándose.
- **Selenium y búsqueda en tiempo real**: la espera de la grilla de Explorar captura `StaleElementReferenceException` porque el debounce de la búsqueda puede volver a pintar las tarjetas mientras se leen.
- **Animaciones de reveal**: `[data-revelar]` permanece visible por defecto y la animación parte de `opacity: 0.01`; así el contenido nunca queda oculto sin JavaScript y Selenium puede leer el texto mientras se reproduce la animación.
- **Panel de filtros**: en escritorio es `sticky` con `max-height` y scroll interno para que los botones de aplicar/limpiar sigan siendo accesibles aunque la pantalla sea baja; en móvil vuelve a flujo normal.
- **CSS `[hidden]`**: la regla `[hidden] { display: none !important; }` garantiza que el enlace `Admin` permanezca oculto para invitados aunque otros estilos definan `display`.
- **Pruebas de UI y datos**: cada prueba de interfaz usa su propia base en memoria y un usuario nuevo o la cuenta demo, por lo que el orden de ejecución no afecta los resultados.


### Selenium avanzado: localizadores relativos, Select, esperas y excepciones

La clase `SeleniumTecnicasAvanzadasTest` incorpora tres escenarios nuevos:

- `localizadoresRelativosYSelectPermitenFiltrarElCatalogo`: usa localizadores tradicionales por ID, `RelativeLocator` con `below` y `near` para ubicar el selector de año respecto al selector de género, `Select` para elegir un género real y acciones DOM para escribir y enviar el formulario.
- `esperasExplicitaYFluidaSincronizanLaCargaDeLaPagina`: usa `WebDriverWait` (explícita) y `FluentWait` con intervalo de sondeo de 250 ms. La espera implícita queda en cero para evitar mezclar estrategias de sincronización.
- `manejoDeExcepcionesInformaElementosAusentesYTimeouts`: comprueba `NoSuchElementException` y `TimeoutException`; antes de interactuar con controles, espera su visibilidad.

Selenium 4 implementa los localizadores relativos `above`, `below`, `toLeftOf`, `toRightOf` y `near`. Ejemplos para adaptar a elementos reales de la página:

```java
RelativeLocator.with(By.tagName("label")).above(By.id("f-genero"));
RelativeLocator.with(By.tagName("button")).toLeftOf(By.id("btn-menu"));
RelativeLocator.with(By.tagName("button")).toRightOf(By.id("btn-menu"));
RelativeLocator.with(By.tagName("select")).below(By.id("f-genero"));
RelativeLocator.with(By.tagName("select")).near(By.id("f-genero"));
```

El sílabo menciona `ElementNotVisibleException`. En las versiones modernas de Selenium 4 esta excepción antigua ya no es la forma recomendada de sincronizar; el código actual comprueba visibilidad con `ExpectedConditions.visibilityOfElementLocated` y captura `TimeoutException` cuando el elemento no llega a estar visible. Esto cubre el problema funcional sin depender de una API obsoleta.

### Base de datos: aislamiento y pruebas basadas en datos

`BaseDatosIntegrationTest` usa H2 en memoria y `@Transactional`, por lo que cada caso revierte sus cambios al terminar. Las pruebas verifican esquema, relaciones, restricciones únicas, cifrado, idempotencia y eliminación coherente de registros relacionados. No se usa la base de datos persistente del usuario durante la suite. La conectividad y las consultas se realizan mediante repositorios Spring Data JPA; los datos de prueba se crean a partir del inicializador determinista. Para evitar contaminación entre pruebas, no se deben ejecutar casos que escriban contra la base persistente local.
