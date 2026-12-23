# Semana 13 — Manejo de excepciones en Selenium WebDriver

| Elemento | Detalle |
|---|---|
| Tema | ElementNotVisibleException, NoSuchElementException, TimeoutException y otras excepciones. |
| Indicador de logro | Implementa el manejo de excepciones en Selenium WebDriver para asegurar el correcto funcionamiento de los scripts. |
| Instrumento | [Rúbrica](rubrica.md) |
| Proyecto | AnimeWorld (`main`) |
| Fecha de verificación | 22/12/2026 |

El proyecto vigente es **AnimeWorld** (Spring Boot 4 / Java 21, catálogo de 125 animes, identidad visual oscura). Las ramas históricas `semana-01` a `semana-16` conservan la evidencia original del proyecto Biblio; esta carpeta documenta la evidencia equivalente de AnimeWorld en `main`.

Comprueba excepciones esperadas y aplica esperas explícitas en lugar de la API obsoleta ElementNotVisibleException.

## Evidencias en AnimeWorld

- `SeleniumTecnicasAvanzadasTest.manejoDeExcepcionesInformaElementosAusentesYTimeouts`: verifica `NoSuchElementException` y `TimeoutException`.
- `docs/pruebas.md`: nota sobre `ElementNotVisibleException` (obsoleta en Selenium 4) y uso de `visibilityOfElementLocated` + `TimeoutException`.
- `BasePage.wait`: ignora `StaleElementReferenceException` durante las esperas; `AnimeWorldUiSeleniumTest` captura la excepción en la búsqueda en tiempo real.
- Resultado real del 22/12/2026: 3/3 en `SeleniumTecnicasAvanzadasTest`, 0 fallos.

**Instrumento de evaluación:** [Rúbrica](rubrica.md)

## Verificación

Comando: `./mvnw.cmd test "-Dtest=SeleniumTecnicasAvanzadasTest"`. Resultado real: 3 pruebas, 0 fallos.

## Matriz de la semana

| Criterio o caso | Evidencia | Resultado |
|---|---|---|
| `NoSuchElementException` | Elemento ausente en el DOM | Verificado |
| `TimeoutException` | Elemento que no llega a ser visible dentro del tiempo | Verificado |
| `StaleElementReferenceException` | Ignorada en `BasePage.wait` y capturada en búsqueda | Verificado |
| `ElementNotVisibleException` | Sustituida por espera de visibilidad moderna | Documentado |

## Autoevaluación

- [x] Evidencia identificada y verificable en el repositorio.
- [x] Resultado de ejecución registrado con fecha (22/12/2026).
- [x] Instrumento de evaluación completo.
- [x] Documentación en español.
