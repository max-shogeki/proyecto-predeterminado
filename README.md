# AnimeWorld

Plataforma web completa para descubrir, seguir y reseñar anime. AnimeWorld reúne un catálogo de 125 animes con búsqueda y filtros avanzados, fichas completas con personajes, temporadas, galería, episodios reales y relaciones, cuentas de usuario con sesiones y roles, favoritos, lista personal con progreso, perfil propio, comunidad de reseñas, panel de administración e integración con la API externa de Jikan (MyAnimeList) con caché y respaldo local. Toda la información ampliada y las imágenes se sirven desde recursos locales, sin depender de servicios externos en tiempo de ejecución.

El proyecto corresponde al curso **Testing y Automatización de Pruebas Funcionales** del programa de estudios **Desarrollo de Sistemas de Información** del **IESTP. "Manuel Núñez Butrón" – Juliaca** (periodo lectivo 2026-II). La aplicación fue construida con Spring Boot 4 / Java 21 y su interfaz web es propia, en español, con identidad visual oscura (negro azulado, violetas y cian).

## Funcionalidades

- **Portada editorial**: carrusel hero cinematográfico con portada enmarcada, cifras del catálogo, secciones numeradas, 18 géneros con sus animes representativos, tendencias, mejor valorados, temporada actual, próxima temporada, recientes, recomendados y populares históricos.
- **Catálogo**: 125 animes organizados en 18 géneros (se añadieron Histórico, Musical y Mecha sobre los 15 originales), con portadas, banners, retratos de personajes, galería y miniaturas de episodios locales.
- **Explorar**: búsqueda en tiempo real por título, título original o sinopsis; filtros combinables por género, año, temporada, estado, tipo, estudio, puntuación mínima y popularidad mínima; chips de filtros activos; ordenamiento; paginación; URL sincronizada.
- **Ficha completa de anime en español**: portada, banner, título japonés y título original cuando difiere (sin títulos en inglés ni alternativos), sinopsis, ficha técnica (fecha de estreno, estudio, autor, demografía, fuente, clasificación, duración, emisión, productoras), etiquetas, galería con visor ampliado (lightbox), personajes principales y secundarios con imagen, nombre japonés, descripción, papel y actor de voz, temporadas, episodios reales con miniatura y sinopsis, películas/OVAs/especiales/secuelas, adaptaciones, manga, franquicia, curiosidades, premios, reseñas, recomendaciones y similares.
- **Cuentas y perfil**: registro, inicio de sesión con usuario o correo, cierre de sesión, página de perfil con avatar, biografía, fondo del primer favorito, favoritos, vistos/pendientes con progreso de episodios, reseñas propias y configuración persistente.
- **Favoritos**: alternar favorito desde la ficha y listar los animes favoritos del usuario.
- **Mi lista**: seguimiento por estado (`VIENDO`, `COMPLETADO`, `PENDIENTE`, `EN_PAUSA`, `ABANDONADO`), progreso de episodios y puntuación personal.
- **Comunidad**: reseñas y calificaciones por anime (una por usuario y anime, puntuación de 1 a 10 y comentario), edición y eliminación propia, moderación por administradores y página pública con las últimas reseñas.
- **Animaciones y accesibilidad**: portada editorial sobria (sin exceso de neón, con recursos locales), transiciones y scroll reveal, carga progresiva, foco visible y respeto a `prefers-reduced-motion`.
- **Administración**: CRUD de animes y géneros, gestión de usuarios (rol y estado) y moderación de reseñas, con reglas de integridad.
- **Jikan (MyAnimeList)**: búsqueda externa con timeout, caché en memoria y respaldo automático en el catálogo local cuando la API no está disponible.
- **Seguridad**: Spring Security con sesiones, contraseñas cifradas con BCrypt, roles `USER`/`ADMIN` y protección CSRF por cookie.

## Tecnologías

| Capa | Tecnología |
|---|---|
| Lenguaje | Java 21 |
| Framework | Spring Boot 4.0.8 (Spring MVC, Spring Data JPA, Spring Security 7, Validation) |
| Base de datos | H2 en archivo local (`jdbc:h2:file:./data/animeworld`) |
| Cliente HTTP externo | `RestClient` de Spring con timeouts configurables |
| Interfaz | HTML5, CSS3 y JavaScript puro (sin frameworks ni CDN), imágenes locales (JPG y SVG) |
| Pruebas | JUnit 5, MockMvc, Spring Security Test, Selenium WebDriver (POM), TestNG, Postman/Newman |
| Cobertura | JaCoCo 0.8.16 (reporte en `target/site/jacoco/`) |
| Construcción | Maven Wrapper (`mvnw` / `mvnw.cmd`) |

