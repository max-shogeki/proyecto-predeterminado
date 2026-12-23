# Semana 03 — Diseño de pruebas unitarias: caja blanca y cobertura

| Elemento | Detalle |
|---|---|
| Tema | Diseño de pruebas unitarias; método del camino básico; cobertura de código. |
| Indicador de logro | Aplica las pruebas de caja blanca para el diseño de pruebas unitarias. |
| Instrumento | [Rúbrica](rubrica.md) |
| Proyecto | AnimeWorld (`main`) |
| Fecha de verificación | 22/12/2026 |

El proyecto vigente es **AnimeWorld** (Spring Boot 4 / Java 21, catálogo de 125 animes, identidad visual oscura). Las ramas históricas `semana-01` a `semana-16` conservan la evidencia original del proyecto Biblio; esta carpeta documenta la evidencia equivalente de AnimeWorld en `main`.

Usa JaCoCo para medir cobertura y diseña pruebas unitarias sobre las ramas de caché, respaldo y reglas de progreso.

## Evidencias en AnimeWorld

- `pom.xml`: `jacoco-maven-plugin` 0.8.16 con objetivos `prepare-agent` y `report` en la fase `test`.
- `target/site/jacoco/index.html` y `target/site/jacoco/jacoco.csv`: reporte generado en la ejecución local.
- `JikanServiceTest` (5): parseo, caché dentro del TTL, error HTTP, consulta corta y respuesta no JSON.
- `ListaServiceTest` (8): completado, pendiente, límites de progreso, puntuación previa y recurso inexistente.
- Resultado real del 22/12/2026: instrucciones 93.3 %, ramas 64.0 %, líneas 89.3 %, métodos 86.6 % (12,142/13,013 instrucciones; 300/469 ramas).

**Instrumento de evaluación:** [Rúbrica](rubrica.md)

## Verificación

Comando: `./mvnw.cmd clean test`. El reporte queda en `target/site/jacoco/index.html`. Cobertura medida con JaCoCo 0.8.16 sobre el total del proyecto.

## Matriz de la semana

| Criterio o caso | Evidencia | Resultado |
|---|---|---|
| Cobertura de instrucciones | JaCoCo: 12,142 cubiertas de 13,013 | 93.3 % |
| Cobertura de ramas | JaCoCo: 300 cubiertas de 469 | 64.0 % |
| Cobertura de líneas | JaCoCo: 1,539 cubiertas de 1,723 | 89.3 % |
| Cobertura de métodos | JaCoCo: 382 cubiertos de 441 | 86.6 % |
| Ramas de negocio cubiertas | `JikanServiceTest`, `ListaServiceTest` | Verificado |

## Autoevaluación

- [x] Evidencia identificada y verificable en el repositorio.
- [x] Resultado de ejecución registrado con fecha (22/12/2026).
- [x] Instrumento de evaluación completo.
- [x] Documentación en español.
