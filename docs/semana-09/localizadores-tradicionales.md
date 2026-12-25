# Semana 09 — Proyecto de localizadores tradicionales (20 elementos)

**Clase:** `src/test/java/pe/edu/iesptecnojuliaca/animeworld/SeleniumLocalizadoresTradicionalesTest.java`  
**Aplicación web del ejercicio:** AnimeWorld (`login.html`, `registro.html` e `index.html`).

## Objetivo

Automatizar con Selenium WebDriver la interacción con **20 elementos web** de
AnimeWorld usando los ocho localizadores tradicionales, **cada uno exactamente
dos veces**:

`id`, `name`, `className`, `tagName`, `linkText`, `partialLinkText`,
`cssSelector` y `xpath`.

Como 8 localizadores × 2 usos = 16 invocaciones y se necesitan 20 elementos, tres
invocaciones trabajan con listas de elementos (`findElements`):

| Invocación con lista | Elementos que maneja |
|---|---:|
| `By.className("nav-link")` en el menú principal | 3 |
| `By.tagName("a")` en el login | 2 |
| `By.cssSelector("#grid-populares .tarjeta-anime")` | 2 |

Así se obtienen 13 invocaciones de un elemento + 7 elementos de listas = **20
elementos**, manteniendo **2 invocaciones por localizador**.

## Elementos interactuados

| N.º | Página | Elemento | Localizador |
|---:|---|---|---|
| 1 | login | Botón «Rellenar demo» | `By.id("btn-demo")` |
| 2 | login | Campo «Usuario o correo» | `By.name("usernameOrEmail")` |
| 3 | login | Mensaje de error del login | `By.className("mensaje-error")` |
| 4 | login | Formulario de login | `By.tagName("form")` |
| 5 | login | Enlace «Saltar al contenido» | `By.tagName("a")` (lista, 1.º) |
| 6 | login | Enlace de la marca AnimeWorld | `By.tagName("a")` (lista, 2.º) |
| 7 | login | Enlace «Regístrate gratis» | `By.linkText("Regístrate gratis")` |
| 8 | login | Enlace «Volver al inicio» | `By.partialLinkText("Volver al inicio")` |
| 9 | login | Botón «Entrar a AnimeWorld» | `By.cssSelector("#form-login button[type='submit']")` |
| 10 | login | Título «Iniciar sesión» | `By.xpath("//h1[normalize-space()='Iniciar sesión']")` |
| 11 | registro | Campo contraseña | `By.id("reg-password")` |
| 12 | registro | Campo nombre visible | `By.name("nombre")` |
| 13 | registro | Enlace «Inicia sesión» | `By.linkText("Inicia sesión")` |
| 14 | registro | Enlace «Volver al inicio» | `By.partialLinkText("Volver al inicio")` |
| 15 | registro | Título «Crear cuenta» | `By.xpath("//h1[normalize-space()='Crear cuenta']")` |
| 16 | inicio | Enlace de menú «Inicio» | `By.className("nav-link")` (lista, 1.º) |
| 17 | inicio | Enlace de menú «Explorar» | `By.className("nav-link")` (lista, 2.º) |
| 18 | inicio | Enlace de menú «Mi lista» | `By.className("nav-link")` (lista, 3.º) |
| 19 | inicio | Tarjeta de tendencia 1 | `By.cssSelector("#grid-populares .tarjeta-anime")` (lista, 1.ª) |
| 20 | inicio | Tarjeta de tendencia 2 | `By.cssSelector("#grid-populares .tarjeta-anime")` (lista, 2.ª) |

## Distribución de localizadores

| Localizador | Invocaciones | Elementos manejados |
|---|---:|---:|
| `id` | 2 | 2 |
| `name` | 2 | 2 |
| `className` | 2 | 4 |
| `tagName` | 2 | 3 |
| `linkText` | 2 | 2 |
| `partialLinkText` | 2 | 2 |
| `cssSelector` | 2 | 3 |
| `xpath` | 2 | 2 |
| **Total** | **16** | **20** |

## Ejecución

```powershell
.\mvnw.cmd -Dtest=SeleniumLocalizadoresTradicionalesTest test
```

La prueba abre Chrome en modo headless, levanta AnimeWorld en un puerto aleatorio
con una base H2 en memoria y verifica al final, con aserciones, que cada
localizador se invocó dos veces y que se interactuó con 20 elementos.

**Resultado de la verificación (23/12/2026):** 1 prueba ejecutada, 0 fallos.