## Inicio rápido

Requisitos:

- **JDK 21** con `JAVA_HOME` apuntando a la instalación (por ejemplo `C:\Program Files\Java\jdk-21.0.12.1`).
- No hace falta instalar Maven: el wrapper de Maven está incluido. Node.js solo se necesita para ejecutar Newman (`testing/postman`) y Selenium IDE (`testing/selenium-ide`).
- Para las pruebas de interfaz, **Google Chrome** instalado (Selenium Manager resuelve el controlador); si **Microsoft Edge** está disponible, `NavegadoresSeleniumTest` también lo prueba y, si falta, el caso se omite.

En Windows (PowerShell):

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-21.0.12.1'
.\mvnw.cmd spring-boot:run
```

En Linux o macOS:

```bash
./mvnw spring-boot:run
```

Abrir <http://localhost:8080>. La base de datos se crea automáticamente en `data/animeworld.mv.db` y se siembra de forma idempotente al arrancar.

### Usuarios de demostración

| Rol | Usuario | Correo | Contraseña |
|---|---|---|---|
| Administrador | `admin` | `admin@animeworld.pe` | `Admin123!` |
| Usuario | `demo` | `demo@animeworld.pe` | `Demo123!` |

El usuario `demo` tiene favoritos, entradas en su lista y reseñas de ejemplo. El administrador también puede iniciar sesión con correo o usuario.

### Empaquetar y ejecutar el JAR

```powershell
.\mvnw.cmd -DskipTests package
java -jar target\animeworld-1.0.0.jar
```

## Pruebas

```powershell
.\mvnw.cmd test
```

La suite usa una base H2 en memoria, reinicia el esquema en cada contexto y configura Jikan contra un puerto inaccesible para que las pruebas de integración sean deterministas. Resultado de la última ejecución completa (`mvnw.cmd clean test`, 22/12/2026):

| Clase de prueba | Pruebas | Tipo |
|---|---:|---|
| `AnimeWorldApiIntegrationTest` | 17 | Integración de API con MockMvc |
| `AnimeWorldPageObjectSeleniumTest` | 1 | Flujo E2E con patrón Page Object Model |
| `AnimeWorldUiSeleniumTest` | 4 | Funcional de interfaz con Selenium WebDriver y Chrome |
| `NavegadoresSeleniumTest` | 2 | Cross browser con Chrome y Edge headless |
| `SeleniumTecnicasAvanzadasTest` | 3 | RelativeLocator, `Select`, esperas explícita/fluida y excepciones |
| `BaseDatosIntegrationTest` | 8 | Esquema, siembra, restricciones e idempotencia |
| `SeguridadIntegrationTest` | 7 | Autenticación, autorización y CSRF |
| `JikanServiceTest` | 5 | Unidad con servidor HTTP falso (caché, error, respaldo) |
| `ListaServiceTest` | 8 | Unidad de reglas de progreso y puntuación de la lista |
| **Total** | **55** | **0 fallos, 0 errores, 0 omitidas - BUILD SUCCESS** |

Suites externas ejecutadas el 22/12/2026 contra el JAR levantado en `http://localhost:8080`:

- **Newman** (`testing/postman`, `npm run test:api`): 6 solicitudes, 6 scripts de prueba y 6 aserciones aprobadas, 0 fallos.
- **TestNG** (`.\mvnw.cmd -f testing\testng\pom.xml test`): 7 pruebas aprobadas (6 rutas del `DataProvider` y una búsqueda real), 0 fallos.

El detalle de escenarios y cómo interpretar los reportes está en [docs/pruebas.md](docs/pruebas.md); la verificación frente al sílabo (indicadores, instrumentos, ramas y brechas) está en [docs/cumplimiento-silabo.md](docs/cumplimiento-silabo.md). El portafolio semanal adaptado a AnimeWorld está en `docs/semana-01` a `docs/semana-17` y la guía de sustentación en [docs/sustentacion.md](docs/sustentacion.md).

