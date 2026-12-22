# Base de datos de AnimeWorld

## Motor y persistencia

AnimeWorld usa **H2** en modo archivo local:

```properties
spring.datasource.url=jdbc:h2:file:./data/animeworld;DB_CLOSE_DELAY=-1;AUTO_SERVER=TRUE
spring.datasource.username=sa
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=update
spring.jpa.open-in-view=false
spring.jpa.properties.hibernate.jdbc.time_zone=UTC
spring.sql.init.mode=never
```

- Los datos se guardan en `data/animeworld.mv.db` (relativo al directorio desde el que se ejecuta la aplicación). La carpeta `data/` está en `.gitignore`.
- `ddl-auto=update` hace que Hibernate cree las tablas y actualice el esquema a partir de las entidades al arrancar. No se usa `schema.sql` ni `data.sql`.
- `AUTO_SERVER=TRUE` permite conectarse a la misma base desde otra herramienta mientras la aplicación está en ejecución.
- En pruebas (`src/test/resources/application.properties`) se usa `jdbc:h2:mem:animeworld-test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE` con `ddl-auto=create-drop`, de modo que la suite nunca toca los datos reales.
- La consola H2 está disponible en <http://localhost:8080/h2-console> con JDBC URL `jdbc:h2:file:./data/animeworld`, usuario `sa` y contraseña vacía.

## Modelo de datos

```text
                 ┌─────────────┐        ┌──────────────────┐
                 │  usuarios   │        │     estudios     │
                 └──────┬──────┘        └────────┬─────────┘
       ┌────────────────┼────────────────┐       │ 1
       │ 1              │ 1              │ 1     │
       ▼ *              ▼ *              ▼ *     ▼ *
┌────────────┐   ┌────────────┐   ┌──────────────┐   ┌────────────┐
│  favoritos │   │lista_entr. │   │    animes    │◄──│ generos    │
└──────┬─────┘   └──────┬─────┘   └──────┬───────┘ * └────────────┘
       │ *              │ *              │ 1        (anime_generos)
       ▼                ▼                ▼ *
   ┌──────────────────────────────────────────┐
   │                 animes                   │◄── 1 ──► * episodios
   └──────────────────────────────────────────┘
                         ▲
                         │ 1
                         │
                    ┌────┴────┐
                    │ resenas │ *  (usuario + anime únicos)
                    └─────────┘
```

### `usuarios`

| Columna | Tipo / restricción | Detalle |
|---|---|---|
| `id` | BIGINT, PK, identidad | Generado por Hibernate |
| `nombre` | VARCHAR(80), NOT NULL | Nombre visible |
| `username` | VARCHAR(40), NOT NULL, único (`uk_usuario_username`) | Se compara sin distinguir mayúsculas en las búsquedas |
| `email` | VARCHAR(120), NOT NULL, único (`uk_usuario_email`) | Se normaliza a minúsculas al registrar |
| `password` | VARCHAR(100), NOT NULL | Hash BCrypt (nunca texto plano) |
| `rol` | VARCHAR(20), NOT NULL | Enum `Rol`: `USER` o `ADMIN` |
| `activo` | BOOLEAN, NOT NULL | Un usuario inactivo no puede iniciar sesión |
| `fecha_registro` | TIMESTAMP, NOT NULL | Instante UTC |
| `bio` | VARCHAR(400) | Opcional |
| `avatar_url` | VARCHAR(400) | Opcional; por defecto el frontend usa `/img/avatar-default.svg` |

### `animes`

