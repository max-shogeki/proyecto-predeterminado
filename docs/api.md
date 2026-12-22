# API REST de AnimeWorld

Base local: `http://localhost:8080`. Todas las rutas devuelven JSON UTF-8 (fechas en ISO-8601, instantes en UTC) y los errores tienen cuerpo JSON.

## Convenciones

### Autenticación y CSRF

- La sesión se mantiene con la cookie `JSESSIONID` emitida por Spring Security al hacer login o registro.
- Las operaciones de escritura (`POST`, `PUT`, `DELETE`) requieren el token CSRF. El patrón es:
  1. `GET /api/auth/csrf` deja una cookie `XSRF-TOKEN` (legible por JavaScript) y devuelve `{headerName, parameterName, token}`.
  2. Enviar el token en la cabecera indicada por `headerName` (`X-XSRF-TOKEN`) o como parámetro `_csrf`.

Ejemplo completo con `curl` (bash) para iniciar sesión como administrador:

```bash
BASE=http://localhost:8080
JAR=cookies.txt

# 1) Token CSRF (guarda la cookie)
curl -s -c "$JAR" "$BASE/api/auth/csrf"
# {"headerName":"X-XSRF-TOKEN","parameterName":"_csrf","token":"..."}

# 2) Login (usuario o correo)
curl -s -b "$JAR" -c "$JAR" -X POST "$BASE/api/auth/login" \
  -H "Content-Type: application/json" -H "X-XSRF-TOKEN: <token>" \
  -d '{"usernameOrEmail":"admin","password":"Admin123!"}'

# 3) Consultas autenticadas
curl -s -b "$JAR" "$BASE/api/admin/estadisticas"
```

En el frontend, `js/comun.js` centraliza este flujo: consulta `/api/auth/csrf`, guarda el token en memoria y lo añade automáticamente a toda petición de escritura.

### Códigos de estado y formato de error

| Código | Cuándo |
|---|---|
| `200 OK` | Consulta o actualización correcta |
| `201 Created` | Registro de usuario, creación de anime o creación de género |
| `400 Bad Request` | Validación de campos o parámetros inválidos; JSON mal formado |
| `401 Unauthorized` | Credenciales inválidas o acceso a API privada sin sesión |
| `403 Forbidden` | Sesión válida sin permisos (por ejemplo, `USER` en `/api/admin/**`) o CSRF ausente/inválido |
| `404 Not Found` | Recurso inexistente (anime, género, usuario, reseña, entrada de lista) |
| `409 Conflict` | Regla de negocio o restricción de integridad (duplicados, género con animes, cuenta desactivada, etc.) |
| `500 Internal Server Error` | Error no controlado; se registra en el log del servidor |

Errores de validación (`400`):

```json
{
  "mensaje": "Revisa los datos enviados",
  "errores": {
    "titulo": "El título es obligatorio",
    "anio": "El año mínimo es 1950"
  }
}
```

Otros errores usan `{"mensaje": "..."}`. El texto del mensaje está en español y es apto para mostrarse al usuario.

## Autenticación y perfil (`/api/auth`)

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| `GET` | `/api/auth/csrf` | Público | Devuelve `CsrfDto` `{headerName, parameterName, token}` y emite la cookie `XSRF-TOKEN` |
| `GET` | `/api/auth/me` | Público | `{autenticado: false}` o `{autenticado: true, usuario: UsuarioDto}` |
| `POST` | `/api/auth/registro` | Público | Crea un usuario `USER` activo, cifra la contraseña, inicia sesión y devuelve `201` con `SesionDto` |
| `POST` | `/api/auth/login` | Público | Inicia sesión con `usernameOrEmail` y `password`; devuelve `SesionDto` |
| `POST` | `/api/auth/logout` | Sesión + CSRF | Invalida la sesión y limpia el contexto de seguridad |
| `PUT` | `/api/auth/perfil` | Sesión + CSRF | Actualiza `nombre`, `bio` y `avatarUrl` del usuario actual |

**`POST /api/auth/registro`**

```json
{
  "nombre": "Andrea Otaku",
  "username": "andrea",
  "email": "andrea@correo.pe",
  "password": "ClaveSegura123"
}
```

Validaciones: `nombre` 2–80; `username` 3–40 con patrón `[a-zA-Z0-9_.-]+`; `email` válido de hasta 120; `password` 8–72. Si el username o el correo ya existen devuelve `409`.

**`POST /api/auth/login`**

