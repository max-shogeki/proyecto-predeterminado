# Interfaz de AnimeWorld

## Identidad visual

La interfaz usa un tema oscuro propio definido en `src/main/resources/static/css/styles.css` mediante variables CSS:

| Token | Valor | Uso |
|---|---|---|
| `--fondo` | `#05070f` | Fondo base negro azulado |
| `--fondo-2` | `#080c18` | Gradiente de fondo |
| `--superficie` / `--superficie-2` / `--superficie-3` | `#0e1425` / `#141c31` / `#1b2540` | Tarjetas, paneles y campos |
| `--texto` / `--texto-suave` / `--texto-tenue` | `#e8ecf6` / `#97a3ba` / `#66728c` | Jerarquía de texto |
| `--primario` / `--primario-claro` | `#8b5cf6` / `#a78bfa` | Violeta de marca |
| `--cian` | `#22d3ee` | Acento y enlaces activos |
| `--rosa`, `--ambar`, `--verde`, `--rojo` | `#f472b6`, `#fbbf24`, `#34d399`, `#fb7185` | Estados, etiquetas y acciones |
| `--gradiente` | `135deg, #8b5cf6 → #6366f1 → #22d3ee` | Títulos con degradado y botones primarios |
| `--radio` / `--sombra` | `18px` / `0 18px 45px rgba(0,0,0,.45)` | Bordes redondeados y profundidad |

El fondo combina degradados radiales violeta/cian sobre negro azulado y una rejilla sutil. No se usan fuentes, iconos ni imágenes externas en tiempo de ejecución: la tipografía es la pila del sistema (`Segoe UI`, `system-ui`, etc.), el logo y el avatar son SVG locales, y las 125 portadas y 125 banners son imágenes JPG locales en `static/img/portadas/` y `static/img/banners/` (con SVG de respaldo por defecto).

## Páginas

| Archivo | Ruta | Acceso | Contenido principal |
|---|---|---|---|
| `index.html` | `/` | Público | Hero con anime destacado, estadísticas, tendencias, géneros, mejor valorados, temporada actual, recientes y llamada a la acción |
| `explorar.html` | `/explorar.html` | Público | Filtros (texto `q`, género, estado, tipo, año, orden), resumen de resultados, grilla de tarjetas y paginación |
| `anime.html` | `/anime.html?id=...` | Público | Ficha: banner, portada, sinopsis, estudio, géneros, estadísticas, acciones de favorito y lista, episodios, reseñas y similares |
| `login.html` | `/login.html` | Público | Formulario de inicio de sesión, botones para rellenar credenciales `demo` y `admin`, enlace a registro |
| `registro.html` | `/registro.html` | Público | Formulario de creación de cuenta con confirmación de contraseña |
| `mi-lista.html` | `/mi-lista.html` | Requiere sesión | Resumen de la lista, pestañas por estado, entradas con edición de estado/progreso/puntuación, modal de perfil |
| `favoritos.html` | `/favoritos.html` | Requiere sesión | Grilla de animes favoritos del usuario y acceso rápido a sus fichas |
| `admin.html` | `/admin.html` | Requiere rol `ADMIN` | Indicadores, pestañas de animes (tabla, búsqueda, crear/editar/eliminar), géneros (formulario y lista), usuarios (rol/estado) y reseñas (moderación), además de prueba de Jikan |
| `ayuda.html` | `/ayuda.html` | Público | Preguntas frecuentes, referencia rápida de la API REST, credenciales demo, tecnologías y atajos |

Todas las páginas comparten:

- Cabecera fija con logo, menú (`Inicio`, `Explorar`, `Mi lista`, `Favoritos`, `Ayuda`), enlace `Admin` visible solo para administradores (`[hidden] { display: none !important; }`) y zona de usuario (`Ingresar`/`Crear cuenta` o nombre + `Salir`).
- Enlace "Saltar al contenido principal" y `<main id="contenido-principal" tabindex="-1">`.
- Pie de página con enlaces y nota del proyecto.
- Carga de `/js/comun.js` y del módulo específico de la página.

## Módulos JavaScript

No hay bundler ni framework: cada página incluye `js/comun.js` y su módulo, que se ejecutan en el ámbito global `window.AnimeWorld`.

