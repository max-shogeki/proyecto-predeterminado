# Semana 02 — Fundamentos y diseño de casos de prueba

| Elemento | Detalle |
|---|---|
| Tema | Introducción a QA, QC y Testing; tipos de pruebas y automatización; diseño de casos de prueba; método del camino básico. |
| Indicador de logro | Identifica las pruebas automatizadas a partir de requerimientos y criterios de aceptación. |
| Instrumento | [Lista de cotejo](lista-cotejo.md) |
| Proyecto | AnimeWorld (`main`) |
| Fecha de verificación | 22/12/2026 |

El proyecto vigente es **AnimeWorld** (Spring Boot 4 / Java 21, catálogo de 125 animes, identidad visual oscura). Las ramas históricas `semana-01` a `semana-16` conservan la evidencia original del proyecto Biblio; esta carpeta documenta la evidencia equivalente de AnimeWorld en `main`.

Diseña casos válidos, inválidos y de límite, los relaciona con requisitos y documenta un ejemplo de camino básico sobre la lógica de negocio de AnimeWorld.

## Evidencias en AnimeWorld

- `docs/pruebas.md`: estrategia por niveles y matriz de 55 casos automatizados.
- `docs/semana-02/README.md`: diseño de casos y traza del método del camino básico sobre `ListaService.guardar`.
- `docs/api.md` y `docs/seguridad.md`: requisitos, roles, códigos HTTP y criterios de aceptación.
- `ListaServiceTest` (8) y `AnimeWorldApiIntegrationTest` (17): casos de negocio y de API.

**Instrumento de evaluación:** [Lista de cotejo](lista-cotejo.md)

## Verificación

La suite completa del 22/12/2026 ejecutó los 25 casos de `ListaServiceTest` y `AnimeWorldApiIntegrationTest` con 0 fallos, dentro de las 55 pruebas JUnit.

## Matriz de la semana

| Criterio o caso | Evidencia | Resultado |
|---|---|---|
| Casos con datos válidos, inválidos y de límite | `ListaServiceTest`, `AnimeWorldApiIntegrationTest` | 25 casos, 0 fallos |
| Trazabilidad requisito → prueba | `docs/pruebas.md` | Verificado |
| Criterios de aceptación de la API | `docs/api.md`, `docs/seguridad.md` | Documentado |
| Método del camino básico | Sección «Camino básico» de esta guía | Documentado |

## Diseño de casos de prueba

Se aplican las técnicas de partición de equivalencia, valores límite y transición de estados sobre los requisitos de la API y de la lista personal:

| Requisito | Caso válido | Caso inválido / límite | Prueba automatizada |
|---|---|---|---|
| Registro de usuario | usuario y correo nuevos con contraseña válida (201) | campos vacíos (400), username o correo duplicado (409) | `registroCreaUsuarioConPasswordCifradoYDejaSesionIniciada`, `registroInvalidoYDuplicadosDevuelvenErroresClaros` |
| Búsqueda y filtros | búsqueda «Frieren» con filtros combinados (200) | orden inválido o temporada inválida (409) | `busquedaYFiltrosCombinadosDevuelvenResultadosCoherentes`, `filtrosAvanzadosSeCombinanConGenerosNuevos` |
| Lista personal | seguimiento con estado y progreso dentro de rango | progreso negativo o mayor al total, entrada inexistente | `ListaServiceTest.elProgresoSeLimitaAlRangoValido` (4 casos), `eliminarUnAnimeQueNoEstaEnLaListaInformaRecursoNoEncontrado` |
| Autorización | `admin` accede a administración | `demo` recibe 403; sin sesión 401 | `usuarioNormalNoPuedeAccederAlPanelDeAdministracion`, `laApiPrivadaSinSesionResponde401EnJson` |

## Camino básico

En `ListaService.guardar` la lógica de negocio concentra estas decisiones:

1. `request.estado() == COMPLETADO && request.progreso() == null` → completa todos los episodios.
2. `request.estado() == PENDIENTE && request.progreso() == null` → reinicia el progreso a 0.
3. `Math.max(0, Math.min(progreso, maximo))` → limita el progreso al rango `0..episodios`.
4. `request.puntuacionPersonal() != null` → actualiza la puntuación; si es nulo conserva la anterior.
5. `entradas.findByUsuarioIdAndAnimeId(...).orElseGet(...)` → crea o actualiza la entrada.

Cada ruta se cubre con `ListaServiceTest`: completado sin progreso, pendiente sin progreso, progreso fuera de rango (parametrizado), conservación de puntuación y eliminación de entrada inexistente. El camino básico se completa además con las pruebas de API que verifican la respuesta HTTP y la persistencia.

## Autoevaluación

- [x] Evidencia identificada y verificable en el repositorio.
- [x] Resultado de ejecución registrado con fecha (22/12/2026).
- [x] Instrumento de evaluación completo.
- [x] Documentación en español.