```json
{ "usernameOrEmail": "demo@animeworld.pe", "password": "Demo123!" }
```

- Credenciales incorrectas → `401 {"mensaje":"Credenciales inválidas"}`.
- Cuenta desactivada → `409 {"mensaje":"La cuenta está desactivada. Contacta al administrador."}`.
- Respuesta correcta (`SesionDto`): `{ "autenticado": true, "usuario": { ...UsuarioDto } }`.

**`PUT /api/auth/perfil`**

```json
{
  "nombre": "Demo Otaku",
  "bio": "Fan del shonen y del seinen",
  "avatarUrl": "/img/avatar-default.svg"
}
```

`nombre` obligatorio (2–80), `bio` y `avatarUrl` opcionales (máximo 400). `username`, `email`, `rol` y `password` no se modifican desde este endpoint.

**`UsuarioDto`**

```json
{
  "id": 2,
  "nombre": "Demo Otaku",
  "username": "demo",
  "email": "demo@animeworld.pe",
  "rol": "USER",
  "activo": true,
  "fechaRegistro": "2026-12-20T18:15:30Z",
  "bio": "Fan del shonen, el seinen y los clásicos",
  "avatarUrl": null
}
```

## Catálogo público (`/api/animes`, `/api/generos`)

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/api/animes` | Listado paginado con búsqueda, filtros y ordenamiento |
| `GET` | `/api/animes/{id}` | Detalle completo del anime; `404` si no existe |
| `GET` | `/api/animes/inicio` | Datos de la portada en una sola llamada |
| `GET` | `/api/animes/temporada` | Animes de la temporada actual (o en emisión si no hay) |
| `GET` | `/api/animes/estadisticas` | Contadores globales del catálogo |
| `GET` | `/api/animes/filtros` | Valores disponibles para filtros (`anios`, `estados`, `tipos`, `temporadas`, `estudios`, `puntuacionMaxima`, `popularidadMaxima`) |
| `GET` | `/api/generos` | Géneros con su total de animes |

Todas son públicas. Si la petición incluye la cookie de sesión, los campos `favorito`, `estadoLista` y `progreso` se completan para el usuario autenticado.

### `GET /api/animes`

Parámetros de consulta (todos opcionales):

| Parámetro | Tipo | Valor por defecto | Detalle |
|---|---|---|---|
| `q` | texto | — | Busca sin distinguir mayúsculas en `titulo`, `tituloOriginal` y `sinopsis` |
| `genero` | id numérico | — | Filtra por id de género |
| `estado` | enum | — | `EN_EMISION` o `FINALIZADO` |
| `tipo` | enum | — | `TV`, `PELICULA`, `OVA`, `ONA` |
| `anio` | entero | — | Año exacto de estreno |
| `temporada` | enum | — | `INVIERNO`, `PRIMAVERA`, `VERANO` u `OTONO` |
| `estudio` | id numérico | — | Filtra por id de estudio (ver `/api/animes/filtros`) |
| `puntuacionMin` | decimal | — | Puntuación mínima (por ejemplo `9` o `8.5`) |
| `popularidadMin` | entero | — | Popularidad mínima (por ejemplo `900000`) |
| `orden` | texto | `popularidad` | Ver tabla de órdenes |
| `pagina` | entero | `0` | Base 0; los valores negativos se normalizan a 0 |
| `tamano` | entero | `12` | Se limita al rango 1–48 |

Órdenes admitidos (se aceptan alias):

| Valor principal | Alias | Criterio |
|---|---|---|
| `popularidad` | `popularidad-desc`, `populares` | `popularidad` descendente, luego `id` |
| `puntuacion` | `puntuacion-desc`, `mejor-valorados` | `puntuacion` descendente, luego `id` |
| `titulo` | `titulo-asc`, `alfabetico` | `titulo` ascendente |
| `anio` | `anio-desc` | `anio` descendente, luego `puntuacion` |
| `episodios` | `episodios-desc` | `episodios` descendente, luego `puntuacion` |
| `recientes` | `reciente` | `fechaCreacion` descendente |
| `relevancia` | vacío | Igual que `popularidad` |

Un `estado`, `tipo`, `temporada` u `orden` no reconocido devuelve `409` con `{"mensaje":"..."}`. Todos los filtros son combinables entre sí y con la búsqueda `q`.

Respuesta (`PaginaDto<AnimeResumenDto>`):

```json
{
  "contenido": [
    {
      "id": 1,
      "titulo": "Fullmetal Alchemist: Brotherhood",
      "tituloOriginal": "Hagane no Renkinjutsushi: Fullmetal Alchemist",
      "sinopsis": "Dos hermanos alquimistas...",
      "imagenUrl": "/img/portadas/fma-brotherhood.jpg",
      "bannerUrl": "/img/banners/fma-brotherhood.jpg",
      "anio": 2009,
      "temporada": "VERANO",
      "estado": "FINALIZADO",
      "tipo": "TV",
      "episodios": 64,
      "duracionMin": 24,
      "puntuacion": 9.1,
      "popularidad": 980000,
      "estudio": "Bones",
      "generos": ["Acción", "Aventura", "Drama", "Fantasía"],
      "favorito": false,
      "estadoLista": null,
      "progreso": null
    }
  ],
  "pagina": 0,
  "tamano": 12,
  "totalElementos": 125,
  "totalPaginas": 11,
  "primera": true,
  "ultima": false
}
```

`favorito` es verdadero si el anime está en favoritos del usuario autenticado. `estadoLista` y `progreso` aparecen solo si el anime está en su lista.

### `GET /api/animes/{id}`

Devuelve `AnimeDetalleDto`:

```json
{
  "id": 1,
  "titulo": "Fullmetal Alchemist: Brotherhood",
  "tituloOriginal": "Hagane no Renkinjutsushi: Fullmetal Alchemist",
  "sinopsis": "...",
  "imagenUrl": "/img/portadas/fma-brotherhood.jpg",
  "bannerUrl": "/img/banners/fma-brotherhood.jpg",
  "anio": 2009,
  "temporada": "VERANO",
  "estado": "FINALIZADO",
  "tipo": "TV",
  "episodios": 64,
  "duracionMin": 24,
  "puntuacion": 9.1,
  "popularidad": 980000,
  "estudio": { "id": 1, "nombre": "Bones", "pais": "Japón", "fundacion": 1998 },
  "generos": [
    { "id": 1, "nombre": "Acción", "descripcion": "...", "color": "#ef4444", "icono": "⚔", "totalAnimes": 12 }
  ],
  "listaEpisodios": [
    { "id": 1, "numero": 1, "titulo": "Episodio 1: El despertar", "sinopsis": "...", "duracionMin": 24, "fechaEmision": "2009-07-05", "imagenUrl": "/img/banners/fma-brotherhood.jpg" }
  ],
  "trailerUrl": null,
  "malId": null,
  "favorito": true,
  "estadoLista": null,
  "progreso": null,
  "puntuacionPersonal": null,
  "totalFavoritos": 1,
  "totalResenas": 1,
  "promedioResenas": 10.0,
  "resenas": [
    {
      "id": 1,
      "usuarioId": 2,
      "usuarioNombre": "Demo Otaku",
      "usuarioUsername": "demo",
      "usuarioAvatar": null,
      "puntuacion": 10,
      "comentario": "Una obra maestra...",
      "fecha": "2026-12-20T18:15:30Z",
      "propia": true
    }
  ],
  "similares": [ /* AnimeResumenDto */ ],
  "tituloJapones": "Hagane no Renkinjutsushi: Fullmetal Alchemist",
  "tituloIngles": "Fullmetal Alchemist: Brotherhood",
  "sinonimos": ["..."],
  "fechaEstreno": "2009-04-05",
  "fechaFin": "2010-07-04",
  "demografia": "Shounen",
  "clasificacion": "R - 17+ (violence & profanity)",
  "fuente": "Manga",
  "duracionTexto": "24 min. per ep.",
  "emision": "Sundays at 17:00 (JST)",
  "productoras": ["Aniplex", "Bones"],
  "licenciantes": ["Aniplex of America"],
  "autores": ["Hiromu Arakawa (Original Story)"],
  "openings": [],
  "endings": [],
  "fondo": "...",
  "rankingMal": 3,
  "miembrosMal": 3600000,
  "favoritosMal": 200000,
  "puntuacionMal": 9.1,
  "etiquetas": ["Military", "Alchemy", "Philosophy"],
  "personajes": [
    { "id": 11, "nombre": "Edward Elric", "nombreJapones": "エドワード・エルリック", "imagenUrl": "/img/personajes/fma-brotherhood/11.jpg", "descripcion": "...", "personalidad": null, "papel": "Principal", "actorVoz": "Romi Park", "favoritos": 50000 }
  ],
  "temporadas": [
    { "numero": 1, "titulo": "Fullmetal Alchemist: Brotherhood", "tituloJapones": "...", "anio": 2009, "formato": "TV", "episodios": 64, "estado": "Finalizado", "relacion": "Principal", "sinopsis": "...", "imagenUrl": "/img/portadas/fma-brotherhood.jpg", "animeId": 1, "malId": 5114 }
  ],
  "galeria": [
    { "id": "mal-1", "url": "/img/galeria/fma-brotherhood/mal-1.jpg", "titulo": "Ilustración oficial #1", "descripcion": "..." }
  ],
  "curiosidades": ["..."],
  "premios": [
    { "nombre": "Top #1 (TV) de todos los tiempos", "descripcion": "...", "fuente": "AniList", "posicion": 1, "anio": null }
  ],
  "relaciones": [ /* RelacionDto */ ],
  "adaptaciones": [ /* RelacionDto */ ],
  "manga": [ /* RelacionDto */ ],
  "franquicia": [ /* RelacionDto */ ],
  "peliculas": [ /* RelacionDto */ ],
  "ovas": [ /* RelacionDto */ ],
  "especiales": [ /* RelacionDto */ ],
  "secuelas": [ /* RelacionDto */ ],
  "recomendaciones": [ /* AnimeResumenDto */ ]
}
```

Notas:

- `totalFavoritos` es el número de usuarios que tienen ese anime como favorito (conteo global del anime, no del usuario).
- `promedioResenas` es el promedio redondeado a un decimal; es `null` si no hay reseñas.
- `similares` devuelve hasta 6 animes que comparten el género de menor id del anime; `recomendaciones` combina las recomendaciones reales de AniList/MyAnimeList y los animes similares del catálogo.
- `listaEpisodios` se ordena por número ascendente e incluye los episodios reales sincronizados desde Kitsu/AniList (hasta 100 por anime).
- La ficha ampliada se almacena como JSON local en `fichas_json` y se sirve sin consultar servicios externos en tiempo de ejecución. Las imágenes de `galeria`, `personajes` y episodios son rutas locales bajo `/img/`.
- `personalidad` queda en `null` cuando la fuente no ofrece ese dato: no se inventa información.

### `GET /api/animes/inicio`

`InicioDto`: `{destacado, populares, mejorValorados, temporada, recientes, generos, estadisticas, hero, tendencias, proximosEstrenos, recomendados, popularesHistoricos, generosDestacados}`. `destacado` es el anime más popular; `hero` alimenta el carrusel principal; `temporada` usa la estación y el año actuales y, si no hay coincidencias, los animes `EN_EMISION`; `generosDestacados` incluye los 18 géneros con sus animes más representativos.

### `GET /api/animes/estadisticas`

```json
{
  "totalAnimes": 125,
  "totalGeneros": 18,
  "totalUsuarios": 2,
  "totalResenas": 4,
  "totalFavoritos": 3,
  "animesEnEmision": 10,
  "totalEpisodios": 5136
}
```

`totalEpisodios` suma el campo `episodios` de cada anime (metadato del catálogo).

### `GET /api/generos`

Lista de `GeneroDto` `{id, nombre, descripcion, color, icono, totalAnimes}` ordenada por nombre.

## Favoritos (`/api/favoritos`) — requiere sesión

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/api/favoritos` | Lista `AnimeResumenDto` favoritos del usuario, más recientes primero |
| `POST` | `/api/favoritos/{animeId}` | Alterna el favorito: si no existe lo crea, si existe lo elimina |
| `DELETE` | `/api/favoritos/{animeId}` | Elimina el favorito si existe (idempotente para el usuario) |

