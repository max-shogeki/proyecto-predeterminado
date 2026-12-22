# Arquitectura de AnimeWorld

## Visión general

AnimeWorld es una aplicación **Spring Boot 4.0.8** con Java 21 que combina dos mitades en un mismo proceso:

1. **API REST JSON** bajo `/api/**`, implementada con controladores Spring MVC y servicios transaccionales sobre Spring Data JPA + H2.
2. **Frontend estático** (HTML, CSS y JavaScript puro) servido por el propio Spring Boot desde `src/main/resources/static/`. Cada página consume la API real mediante `fetch`.

La seguridad se aplica como una cadena de filtros de Spring Security delante de todo el tráfico. Las vistas HTML no usan motor de plantillas: son archivos estáticos que leen el estado de sesión con `GET /api/auth/me` y el token CSRF con `GET /api/auth/csrf`.

```text
Navegador (HTML/CSS/JS propios, imágenes locales)
        │  fetch JSON + cookie de sesión + X-XSRF-TOKEN
        ▼
Spring Security (sesión, roles, CSRF, entry points JSON)
        ▼
@RestController (controller/)  ──validación Jakarta─►  DTO records
        ▼
@Service (service/)  ──transacciones──►  Repository (Spring Data JPA)
        ▼                                          ▼
Jikan RestClient (opcional)                 H2 persistente (data/animeworld)
```

## Paquetes y responsabilidades

Paquete raíz: `pe.edu.iesptecnojuliaca.animeworld`.

| Paquete | Responsabilidad |
|---|---|
| `config` | `DataInitializer`: carga inicial idempotente de géneros, estudios, animes, episodios, usuarios y actividad demo. |
| `controller` | `AnimeController`, `AuthController`, `FavoritoController`, `GeneroController`, `JikanController`, `ListaController`, `ResenaController` y `AdminController`. Solo orquestan peticiones HTTP y delegan en servicios. |
| `service` | `AnimeService`, `GeneroService`, `UsuarioService`, `FavoritoService`, `ListaService`, `ResenaService` y `JikanService`. Concentran reglas de negocio, transacciones y conversión a DTO. |
| `repository` | Interfaces Spring Data JPA para cada entidad (`AnimeRepository`, `UsuarioRepository`, etc.). Incluyen consultas derivadas, `@Query` con proyecciones y paginación. |
| `model` | Entidades JPA (`Anime`, `Genero`, `Estudio`, `Episodio`, `Usuario`, `Favorito`, `EntradaLista`, `Resena`) y enums (`Rol`, `Temporada`, `EstadoAnime`, `TipoAnime`, `EstadoLista`). |
| `dto` | Java records de entrada y salida. Los requests llevan anotaciones de Bean Validation; los responses evitan exponer entidades o contraseñas. |
| `security` | `SecurityConfig` (filtro, CSRF, reglas por URL, entry points y access denied handler) y `UsuarioDetailsService` (carga de usuarios activos para Spring Security). |
| `exception` | `RecursoNoEncontradoException` (404), `ReglaNegocioException` (409) y `GlobalExceptionHandler` que traduce excepciones a JSON. |

## Flujo de una petición

Ejemplo: `PUT /api/lista/12` con sesión iniciada.

1. **Spring Security** valida la sesión (`JSESSIONID`) y el token CSRF enviado en la cabecera `X-XSRF-TOKEN` (o parámetro `_csrf`). Sin sesión responde `401` JSON; sin CSRF responde `403`.
2. **`ListaController`** recibe el `animeId` y el `ListaRequest` validado (`@Valid`).
3. El controlador obtiene el id del usuario autenticado con `UsuarioService.idActual()`.
4. **`ListaService.guardar`** abre una transacción, carga el anime, crea o reutiliza la `EntradaLista`, aplica las reglas de progreso (por ejemplo, `COMPLETADO` sin progreso explícito lleva el progreso al total de episodios) y guarda.
5. La respuesta se arma como `EntradaListaDto` con el resumen del anime y se serializa a JSON.
6. Si ocurre una regla de negocio, `GlobalExceptionHandler` devuelve `409` con `{"mensaje": "..."}`; si faltan datos o son inválidos, `400` con `{"mensaje": "...", "errores": {...}}`.

## Transacciones y acceso a datos

- Todas las operaciones de escritura de servicios usan `@Transactional`; las lecturas usan `@Transactional(readOnly = true)`.
- `spring.jpa.open-in-view=false`: las entidades se cargan dentro de las transacciones del servicio y se transforman a DTO antes de salir; el controlador nunca toca entidades lazy.
- Las búsquedas del catálogo usan `Specification<Anime>` para combinar texto, género, estado, tipo y año, con `PageRequest` y ordenamientos validados en `AnimeService.resolverOrden`.
- El borrado de un anime se hace en servicio: elimina primero reseñas, favoritos y entradas de lista asociadas, y luego el anime (sus episodios se eliminan por `CascadeType.ALL` + `orphanRemoval`).
- `GeneroService.eliminar` bloquea con `409` el borrado de géneros con animes asociados; `GeneroRepository.listarConTotal` usa una consulta agregada para contar animes por género.

