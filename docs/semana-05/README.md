# Semana 05 — Pruebas de integración de API con Postman

| Elemento | Detalle |
|---|---|
| Tema | Introducción a las pruebas de integración; pruebas de API y tipos de peticiones; diseño de pruebas sobre una API pública; scripts y colecciones en Postman. |
| Indicador de logro | Implementa el diseño de pruebas de integración con la herramienta Postman. |
| Instrumento | [Rúbrica](rubrica.md) |
| Proyecto | AnimeWorld (`main`) |
| Fecha de verificación | 22/12/2026 |

El proyecto vigente es **AnimeWorld** (Spring Boot 4 / Java 21, catálogo de 125 animes, identidad visual oscura). Las ramas históricas `semana-01` a `semana-16` conservan la evidencia original del proyecto Biblio; esta carpeta documenta la evidencia equivalente de AnimeWorld en `main`.

Diseña una colección Postman ejecutable que valida CSRF, autenticación, sesión, catálogo, validación de parámetros y autorización.

## Evidencias en AnimeWorld

- `testing/postman/AnimeWorld.postman_collection.json`: 6 solicitudes encadenadas (token CSRF, login demo, sesión, catálogo paginado, orden inválido 409, acceso administrativo denegado 403).
- `testing/postman/README.md`: instrucciones de importación y ejecución.
- `AnimeWorldApiIntegrationTest` (17) y `SeguridadIntegrationTest` (7): integración equivalente en JUnit/MockMvc.
- `docs/api.md`: contratos de los endpoints.

**Instrumento de evaluación:** [Rúbrica](rubrica.md)

## Verificación

La colección se ejecutó con Newman el 22/12/2026 contra el JAR en `http://localhost:8080`: 6 solicitudes, 6 scripts de prueba, 6 aserciones, 0 fallos.

## Matriz de la semana

| Criterio o caso | Evidencia | Resultado |
|---|---|---|
| 01 - Obtener token CSRF | GET `/api/auth/csrf` | 200 y token guardado |
| 02 - Iniciar sesión como demo | POST `/api/auth/login` con `X-XSRF-TOKEN` | 200, sesión y cookie |
| 03 - Consultar sesión actual | GET `/api/auth/me` | 200, autenticado=true |
| 04 - Consultar catálogo público | GET `/api/animes?pagina=0&tamano=5` | 200, contenido y total |
| 05 - Validar parámetro de orden inválido | GET `/api/animes?orden=orden-inexistente` | 409 con mensaje |
| 06 - Usuario normal no accede a administración | GET `/api/admin/estadisticas` como demo | 403 |

## Autoevaluación

- [x] Evidencia identificada y verificable en el repositorio.
- [x] Resultado de ejecución registrado con fecha (22/12/2026).
- [x] Instrumento de evaluación completo.
- [x] Documentación en español.
