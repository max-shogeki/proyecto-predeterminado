# Semana 10 — Interacción con elementos del DOM

| Elemento | Detalle |
|---|---|
| Tema | Interacción con elementos del DOM; iteraciones con elementos DOM de una página web; acciones (clic, escribir, seleccionar). |
| Indicador de logro | Implementa iteraciones e interacciones con elementos DOM de una página web con Selenium WebDriver. |
| Instrumento | [Rúbrica](rubrica.md) |
| Proyecto | AnimeWorld (`main`) |
| Fecha de verificación | 22/12/2026 |

El proyecto vigente es **AnimeWorld** (Spring Boot 4 / Java 21, catálogo de 125 animes, identidad visual oscura). Las ramas históricas `semana-01` a `semana-16` conservan la evidencia original del proyecto Biblio; esta carpeta documenta la evidencia equivalente de AnimeWorld en `main`.

Automatiza flujos reales con clics, escritura, selección, esperas sobre listas y navegación entre páginas de AnimeWorld.

## Evidencias en AnimeWorld

- `pages/BasePage.java`: `click` con desplazamiento instantáneo, `type` con `clear` y `sendKeys`, `textIsVisible`.
- `SeleniumTecnicasAvanzadasTest`: escritura en `#f-q`, selección de género con `Select` y envío del formulario.
- `AnimeWorldUiSeleniumTest`: registro de usuario, búsqueda, favorito, alta/edición en Mi lista, login demo, edición de perfil, panel admin y pestañas.
- Iteración de resultados en la búsqueda de «Frieren» y espera de `findElements(...).size()`.

**Instrumento de evaluación:** [Rúbrica](rubrica.md)

## Verificación

Suite completa del 22/12/2026: 10 pruebas Selenium, 0 fallos, incluyendo registro, login, favoritos, lista, perfil, panel admin y filtros.

## Matriz de la semana

| Criterio o caso | Evidencia | Resultado |
|---|---|---|
| Clic y escritura | `BasePage.click`, `BasePage.type` | Verificado |
| Selección de opciones | `Select` sobre `#f-genero` | Verificado |
| Iteración sobre resultados | Búsqueda «Frieren» en `AnimeWorldUiSeleniumTest` | Verificado |
| Flujos E2E | Registro, favoritos, Mi lista, perfil, admin | Verificado |

## Autoevaluación

- [x] Evidencia identificada y verificable en el repositorio.
- [x] Resultado de ejecución registrado con fecha (22/12/2026).
- [x] Instrumento de evaluación completo.
- [x] Documentación en español.