| Columna | Tipo / restricción | Detalle |
|---|---|---|
| `id` | BIGINT, PK | |
| `titulo` | VARCHAR(200), NOT NULL, único (`uk_anime_titulo`) | |
| `titulo_original` | VARCHAR(200) | |
| `sinopsis` | VARCHAR(2500) | |
| `imagen_url` / `banner_url` | VARCHAR(500) | Rutas locales a imágenes JPG (con SVG de respaldo) |
| `anio` | INTEGER, NOT NULL | Índice `idx_anime_anio` |
| `temporada` | VARCHAR(20), NOT NULL | `INVIERNO`, `PRIMAVERA`, `VERANO`, `OTONO` |
| `estado` | VARCHAR(20), NOT NULL | `EN_EMISION`, `FINALIZADO` |
| `tipo` | VARCHAR(20), NOT NULL | `TV`, `PELICULA`, `OVA`, `ONA` |
| `episodios` | INTEGER, NOT NULL | Total de episodios del anime |
| `duracion_min` | INTEGER | |
| `puntuacion` | DOUBLE, NOT NULL | Índice `idx_anime_puntuacion` |
| `popularidad` | BIGINT, NOT NULL | Índice `idx_anime_popularidad` |
| `estudio_id` | BIGINT, FK a `estudios` | Puede ser nulo |
| `trailer_url` | VARCHAR(500) | |
| `mal_id` | BIGINT, único (`uk_anime_mal_id`) | Identificador de MyAnimeList |
| `ficha_json` | CLOB (`@Lob`) | Ficha ampliada en JSON: títulos alternativos, fechas, demografía, clasificación, autores, etiquetas, personajes, temporadas, galería, curiosidades, premios y relaciones |
| `fecha_creacion` | TIMESTAMP, NOT NULL | Usado para "recientes" |

### `generos`

`id`, `nombre` (VARCHAR(60), NOT NULL, único `uk_genero_nombre`), `descripcion` (VARCHAR(300)), `color` (VARCHAR(9), por defecto `#8b5cf6`), `icono` (VARCHAR(20)).

La relación muchos-a-muchos con animes se materializa en la tabla intermedia **`anime_generos`** (`anime_id`, `genero_id`) con restricción única `uk_anime_genero (anime_id, genero_id)`.

### `estudios`

`id`, `nombre` (VARCHAR(100), NOT NULL, único `uk_estudio_nombre`), `pais` (VARCHAR(60)), `fundacion` (INTEGER).

### `episodios`

`id`, `anime_id` (FK NOT NULL), `numero` (INTEGER NOT NULL), `titulo` (VARCHAR(160) NOT NULL), `sinopsis` (VARCHAR(1000)), `duracion_min` (INTEGER), `fecha_emision` (DATE), `imagen_url` (VARCHAR(500)).

Restricción única `uk_episodio_numero (anime_id, numero)`: no se repite un número de episodio dentro del mismo anime. Se eliminan en cascada al borrar su anime (`CascadeType.ALL` + `orphanRemoval`).

### `favoritos`

`id`, `usuario_id` (FK NOT NULL), `anime_id` (FK NOT NULL), `fecha` (TIMESTAMP NOT NULL). Restricción única `uk_favorito_usuario_anime (usuario_id, anime_id)`.

### `resenas`

`id`, `usuario_id` (FK NOT NULL), `anime_id` (FK NOT NULL), `puntuacion` (INTEGER NOT NULL, 1–10), `comentario` (VARCHAR(1200) NOT NULL), `fecha` (TIMESTAMP NOT NULL). Restricción única `uk_resena_usuario_anime (usuario_id, anime_id)`: un usuario solo puede tener una reseña por anime.

### `lista_entradas`

`id`, `usuario_id` (FK NOT NULL), `anime_id` (FK NOT NULL), `estado` (VARCHAR(20) NOT NULL), `progreso` (INTEGER NOT NULL, por defecto 0), `puntuacion_personal` (INTEGER, 1–10), `fecha_actualizacion` (TIMESTAMP NOT NULL). Restricción única `uk_lista_usuario_anime (usuario_id, anime_id)`.

## Restricciones y reglas de integridad

| Regla | Dónde se aplica | Resultado |
|---|---|---|
| Username y email únicos | `UsuarioService.registrar` + restricciones H2 | `409` con mensaje claro |
| Título de anime único (sin distinguir mayúsculas) | `AnimeService.aplicar` | `409` |
| `malId` único | `AnimeService.aplicar` | `409` |
| Nombre de género único | `GeneroService.crear` / `actualizar` | `409` |
| Género con animes no se elimina | `GeneroService.eliminar` | `409` |
| Un favorito, una reseña y una entrada de lista por usuario y anime | Servicios + restricciones únicas | Sin duplicados |
| Borrar anime limpia su actividad | `AnimeService.eliminar` + cascada de episodios | Sin registros huérfanos |
| Integridad violada a nivel de BD | `GlobalExceptionHandler` (`DataIntegrityViolationException`) | `409` genérico |
| Validación de campos | Bean Validation en los DTO de entrada | `400` con `errores` |

## Datos iniciales (semilla)

`DataInitializer` se ejecuta en cada arranque con `@Transactional` y carga:

