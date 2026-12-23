# Semana 16 — Pruebas automatizadas con base de datos

| Elemento | Detalle |
|---|---|
| Tema | Estrategias de aislamiento de datos; definición de pruebas basadas en datos; conectividad y consultas a base de datos. |
| Indicador de logro | Implementa estrategias de validación de datos para asegurar la integridad de las pruebas funcionales. |
| Instrumento | [Rúbrica](rubrica.md) |
| Proyecto | AnimeWorld (`main`) |
| Fecha de verificación | 22/12/2026 |

El proyecto vigente es **AnimeWorld** (Spring Boot 4 / Java 21, catálogo de 125 animes, identidad visual oscura). Las ramas históricas `semana-01` a `semana-16` conservan la evidencia original del proyecto Biblio; esta carpeta documenta la evidencia equivalente de AnimeWorld en `main`.

Verifica esquema, siembra, relaciones, restricciones, cifrado, idempotencia y borrado coherente sobre H2 en memoria con transacciones revertidas.

## Evidencias en AnimeWorld

- `BaseDatosIntegrationTest` (8): esquema y siembra (18 géneros, 125 animes, 53 estudios, 3,110 episodios, 2 usuarios, 4 reseñas, 3 favoritos, 6 entradas), BCrypt, relaciones, idempotencia, restricciones únicas y borrado coherente.
- `src/test/resources/application.properties`: H2 en memoria `animeworld-test`, `create-drop`, Jikan contra `http://localhost:9`.
- `BaseDatosIntegrationTest` usa `@Transactional` para revertir cada prueba; no toca `data/animeworld.mv.db`.
- `DataInitializer` idempotente y `docs/base-datos.md` con el modelo entidad-relación.

**Instrumento de evaluación:** [Rúbrica](rubrica.md)

## Verificación

Suite completa del 22/12/2026: `BaseDatosIntegrationTest` 8 pruebas, 0 fallos.

## Matriz de la semana

| Criterio o caso | Evidencia | Resultado |
|---|---|---|
| Esquema y siembra | `elEsquemaSeCreaYSembraElCatalogoYLaActividadDemo` | Aprobado |
| Cifrado BCrypt | `lasContrasenasSeAlmacenanCifradasConBcrypt` | Aprobado |
| Relaciones entre entidades | `lasRelacionesEntreEntidadesSeRecuperanCorrectamente` | Aprobado |
| Idempotencia | `elInicializadorEsIdempotenteYNoDuplicaDatos` | Aprobado |
| Restricciones únicas | `noSePuedenDuplicarNombresDeUsuario`, favoritos y reseñas | Aprobado |
| Borrado coherente | `eliminarUnAnimeLimpiaSuActividadRelacionada` | Aprobado |

## Autoevaluación

- [x] Evidencia identificada y verificable en el repositorio.
- [x] Resultado de ejecución registrado con fecha (22/12/2026).
- [x] Instrumento de evaluación completo.
- [x] Documentación en español.