### `js/comun.js`

Responsabilidades:

- **Estado global**: usuario autenticado, token CSRF y controles de carga.
- **`api(ruta, opciones)`**: envoltorio de `fetch` con `credentials: 'same-origin'`, cabecera `Accept: application/json`, `Content-Type` para cuerpos JSON y envío automático de `X-XSRF-TOKEN` en métodos de escritura. Ante `401`/`403` o errores de validación lanza un error con el mensaje del servidor (`mensaje` y `errores`).
- **Sesión**: `inicializarComun()` consulta `/api/auth/me` y `/api/auth/csrf`, pinta la zona de usuario, muestra/oculta el enlace `Admin`, actualiza la cabecera al hacer scroll y configura el menú móvil. `inicializarSesion()` permite refrescar el estado.
- **Renderizado**: `renderizarTarjetas(contenedor, animes, opciones)` genera tarjetas de anime con portada, badge de estado/tipo, puntuación, géneros y enlaces a la ficha; `esqueleto()` pinta marcadores de carga.
- **Utilidades UI**: `toast(mensaje, tipo)` con contenedor `pointer-events: none` para no bloquear clics; `confirmar(mensaje, titulo)` con modal propio; `escapar()` para sanear todo texto dinámico; `parametro()` para leer la query string; `irALogin()` para redirigir recordando la página actual.
- **Navegación protegida**: en páginas privadas, si no hay sesión redirige a `/login.html?redirigir=...`; `auth.js` valida que el destino empiece por `/` y no sea una URL externa.

### Módulo por página

| Módulo | Página | Función principal |
|---|---|---|
| `inicio.js` | `index.html` | Carga `/api/animes/inicio` y pinta hero, estadísticas, tarjetas y géneros |
| `explorar.js` | `explorar.html` | Lee filtros de la URL/formulario, consulta `/api/animes` y `/api/animes/filtros`, pinta grilla y paginación |
| `detalle.js` | `anime.html` | Carga `/api/animes/{id}`, pinta ficha, episodios, reseñas y similares; gestiona favorito, lista, reseña propia y eliminación |
| `auth.js` | `login.html`, `registro.html`, `mi-lista.html` | Login, registro, edición de perfil (modal de `mi-lista.html`) |
| `lista.js` | `mi-lista.html` | Lista `/api/lista`, filtros por estado, resumen y edición inline de entradas |
| `favoritos.js` | `favoritos.html` | Lista `/api/favoritos` y quita favoritos |
| `admin.js` | `admin.html` | Estadísticas, pestañas, CRUD de animes y géneros, gestión de usuarios, moderación de reseñas y prueba de Jikan |

Los formularios de autenticación enlazan sus eventos de inmediato al cargar el DOM, sin esperar a la consulta de sesión, para que ningún clic se pierda mientras se resuelve la sesión.

## Accesibilidad y usabilidad

- Estructura semántica: `header`, `nav`, `main`, `section`, `footer`, encabezados jerárquicos y `aria-label` en regiones y botones icónicos.
- Foco visible y estilos `:focus-visible`; enlace de salto al contenido; `aria-live="polite"` en resúmenes y grillas que se actualizan; `role="alert"` en mensajes de error.
- Modales con `role="dialog"`, `aria-modal="true"`, `aria-hidden` y cierre con teclado `Escape` (implementado en `confirmar()` y en los modales de la interfaz).
- Mensajes de error del backend traducidos y mostrados junto al formulario correspondiente.
- Diseño responsive: la cabecera se convierte en menú desplegable en pantallas pequeñas; las grillas usan `auto-fill`/`minmax`.
- Estados vacíos explícitos ("Aún no hay...", "Tu lista está vacía...") para evitar pantallas en blanco.
- `body::before` con `pointer-events: none`; `scroll-behavior: smooth` con desplazamientos instantáneos en las pruebas Selenium para evitar clics durante el desplazamiento.

## Recursos estáticos protegidos y caché

- `js/`, `css/` e `img/` son públicos en `SecurityConfig`.
- El frontend no guarda tokens en `localStorage`; el token CSRF vive en memoria y se renueva con `/api/auth/csrf`, mientras que la sesión depende de la cookie `JSESSIONID` (no accesible desde JavaScript).
