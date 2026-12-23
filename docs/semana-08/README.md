# Semana 08 — Selenium WebDriver y pruebas cross browser

| Elemento | Detalle |
|---|---|
| Tema | Instalación y configuración de Selenium WebDriver; cross browser con Selenium WebDriver; módulo Driver de Selenium. |
| Indicador de logro | Instala Selenium WebDriver para elaborar scripts de pruebas funcionales. |
| Instrumento | [Lista de cotejo](lista-cotejo.md) |
| Proyecto | AnimeWorld (`main`) |
| Fecha de verificación | 22/12/2026 |

El proyecto vigente es **AnimeWorld** (Spring Boot 4 / Java 21, catálogo de 125 animes, identidad visual oscura). Las ramas históricas `semana-01` a `semana-16` conservan la evidencia original del proyecto Biblio; esta carpeta documenta la evidencia equivalente de AnimeWorld en `main`.

Configura Selenium WebDriver 4 con Chrome y Edge en modo headless y ejecuta la suite funcional completa contra el servidor real de Spring Boot.

## Evidencias en AnimeWorld

- `pom.xml`: dependencia `selenium-java` en alcance de pruebas.
- `NavegadoresSeleniumTest`: 2 casos parametrizados (`chrome`, `edge`) con `ChromeOptions`/`EdgeOptions` headless, ventana 1440×1000; si un navegador no está instalado se omite con `Assumptions`.
- `AnimeWorldUiSeleniumTest` (4), `AnimeWorldPageObjectSeleniumTest` (1), `SeleniumTecnicasAvanzadasTest` (3).
- Resultado real del 22/12/2026: 10 pruebas Selenium, 0 fallos; Chrome y Edge ejecutados localmente.

**Instrumento de evaluación:** [Lista de cotejo](lista-cotejo.md)

## Verificación

Comando: `./mvnw.cmd clean test`. Las pruebas levantan la aplicación en un puerto aleatorio y usan H2 en memoria (`animeworld-ui`).

## Matriz de la semana

| Criterio o caso | Evidencia | Resultado |
|---|---|---|
| Chrome headless en la portada editorial | `NavegadoresSeleniumTest` caso chrome | Aprobado |
| Edge headless en la portada editorial | `NavegadoresSeleniumTest` caso edge | Aprobado |
| Suite funcional UI | `AnimeWorldUiSeleniumTest` (4) | Aprobada |
| Page Object Model y técnicas avanzadas | `AnimeWorldPageObjectSeleniumTest` (1), `SeleniumTecnicasAvanzadasTest` (3) | Aprobadas |

## Autoevaluación

- [x] Evidencia identificada y verificable en el repositorio.
- [x] Resultado de ejecución registrado con fecha (22/12/2026).
- [x] Instrumento de evaluación completo.
- [x] Documentación en español.
