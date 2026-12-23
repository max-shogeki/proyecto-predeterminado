# Semana 12 — Sincronización y esperas en Selenium WebDriver

| Elemento | Detalle |
|---|---|
| Tema | Esperas implícitas, esperas explícitas y esperas fluidas. |
| Indicador de logro | Implementa el manejo de esperas en Selenium WebDriver para asegurar el correcto funcionamiento de los scripts. |
| Instrumento | [Rúbrica](rubrica.md) |
| Proyecto | AnimeWorld (`main`) |
| Fecha de verificación | 22/12/2026 |

El proyecto vigente es **AnimeWorld** (Spring Boot 4 / Java 21, catálogo de 125 animes, identidad visual oscura). Las ramas históricas `semana-01` a `semana-16` conservan la evidencia original del proyecto Biblio; esta carpeta documenta la evidencia equivalente de AnimeWorld en `main`.

Combina esperas explícitas y fluidas con condiciones concretas y evita mezclar estrategias de sincronización.

## Evidencias en AnimeWorld

- `SeleniumTecnicasAvanzadasTest.esperasExplicitaYFluidaSincronizanLaCargaDeLaPagina`: `WebDriverWait` y `FluentWait` con sondeo de 250 ms; espera implícita en 0.
- `pages/BasePage.java`: `WebDriverWait` de 15 s que ignora `StaleElementReferenceException`.
- `AnimeWorldUiSeleniumTest`: esperas explícitas de visibilidad, URL, texto y cantidad de elementos.
- `NavegadoresSeleniumTest`: espera visible del hero, 18 chips de género y texto de la zona de usuario.

**Instrumento de evaluación:** [Rúbrica](rubrica.md)

## Verificación

Suite completa del 22/12/2026: 10 pruebas Selenium, 0 fallos. La suite se ejecutó sin fallos intermitentes.

## Matriz de la semana

| Criterio o caso | Evidencia | Resultado |
|---|---|---|
| Espera explícita | `WebDriverWait` con `ExpectedConditions` | Verificado |
| Espera fluida | `FluentWait` con intervalo de 250 ms | Verificado |
| Espera implícita | Configurada en 0 para no mezclar estrategias | Verificado |
| Condiciones usadas | Visibilidad, URL, texto y cantidad de elementos | Verificado |

## Autoevaluación

- [x] Evidencia identificada y verificable en el repositorio.
- [x] Resultado de ejecución registrado con fecha (22/12/2026).
- [x] Instrumento de evaluación completo.
- [x] Documentación en español.