| Dato | Cantidad / detalle |
|---|---|
| Géneros | 18: Acción, Aventura, Comedia, Drama, Fantasía, Ciencia Ficción, Misterio, Romance, Slice of Life, Sobrenatural, Terror, Psicológico, Deportes, Isekai, Escolar, Histórico, Musical y Mecha |
| Estudios | 53 (los 13 originales y 40 nuevos como Studio M2, Tezuka Productions, A-1 Pictures, CloverWorks, J.C.Staff, TMS Entertainment, Kyoto Animation, David Production, Shaft, Trigger y Science SARU, entre otros) |
| Animes | 125 títulos (120 de la lista del usuario en 15 categorías × 8 y 5 estrenos de temporada 2026) con sinopsis en español, año, temporada, estado, tipo, puntuación, popularidad, estudio, géneros, portada y banner JPG locales |
| Ficha ampliada | Recurso local `src/main/resources/datos/fichas.json` (2.78 MB) con los 125 animes: 1,000 personajes, 1,284 elementos de galería, 615 relaciones, 175 premios, curiosidades, etiquetas, temporadas y datos técnicos reales de AniList, MyAnimeList y Kitsu |
| Episodios | 3,110 episodios reales sincronizados desde Kitsu y AniList (hasta 100 por anime, con título, sinopsis, fecha, duración y miniatura local en los primeros 8) |
| Usuarios | `admin` (`ADMIN`, contraseña `Admin123!`) y `demo` (`USER`, contraseña `Demo123!`), contraseñas con BCrypt |
| Favoritos demo | 3: Fullmetal Alchemist: Brotherhood, Frieren y Steins;Gate |
| Lista demo | 6 entradas: One Piece y Demon Slayer en `VIENDO`, Frieren y Attack on Titan en `COMPLETADO`, Chainsaw Man en `PENDIENTE`, Jujutsu Kaisen en `EN_PAUSA`, algunas con puntuación personal |
| Reseñas demo | 4: dos de `demo` (Fullmetal Alchemist y Frieren) y dos de `admin` (Death Note y Steins;Gate) |

### Idempotencia

- Los géneros se buscan por nombre antes de crear; si ya existen se reutilizan. Se añaden Histórico, Musical y Mecha (junto con Isekai y Escolar de versiones previas) y se elimina Música si no tiene animes.
- El catálogo se sincroniza por título: se insertan solo los animes, estudios y episodios que falten y se añaden a los animes existentes los géneros, las rutas JPG de portada/banner y la ficha ampliada pendientes, sin duplicar títulos. Los géneros nuevos se asignan a los animes existentes según `generosNuevos` del dataset.
- Los episodios se sincronizan por número dentro de cada anime (upsert de título, sinopsis, duración, fecha e imagen; se eliminan los sobrantes) para reflejar los episodios reales sin duplicados.
- Los usuarios `admin` y `demo` solo se crean si no existen por username.
- La actividad demo (favoritos, lista y reseñas) solo se crea si las tres tablas están vacías a la vez.

Consecuencias prácticas:

1. Los cambios hechos por el usuario (nuevos animes, ediciones, reseñas, usuarios) permanecen tras reiniciar.
2. Reiniciar la aplicación no duplica datos ni restablece contraseñas cambiadas por la API.
3. Para empezar de cero: detener la aplicación, eliminar `data/animeworld.mv.db` (y `data/animeworld.trace.db` si existe) y volver a arrancar.

## Cómo inspeccionar la base

- Consola web: <http://localhost:8080/h2-console>.
- Consultas útiles:

```sql
SELECT titulo, anio, estado, puntuacion FROM animes ORDER BY popularidad DESC;
SELECT username, rol, activo FROM usuarios;
SELECT g.nombre, COUNT(ag.anime_id) AS total FROM generos g
  LEFT JOIN anime_generos ag ON ag.genero_id = g.id
  GROUP BY g.nombre ORDER BY total DESC;
SELECT u.username, a.titulo, l.estado, l.progreso
  FROM lista_entradas l
  JOIN usuarios u ON u.id = l.usuario_id
  JOIN animes a ON a.id = l.anime_id;
```

Las pruebas de base de datos (`BaseDatosIntegrationTest`) verifican automáticamente el esquema, la siembra, el cifrado BCrypt, las relaciones, la idempotencia, las restricciones únicas y la limpieza al eliminar un anime. Ver [pruebas.md](pruebas.md).