## Frontend

El frontend está en `src/main/resources/static/`:

- **Páginas**: `index.html` (portada), `explorar.html`, `anime.html` (detalle por `?id=`), `comunidad.html`, `perfil.html`, `mi-lista.html`, `favoritos.html`, `login.html`, `registro.html`, `admin.html` y `ayuda.html`.
- **CSS**: `css/styles.css` define tokens (`--fondo`, `--primario`, `--cian`, etc.), componentes (cabecera, botones, tarjetas, modales, toasts, formularios, tablas), animaciones (carrusel hero, partículas, scroll reveal, brillo, glassmorphism, lightbox) y estilos responsivos.
- **JavaScript**: `js/comun.js` expone `window.AnimeWorld` con el cliente `api()`, gestión de CSRF y sesión (`inicializarComun()`, `inicializarSesion()`), renderizado de tarjetas de anime, toasts, modales, confirmaciones, utilidades, `revelarAlScroll()` e `iniciarParticulas()`. Cada página carga además su propio módulo:
  - `inicio.js`, `explorar.js`, `detalle.js`, `perfil.js`, `comunidad.js`, `auth.js`, `lista.js`, `favoritos.js`, `admin.js`.
- **Recursos**: `img/logo.svg`, `img/avatar-default.svg`, 125 portadas y 125 banners JPG locales en `img/portadas/` e `img/banners/` (con SVG de respaldo), 1,000 retratos en `img/personajes/`, 657 ilustraciones en `img/galeria/` y 753 miniaturas en `img/episodios/`. La ficha ampliada y los episodios reales se cargan desde `datos/fichas.json`. No hay peticiones a CDNs ni fuentes externas en tiempo de ejecución.

Detalles de la interfaz en [interfaz.md](interfaz.md).

## Configuración de la aplicación

`src/main/resources/application.properties`:

| Propiedad | Valor | Propósito |
|---|---|---|
| `spring.application.name` | `animeworld` | Nombre de la aplicación |
| `spring.datasource.url` | `jdbc:h2:file:./data/animeworld;DB_CLOSE_DELAY=-1;AUTO_SERVER=TRUE` | H2 persistente en archivo local |
| `spring.datasource.username` / `password` | `sa` / vacío | Credenciales locales de H2 |
| `spring.jpa.hibernate.ddl-auto` | `update` | Hibernate crea/actualiza tablas según las entidades |
| `spring.jpa.open-in-view` | `false` | Evita sesiones JPA abiertas durante la vista |
| `spring.jpa.properties.hibernate.jdbc.time_zone` | `UTC` | Fechas consistentes en UTC |
| `spring.sql.init.mode` | `never` | La siembra la hace `DataInitializer`, no `data.sql` |
| `spring.h2.console.enabled` / `path` | `true` / `/h2-console` | Consola web de H2 para revisión |
| `spring.jackson.default-property-inclusion` | `non_null` | Omite campos nulos en JSON |
| `app.jikan.base-url` | `https://api.jikan.moe/v4` | URL base de Jikan |
| `app.jikan.timeout-seconds` | `5` | Timeout de conexión y lectura |
| `app.jikan.cache-minutes` | `15` | Vigencia de la caché de búsquedas |

En pruebas, `src/test/resources/application.properties` sustituye la base por `jdbc:h2:mem:animeworld-test`, usa `create-drop` y apunta Jikan a `http://localhost:9` con timeout de 1 segundo para forzar el respaldo local de forma determinista.

## Carga inicial de datos

`DataInitializer` implementa `ApplicationRunner` y se ejecuta en cada arranque:

1. Asegura los **18 géneros** base (los crea si faltan por nombre sin distinguir mayúsculas; incluye Histórico, Musical y Mecha además de Isekai y Escolar, y elimina Música si quedó sin animes).
2. Siembra de forma idempotente el **catálogo de 125 animes**: inserta solo los títulos que faltan, crea sus estudios y sincroniza en los animes existentes los géneros, las rutas JPG de portada y banner y la ficha ampliada pendientes, sin duplicar datos del usuario.
3. Carga `datos/fichas.json` (recurso local generado con datos reales de AniList, MyAnimeList y Kitsu): aplica la ficha ampliada a cada anime y sincroniza sus episodios reales por número (upsert de título, sinopsis, fecha, duración e imagen; elimina sobrantes).
4. Asegura los usuarios `admin` y `demo` con contraseñas cifradas con BCrypt.
5. Solo si no hay favoritos, entradas de lista ni reseñas, crea la actividad demo (3 favoritos, 6 entradas de lista y 4 reseñas entre `demo` y `admin`).

Por eso los cambios hechos desde la aplicación sobreviven a los reinicios y un reinicio no duplica datos ni restablece contraseñas. Más detalle en [base-datos.md](base-datos.md).
