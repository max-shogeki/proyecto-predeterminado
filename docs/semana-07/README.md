# Semana 07 — Pruebas funcionales con Selenium IDE

| Elemento | Detalle |
|---|---|
| Tema | Introducción a las pruebas funcionales; introducción a Selenium IDE; creación de scripts con Selenium IDE. |
| Indicador de logro | Identifica la automatización de pruebas funcionales utilizando el framework Selenium IDE. |
| Instrumento | [Rúbrica](rubrica.md) |
| Proyecto | AnimeWorld (`main`) |
| Fecha de verificación | 22/12/2026 |

El proyecto vigente es **AnimeWorld** (Spring Boot 4 / Java 21, catálogo de 125 animes, identidad visual oscura). Las ramas históricas `semana-01` a `semana-16` conservan la evidencia original del proyecto Biblio; esta carpeta documenta la evidencia equivalente de AnimeWorld en `main`.

Implementa un escenario Selenium IDE de inicio de sesión demo y lo ejecuta con selenium-side-runner en Chrome headless.

## Evidencias en AnimeWorld

- `testing/selenium-ide/AnimeWorld.side`: suite «Flujos básicos de autenticación», caso «Inicio de sesión demo» con 8 comandos.
- `testing/selenium-ide/package.json`, `.side.yml` y `README.md`: ejecución reproducible con `npm run test:ide` (Chrome headless).
- `testing/selenium-ide/evidencias/ejecucion-2026-12-22.txt` y `resultado-2026-12-22.json`: 1 suite y 1 prueba aprobadas, 0 fallos.
- Compatibilidad: `assertLocation` se reemplazó por `assertTitle`; `assertText` se aplicó al span del nombre del usuario.

**Instrumento de evaluación:** [Rúbrica](rubrica.md)

## Verificación

Comando: `cd testing/selenium-ide; npm install; npm run test:ide` con AnimeWorld en `http://localhost:8080`. Resultado real: PASS, 1 prueba aprobada en 4.5 s, código de salida 0.

## Matriz de la semana

| Criterio o caso | Evidencia | Resultado |
|---|---|---|
| Abrir login y esperar campo de usuario | `open /login.html`, `waitForElementVisible id=login-usuario` | Aprobado |
| Rellenar credenciales demo y verificar valor | `click id=btn-demo`, `assertValue id=login-usuario demo` | Aprobado |
| Iniciar sesión y esperar la portada | `click id=btn-login`, `waitForElementVisible css=#hero-contenido .hero-titulo` | Aprobado |
| Verificar título y usuario autenticado | `assertTitle`, `assertText` sobre el nombre «Demo Otaku» | Aprobado |

## Autoevaluación

- [x] Evidencia identificada y verificable en el repositorio.
- [x] Resultado de ejecución registrado con fecha (22/12/2026).
- [x] Instrumento de evaluación completo.
- [x] Documentación en español.