Respuesta de `POST` y `DELETE` (`FavoritoEstadoDto`):

```json
{ "favorito": true, "totalFavoritos": 1 }
```

Si el anime no existe, `POST` y `DELETE` devuelven `404`. Sin sesión, `401` JSON; sin CSRF, `403`.

## Mi lista (`/api/lista`) — requiere sesión

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/api/lista` | Lista `EntradaListaDto` del usuario, por fecha de actualización descendente |
| `GET` | `/api/lista/{animeId}` | Entrada de un anime; `404` si no está en la lista |
| `PUT` | `/api/lista/{animeId}` | Crea o actualiza la entrada del anime |
| `DELETE` | `/api/lista/{animeId}` | Quita el anime de la lista; `404` si no estaba |

**`PUT /api/lista/{animeId}`**

```json
{ "estado": "VIENDO", "progreso": 12, "puntuacionPersonal": 9 }
```

| Campo | Reglas |
|---|---|
| `estado` | Obligatorio: `VIENDO`, `COMPLETADO`, `PENDIENTE` o `EN_PAUSA` |
| `progreso` | Opcional, entero `>= 0`; se limita al rango `0..episodios` del anime |
| `puntuacionPersonal` | Opcional, 1–10; si se omite en una actualización se conserva la anterior |

Comportamientos automáticos cuando `progreso` no se envía:

- Estado `COMPLETADO`: el progreso pasa a `episodios` (todos los episodios).
- Estado `PENDIENTE`: el progreso vuelve a `0`.
- Otros estados: se conserva el progreso anterior.

Respuesta (`EntradaListaDto`):

```json
{
  "id": 1,
  "estado": "VIENDO",
  "progreso": 12,
  "puntuacionPersonal": 9,
  "fechaActualizacion": "2026-12-20T18:40:00Z",
  "anime": { /* AnimeResumenDto */ }
}
```

## Reseñas (`/api/resenas`)

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| `GET` | `/api/resenas/recientes` | Público | Últimas reseñas de toda la comunidad (`ResenaAdminDto` con `animeTitulo`, `usuarioNombre`, `puntuacion`, `comentario`, `fecha`) |
| `GET` | `/api/resenas/anime/{animeId}` | Público | Reseñas del anime, más recientes primero; `propia` indica si es del usuario de la sesión |
| `POST` | `/api/resenas/anime/{animeId}` | Sesión + CSRF | Crea o actualiza la reseña del usuario actual para ese anime (una por usuario y anime) |
| `DELETE` | `/api/resenas/anime/{animeId}` | Sesión + CSRF | Elimina la reseña propia; `404` si no existe |

**`POST /api/resenas/anime/{animeId}`**

```json
{ "puntuacion": 9, "comentario": "Gran ritmo y personajes memorables." }
```

`puntuacion` obligatoria entre 1 y 10; `comentario` obligatorio entre 5 y 1200 caracteres. La respuesta es `ResenaDto` (ver detalle en `/api/animes/{id}`). Si el anime no existe, `404`.

## Administración (`/api/admin`) — requiere rol `ADMIN` + CSRF en escrituras

Un usuario `USER` recibe `403 {"mensaje":"No tienes permisos para realizar esta acción"}`; sin sesión, `401` JSON.

### Animes

| Método | Ruta | Respuesta | Descripción |
|---|---|---|---|
| `POST` | `/api/admin/animes` | `201 AnimeDetalleDto` | Crea un anime |
| `PUT` | `/api/admin/animes/{id}` | `AnimeDetalleDto` | Actualiza un anime existente |
| `DELETE` | `/api/admin/animes/{id}` | `MensajeDto` | Elimina el anime junto con sus reseñas, favoritos, entradas de lista y episodios |

Cuerpo (`AnimeAdminRequest`):

```json
{
  "titulo": "Nuevo Anime",
  "tituloOriginal": "Shin Anime",
  "sinopsis": "Sinopsis de al menos...",
  "imagenUrl": "/img/portadas/default.svg",
  "bannerUrl": "/img/banners/default.svg",
  "anio": 2026,
  "temporada": "OTONO",
  "estado": "EN_EMISION",
  "tipo": "TV",
  "episodios": 12,
  "duracionMin": 24,
  "puntuacion": 8.5,
  "popularidad": 100000,
  "estudioId": 1,
  "estudioNombre": "Estudio Nuevo",
  "generoIds": [1, 5],
  "trailerUrl": null,
  "malId": 60000
}
```

Reglas de validación y negocio:

- `titulo` obligatorio (máx. 200) y único sin distinguir mayúsculas → `409` si se repite.
- `sinopsis` obligatoria (máx. 2500); `anio` 1950–2100; `episodios` 1–5000; `duracionMin` 1–300; `puntuacion` 0–10; `popularidad >= 0`; `temporada`, `estado` y `tipo` obligatorios.
- `malId`, si se envía, debe ser único → `409` si ya está asignado a otro anime.
- `estudioId`, si se envía, debe existir → `409` si no existe. Si no se envía `estudioId` pero sí `estudioNombre`, se busca por nombre y se crea si no existe.
- `generoIds`, si se envía una lista, todos los ids deben existir → `409` en caso contrario.
- `imagenUrl` vacía toma `/img/portadas/default.svg`.

### Géneros

| Método | Ruta | Respuesta | Descripción |
|---|---|---|---|
| `POST` | `/api/admin/generos` | `201 GeneroDto` | Crea un género |
| `PUT` | `/api/admin/generos/{id}` | `GeneroDto` | Actualiza nombre, descripción, color e icono |
| `DELETE` | `/api/admin/generos/{id}` | `MensajeDto` | Elimina un género sin animes asociados |

Cuerpo (`GeneroAdminRequest`): `{ "nombre": "Iyashikei", "descripcion": "...", "color": "#22d3ee", "icono": "🌿" }`.

- `nombre` obligatorio (máx. 60) y único sin distinguir mayúsculas → `409`.
- `color` opcional con formato hexadecimal `#RGB` o `#RRGGBB`; por defecto `#8b5cf6`.
- `icono` opcional (máx. 20); por defecto `?`.
- No se puede eliminar un género asociado a uno o más animes → `409` con el número de animes.

