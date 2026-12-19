# Matriz de automatización con Newman — Semana 6

Trazabilidad de la ejecución automatizada: colección + entorno + CSV, iteraciones, peticiones, aserciones y reportes.

## 1. Insumos de la ejecución

| Insumo | Archivo | Contenido |
|---|---|---|
| Colección | `postman/Biblio-TAPF.postman_collection.json` | 4 carpetas, 17 peticiones, 33 scripts `pm.test` |
| Entorno | `postman/Biblio-TAPF.postman_environment.json` | `baseUrl` y `publicApiUrl` |
| Datos | `postman/datos-prestamos.csv` | 6 filas de escenarios de préstamo |
| Script | `newman/run-newman.ps1` | Ejecución y generación de reportes |
| Scripts npm | `package.json` | `test:api`, `test:api:data`, `test:api:report`, `test:api:html` |

## 2. Colección ampliada

| Carpeta | Peticiones | `pm.test` |
|---|---|---|
| `01 — Libros (Biblio)` | 4 | 9 |
| `02 — Préstamos (Biblio)` | 7 | 13 |
| `03 — API pública (JSONPlaceholder)` | 5 | 9 |
| `04 — Préstamos parametrizados (CSV)` | 1 | 2 |
| **Total** | **17** | **33** |

La carpeta `04` contiene la petición `API-12`, que reemplaza `idEstudiante`, `stock` y `prestamosActivos` con variables de iteración `{{...}}` del CSV.

## 3. Escenarios del CSV

| Fila | Caso | `idEstudiante` | `stock` | `prestamosActivos` | `esperadoStatus` | `esperadoTexto` |
|---|---|---|---|---|---|---|
| 1 | Autorizado básico | 1 | 2 | 1 | 200 | AUTORIZADO |
| 2 | Sin stock | 1 | 0 | 0 | 400 | DENEGADO |
| 3 | Estudiante inactivo | 2 | 1 | 0 | 400 | DENEGADO |
| 4 | Estudiante inexistente | 99 | 1 | 0 | 400 | DENEGADO |
| 5 | Límite de préstamos | 1 | 1 | 3 | 400 | DENEGADO |
| 6 | Límite permitido (2 préstamos) | 1 | 1 | 2 | 200 | AUTORIZADO |

Cada fila ejecuta la colección completa y, en la petición `API-12`, valida el estado y el texto esperados con `pm.iterationData`.

## 4. Cálculo de la ejecución

| Métrica | Cálculo | Resultado |
|---|---|---|
| Iteraciones | 6 filas del CSV | 6 |
| Peticiones | 17 peticiones × 6 iteraciones | 102 |
| Scripts de prueba | 17 scripts × 6 iteraciones | 102 |
| Aserciones | 33 `pm.test` × 6 iteraciones | 198 |
| Fallos | — | 0 |

## 5. Reportes generados

| Formato | Comando | Archivo |
|---|---|---|
| Consola | `npm run test:api:data` | salida estándar |
| JSON | `npm run test:api:report` | `newman/reportes/newman-report.json` |
| JUnit | `npm run test:api:report` | `newman/reportes/newman-junit.xml` |
| HTML | `npm run test:api:html` | `newman/reportes/newman-report.html` |

## 6. Criterios de aceptación

- La ejecución completa termina con `0 failed` en iteraciones, peticiones, scripts y aserciones.
- El CSV es UTF-8 y usa una fila por escenario con los mismos nombres de columna que las variables de iteración.
- Los reportes se generan en `newman/reportes/`, ignorado por Git salvo `.gitkeep`.
- Un fallo de aserción debe reflejarse en el código de salida de Newman para poder integrarse en CI.
