# Semana 09 — Localizadores tradicionales en Selenium WebDriver

| Elemento | Detalle |
|---|---|
| Tema | Localizadores tradicionales en Selenium; selectores básicos; manejo de elementos en Selenium WebDriver. |
| Indicador de logro | Identifica elementos DOM de una página y maneja elementos HTML usando Selenium WebDriver. |
| Instrumento | [Rúbrica](rubrica.md) |
| Proyecto | AnimeWorld (`main`) |
| Fecha de verificación | 22/12/2026 |

El proyecto vigente es **AnimeWorld** (Spring Boot 4 / Java 21, catálogo de 125 animes, identidad visual oscura). Las ramas históricas `semana-01` a `semana-16` conservan la evidencia original del proyecto Biblio; esta carpeta documenta la evidencia equivalente de AnimeWorld en `main`.

Localiza elementos reales de AnimeWorld por ID y CSS y verifica su presencia, visibilidad y contenido antes de iterar.

## Evidencias en AnimeWorld

- `pages/LoginPage.java`: `By.id("login-usuario")`, `By.id("login-password")`, `By.id("btn-login")`, `By.id("btn-demo")`, `By.id("login-mensaje")`.
- `pages/HomePage.java`: `By.cssSelector("#hero-contenido .hero-titulo")`, `By.id("zona-usuario")`, `By.id("nav-admin")`.
- `AnimeWorldUiSeleniumTest`: `By.id("f-q")`, `#form-filtros button[type='submit']`, `#resumen-resultados`, tarjetas de resultados y enlaces a la ficha.
- `SeleniumTecnicasAvanzadasTest`: localizadores por ID y CSS dentro de `#form-filtros`.
- `SeleniumLocalizadoresTradicionalesTest`: proyecto de 20 elementos con los ocho localizadores tradicionales usados exactamente dos veces cada uno. Ver [localizadores-tradicionales.md](localizadores-tradicionales.md).

**Instrumento de evaluación:** [Rúbrica](rubrica.md)

## Verificación

Suite completa del 25/12/2026: 11 pruebas Selenium, 0 fallos. Los localizadores están centralizados en las páginas y en las clases de prueba.

## Matriz de la semana

| Criterio o caso | Evidencia | Resultado |
|---|---|---|
| Selector por ID | `login-usuario`, `btn-demo`, `zona-usuario` | Verificado |
| Selector por CSS | `#hero-contenido .hero-titulo`, `#form-filtros button[type='submit']` | Verificado |
| Ocho localizadores tradicionales | `SeleniumLocalizadoresTradicionalesTest`: 20 elementos, 2 usos por localizador (`id`, `name`, `className`, `tagName`, `linkText`, `partialLinkText`, `cssSelector`, `xpath`) | Verificado |
| Manejo de listas de elementos | Búsqueda de «Frieren» y lectura de tarjetas de resultados | Verificado |
| Elementos ocultos/visibilidad | Enlace `Admin` oculto para invitados con `hidden` | Verificado |

## Autoevaluación

- [x] Evidencia identificada y verificable en el repositorio.
- [x] Resultado de ejecución registrado con fecha (22/12/2026).
- [x] Instrumento de evaluación completo.
- [x] Documentación en español.
