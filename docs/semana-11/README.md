# Semana 11 — Localizadores relativos y Select

| Elemento | Detalle |
|---|---|
| Tema | Localizadores relativos: near, left, right, top, down; selección de elementos Select. |
| Indicador de logro | Implementa estrategias avanzadas de localización de elementos HTML usando Selenium WebDriver. |
| Instrumento | [Rúbrica](rubrica.md) |
| Proyecto | AnimeWorld (`main`) |
| Fecha de verificación | 22/12/2026 |

El proyecto vigente es **AnimeWorld** (Spring Boot 4 / Java 21, catálogo de 125 animes, identidad visual oscura). Las ramas históricas `semana-01` a `semana-16` conservan la evidencia original del proyecto Biblio; esta carpeta documenta la evidencia equivalente de AnimeWorld en `main`.

Ubica controles por posición relativa respecto a otro elemento y selecciona opciones reales con la clase Select de Selenium.

## Evidencias en AnimeWorld

- `SeleniumTecnicasAvanzadasTest.localizadoresRelativosYSelectPermitenFiltrarElCatalogo`.
- `RelativeLocator.with(By.tagName("select")).below(genero)` y `RelativeLocator.with(By.tagName("label")).near(genero)`.
- `new Select(selectorGenero)` para elegir un género y enviar el formulario de filtros.
- Resultado real del 22/12/2026: 3/3 pruebas de `SeleniumTecnicasAvanzadasTest`, 0 fallos.

**Instrumento de evaluación:** [Rúbrica](rubrica.md)

## Verificación

Comando: `./mvnw.cmd test "-Dtest=SeleniumTecnicasAvanzadasTest"` o suite completa. Resultado real: 3 pruebas, 0 fallos.

## Matriz de la semana

| Criterio o caso | Evidencia | Resultado |
|---|---|---|
| Localizador relativo `below` | Selector de año respecto al selector de género | Verificado |
| Localizador relativo `near` | Etiqueta asociada al selector de género | Verificado |
| Selección con `Select` | Género real del catálogo | Verificado |
| Búsqueda + envío del formulario | URL con `q=Frieren` verificada con `ExpectedConditions.urlContains` | Verificado |

## Autoevaluación

- [x] Evidencia identificada y verificable en el repositorio.
- [x] Resultado de ejecución registrado con fecha (22/12/2026).
- [x] Instrumento de evaluación completo.
- [x] Documentación en español.
