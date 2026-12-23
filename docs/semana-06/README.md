# Semana 06 — Automatización de pruebas de integración con Newman

| Elemento | Detalle |
|---|---|
| Tema | Scripts y colecciones en Postman; automatizar un flujo API con Newman. |
| Indicador de logro | Implementa pruebas de integración automatizadas utilizando Postman y Newman. |
| Instrumento | [Rúbrica](rubrica.md) |
| Proyecto | AnimeWorld (`main`) |
| Fecha de verificación | 22/12/2026 |

El proyecto vigente es **AnimeWorld** (Spring Boot 4 / Java 21, catálogo de 125 animes, identidad visual oscura). Las ramas históricas `semana-01` a `semana-16` conservan la evidencia original del proyecto Biblio; esta carpeta documenta la evidencia equivalente de AnimeWorld en `main`.

Automatiza la colección Postman con Newman mediante un script npm reproducible y reporte JSON.

## Evidencias en AnimeWorld

- `testing/postman/package.json` y `testing/postman/package-lock.json`: `newman` como dependencia y script `test:api`.
- `testing/postman/run-newman.ps1`: verificación de Node, instalación y ejecución con control de errores.
- `testing/postman/reports/newman-report.json`: reporte generado en cada ejecución (ignorado por Git).
- Resultado real del 22/12/2026: `requests: 6 (0 failed)`, `test-scripts: 6 (0 failed)`, `assertions: 6 (0 failed)`, `exit=0`.

**Instrumento de evaluación:** [Rúbrica](rubrica.md)

## Verificación

Comando: `cd testing/postman; npm install; npm run test:api` con la aplicación en `http://localhost:8080`.

## Matriz de la semana

| Criterio o caso | Evidencia | Resultado |
|---|---|---|
| Automatización de la colección completa | `npm run test:api` | 6/6 solicitudes |
| Reporte JSON | `--reporter-json-export reports/newman-report.json` | Generado |
| Compatibilidad con Windows | `run-newman.ps1` | Documentado |
| Corrección de scripts | Variable `const data` renombrada a `const resp` para evitar colisión con Newman | Aplicada y verificada |

## Autoevaluación

- [x] Evidencia identificada y verificable en el repositorio.
- [x] Resultado de ejecución registrado con fecha (22/12/2026).
- [x] Instrumento de evaluación completo.
- [x] Documentación en español.
