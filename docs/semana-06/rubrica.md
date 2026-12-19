# Rúbrica — Semana 6: automatización de pruebas de integración con Newman

Niveles: **Logrado (3)**, **En proceso (2)**, **Inicio (1)**.

| N.º | Criterio | Logrado (3) | En proceso (2) | Inicio (1) | Evidencia | Autoevaluación |
|---|---|---|---|---|---|---|
| 1 | Explica la necesidad de automatizar la colección | Compara Postman manual con Newman y justifica repetibilidad y CI | Menciona Newman sin justificar | No explica | `newman-automatizacion.md` §1 | Logrado |
| 2 | Configura el proyecto Node | `package.json` con `newman` y `newman-reporter-htmlextra` y scripts npm | Scripts sin dependencias | No configura | `package.json` | Logrado |
| 3 | Prepara entorno y colección | Entorno con `baseUrl`/`publicApiUrl`, 4 carpetas y 17 peticiones | Sin entorno | Colección incompleta | `postman/` | Logrado |
| 4 | Diseña datos externos | CSV UTF-8 con 6 escenarios y columnas de entrada/salida | Menos de 6 escenarios | Datos dentro de la petición | `postman/datos-prestamos.csv` | Logrado |
| 5 | Parametriza la petición con `pm.iterationData` | `API-12` lee `idEstudiante`, `stock`, `prestamosActivos`, `esperadoStatus` y `esperadoTexto` | Usa variables estáticas | No parametriza | `matriz-newman.md` §2–§3 | Logrado |
| 6 | Ejecuta con datos y verifica | 6 iteraciones, 102 peticiones, 33 aserciones por iteración, 198 aserciones, 0 fallos | Ejecuta sin CSV | No ejecuta | `README.md` §Resultados | Logrado |
| 7 | Genera reportes reproducibles | JSON, JUnit y HTML mediante scripts npm y `run-newman.ps1` | Solo salida por consola | Sin reportes | `matriz-newman.md` §5 | Logrado |
| 8 | Documenta diagnóstico y CI | Tabla de solución de problemas y ejemplo de paso GitHub Actions | Solo comandos | No documenta | `newman-automatizacion.md` §6 y §8 | Logrado |

## Sustento

- **Criterios 1 y 2:** la guía explica la automatización en consola y el `package.json` declara Newman 6.2.1 y htmlextra 1.23.1.
- **Criterios 3 y 4:** la colección tiene 17 peticiones y 33 `pm.test`; el CSV contiene 6 filas de escenarios que cubren R1–R4.
- **Criterios 5 y 6:** `17 × 6 = 102` peticiones y `33 × 6 = 198` aserciones ejecutadas sin fallos.
- **Criterios 7 y 8:** los scripts `test:api:report` y `test:api:html` producen reportes JSON, JUnit y HTML; la guía incluye integración CI y solución de problemas.
