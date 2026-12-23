# Semana 14 — Patrones de diseño: Page Object Model

| Elemento | Detalle |
|---|---|
| Tema | Conceptos de Page Object Model (POM); implementación y organización de un proyecto con POM. |
| Indicador de logro | Aplica el uso de patrones en el diseño de pruebas automatizadas para estructurar correctamente los scripts. |
| Instrumento | [Rúbrica](rubrica.md) |
| Proyecto | AnimeWorld (`main`) |
| Fecha de verificación | 22/12/2026 |

El proyecto vigente es **AnimeWorld** (Spring Boot 4 / Java 21, catálogo de 125 animes, identidad visual oscura). Las ramas históricas `semana-01` a `semana-16` conservan la evidencia original del proyecto Biblio; esta carpeta documenta la evidencia equivalente de AnimeWorld en `main`.

Organiza la interfaz en clases de página con localizadores y acciones encapsuladas y escribe una prueba E2E que las usa.

## Evidencias en AnimeWorld

- `pages/BasePage.java`: esperas, clic, escritura, visibilidad y texto comunes.
- `pages/LoginPage.java`: apertura, credenciales, botón demo, envío y mensaje.
- `pages/HomePage.java`: espera de carga, título del hero, zona de usuario y visibilidad del enlace Admin.
- `AnimeWorldPageObjectSeleniumTest.demoPuedeIniciarSesionUsandoPageObjects`: login demo con Page Objects y verificación de la portada.
- Resultado real del 22/12/2026: 1/1 prueba POM, 0 fallos.

**Instrumento de evaluación:** [Rúbrica](rubrica.md)

## Verificación

Comando: `./mvnw.cmd test "-Dtest=AnimeWorldPageObjectSeleniumTest"`. Resultado real: 1 prueba, 0 fallos.

## Matriz de la semana

| Criterio o caso | Evidencia | Resultado |
|---|---|---|
| Separación páginas / pruebas | `pages/` y `AnimeWorldPageObjectSeleniumTest` | Verificado |
| Encapsulación de localizadores | `LoginPage`, `HomePage` | Verificado |
| Reutilización de esperas y acciones | `BasePage` | Verificado |
| Flujo E2E con POM | Login demo y verificación de portada | Aprobado |

## Autoevaluación

- [x] Evidencia identificada y verificable en el repositorio.
- [x] Resultado de ejecución registrado con fecha (22/12/2026).
- [x] Instrumento de evaluación completo.
- [x] Documentación en español.