El escenario `testing/selenium-ide/AnimeWorld.side` se ejecutó con `selenium-side-runner` (1 suite y 1 prueba aprobadas, evidencias en `testing/selenium-ide/evidencias/`) y el pipeline `.github/workflows/syllabus-tests.yml` finalizó con éxito en GitHub Actions (run `51373412580`, rama `main`), incluyendo JUnit, TestNG, Newman y Selenium IDE.

## Estructura del proyecto

```text
src/main/java/pe/edu/iesptecnojuliaca/animeworld/
├── AnimeWorldApplication.java
├── config/          DataInitializer (siembra idempotente)
├── controller/      Anime, Auth, Favorito, Genero, Jikan, Lista, Resena, Admin
├── dto/             Records de entrada/salida de la API
├── exception/       RecursoNoEncontrado, ReglaNegocio y GlobalExceptionHandler
├── model/           Entidades JPA y enums del dominio
├── repository/      Repositorios Spring Data JPA
├── security/        SecurityConfig y UsuarioDetailsService
└── service/         Lógica de negocio y cliente Jikan

src/main/resources/
├── application.properties
├── datos/fichas.json  Ficha ampliada y episodios reales de los 125 animes (recurso local)
└── static/          index, explorar, anime, mi-lista, favoritos, perfil, comunidad, login, registro, admin, ayuda
    ├── css/styles.css
    ├── js/          comun.js + módulo por página
    └── img/         logo, avatar, 125 portadas, 125 banners, personajes/, galeria/ y episodios/ locales

src/test/java/pe/edu/iesptecnojuliaca/animeworld/
├── AnimeWorldApiIntegrationTest.java
├── AnimeWorldUiSeleniumTest.java
├── AnimeWorldPageObjectSeleniumTest.java
├── NavegadoresSeleniumTest.java
├── SeleniumTecnicasAvanzadasTest.java
├── pages/           BasePage, LoginPage y HomePage (Page Object Model)
├── BaseDatosIntegrationTest.java
├── SeguridadIntegrationTest.java
├── service/JikanServiceTest.java
├── service/ListaServiceTest.java
└── support/PruebasApi.java

testing/
├── postman/          Colección Postman y configuración Newman
├── testng/           Suite Maven independiente con TestNG y DataProvider
└── selenium-ide/     Proyecto Selenium IDE, configuración y evidencias de ejecución

docs/semana-01/ … docs/semana-17/   Portafolio semanal con guía, matriz e instrumento

.github/workflows/syllabus-tests.yml   Pipeline CI de JUnit, Newman, TestNG y Selenium IDE
```

## Documentación

| Documento | Contenido |
|---|---|
| [docs/README.md](docs/README.md) | Índice de la documentación |
| [docs/arquitectura.md](docs/arquitectura.md) | Visión general, capas, flujo de peticiones y frontend |
| [docs/api.md](docs/api.md) | Referencia de todos los endpoints, DTOs, códigos y ejemplos |
| [docs/base-datos.md](docs/base-datos.md) | Modelo entidad-relación, restricciones, siembra y persistencia |
| [docs/seguridad.md](docs/seguridad.md) | Sesiones, BCrypt, roles, CSRF y reglas de negocio |
| [docs/jikan.md](docs/jikan.md) | Integración externa, timeout, caché y respaldo local |
| [docs/interfaz.md](docs/interfaz.md) | Identidad visual, páginas, módulos JS y accesibilidad |
| [docs/pruebas.md](docs/pruebas.md) | Estrategia y matriz de pruebas, resultados reales y reportes |
| [docs/cumplimiento-silabo.md](docs/cumplimiento-silabo.md) | Matriz de cumplimiento del sílabo: 18 sesiones, indicadores, instrumentos, evidencias y brechas |
| [docs/sustentacion.md](docs/sustentacion.md) | Guía de sustentación: guion de 15 minutos, demostración en vivo, resultados y preguntas frecuentes |
| [docs/semana-01](docs/semana-01/README.md) … [docs/semana-17](docs/semana-17/README.md) | Portafolio semanal adaptado a AnimeWorld con guía, matriz e instrumento de evaluación |
| [docs/guia-ejecucion.md](docs/guia-ejecucion.md) | Ejecución, configuración, consola H2 y solución de problemas |

## Propósito académico

El código se distribuye con fines académicos. Las ramas `semana-01` a `semana-16` y los respaldos conservan el histórico de evidencias del curso; `main` contiene la versión vigente de AnimeWorld.