### Usuarios

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/api/admin/usuarios` | Lista todos los usuarios (`UsuarioDto`), más recientes primero |
| `PUT` | `/api/admin/usuarios/{id}` | Cambia rol y estado: `{ "rol": "USER" \| "ADMIN", "activo": true \| false }` |

Reglas:

- Un administrador no puede cambiar su propio rol ni desactivar su propia cuenta → `409`.
- No se puede degradar ni desactivar al último administrador activo restante → `409`.
- Un usuario desactivado no puede iniciar sesión (`409` en login).

### Moderación de reseñas

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/api/admin/resenas` | Lista todas las reseñas (`ResenaAdminDto`) con anime, autor, puntuación, comentario y fecha |
| `DELETE` | `/api/admin/resenas/{id}` | Elimina una reseña por moderación; `404` si no existe |

## Jikan (`/api/jikan`)

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/api/jikan/buscar?q=texto&limite=12` | Busca animes en Jikan; si falla, responde con el catálogo local |

Parámetros: `q` texto (si tiene menos de 2 caracteres no se llama a Jikan y se devuelve una lista vacía), `limite` entero entre 1 y 20 (por defecto 12).

Respuesta (`JikanRespuestaDto`):

```json
{
  "disponible": false,
  "fuente": "local",
  "resultados": [
    {
      "malId": null,
      "titulo": "Naruto Shippuden",
      "tituloIngles": "Naruto Shippuden",
      "imagenUrl": "/img/portadas/naruto-shippuden.jpg",
      "sinopsis": "...",
      "anio": 2007,
      "puntuacion": 8.3,
      "tipo": "TV",
      "episodios": 500,
      "generos": ["Acción", "Aventura", "Fantasía"]
    }
  ]
}
```

- `disponible: true` y `fuente: "jikan"` cuando la API externa responde correctamente.
- `disponible: false` y `fuente: "local"` cuando hay timeout, error HTTP o respuesta inválida; los resultados provienen de `AnimeService.buscar` sobre H2.
- Las búsquedas exitosas se guardan en caché en memoria durante `app.jikan.cache-minutes` minutos. Detalle en [jikan.md](jikan.md).

## Resumen de rutas y acceso

| Patrón | Invitado | `USER` | `ADMIN` |
|---|---|---|---|
| `/`, páginas públicas (`index`, `explorar`, `anime`, `comunidad`, `ayuda`, `login`, `registro`), `/css/**`, `/js/**`, `/img/**` | Sí | Sí | Sí |
| `/mi-lista.html`, `/favoritos.html`, `/perfil.html` | Redirige a `/login.html` | Sí | Sí |
| `/admin.html` | Redirige a `/login.html` | Redirige a `/index.html` | Sí |
| `GET /api/auth/me`, `/api/auth/csrf`, `/api/animes/**`, `/api/generos/**`, `/api/resenas/anime/**`, `/api/resenas/recientes` (solo GET), `/api/jikan/**` | Sí | Sí | Sí |
| `POST /api/auth/registro`, `/api/auth/login` | Sí | Sí | Sí |
| `PUT /api/auth/perfil`, `/api/auth/logout`, `/api/lista/**`, `/api/favoritos/**`, `POST/DELETE /api/resenas/anime/**` | `401` JSON | Sí | Sí |
| `/api/admin/**` | `401` JSON | `403` JSON | Sí |

Todas las escrituras (`POST`, `PUT`, `DELETE`) requieren token CSRF válido, incluidas las de autenticación. La única excepción es `/h2-console/**`, que no forma parte de la API.
