# Semana 01 — Socialización del sílabo, QA, QC y Testing

| Elemento | Detalle |
|---|---|
| Tema | Socialización del sílabo, levantamiento del acta de socialización e introducción a QA, QC y Testing. |
| Indicador de logro | Identifica los aspectos básicos de la unidad didáctica considerando los lineamientos descritos en la socialización del sílabo. |
| Instrumento | [Acta de socialización](acta-socializacion.md) |
| Proyecto | AnimeWorld (`main`) |
| Fecha de verificación | 22/12/2026 |

El proyecto vigente es **AnimeWorld** (Spring Boot 4 / Java 21, catálogo de 125 animes, identidad visual oscura). Las ramas históricas `semana-01` a `semana-16` conservan la evidencia original del proyecto Biblio; esta carpeta documenta la evidencia equivalente de AnimeWorld en `main`.

Presenta el curso, las normas de evaluación, los indicadores C5.IL1–C5.IL3, los instrumentos y las diferencias entre QA, QC y testing aplicadas a AnimeWorld.

## Evidencias en AnimeWorld

- `docs/semana-01/acta-socializacion.md`: acta con datos del sílabo, acuerdos, indicadores e instrumentos.
- `docs/cumplimiento-silabo.md`: matriz de las 18 sesiones, indicadores de logro y evidencias verificadas.
- `docs/pruebas.md` y `docs/guia-ejecucion.md`: estrategia de calidad, entornos, comandos y criterios de salida.
- `docs/arquitectura.md` y `README.md`: alcance funcional y tecnológico de la aplicación.

**Instrumento de evaluación:** [Acta de socialización](acta-socializacion.md)

## Verificación

Revisión documental del sílabo frente a las ramas `semana-01`…`semana-16` y `main`. Esta sesión no tiene prueba automatizada; su evidencia es el acta y la socialización.

## Matriz de la semana

| Criterio o caso | Evidencia | Resultado |
|---|---|---|
| Datos generales del sílabo (80 h, 24/08/2026–31/12/2026, 18 sesiones) | `docs/cumplimiento-silabo.md` | Verificado |
| Indicadores C5.IL1–C5.IL3 e instrumentos de evaluación | `docs/cumplimiento-silabo.md`, secciones 2–4 | Verificado |
| Diferencia entre QA, QC y testing | Sección «Conceptos clave» de la guía semanal | Documentado |
| Normas de evaluación y portafolio | `docs/semana-01/acta-socializacion.md` | Registrado |

## Conceptos clave: QA, QC y Testing

| Concepto | Definición | Ejemplo en AnimeWorld |
|---|---|---|
| **QA (Aseguramiento de la calidad)** | Conjunto de procesos y actividades preventivas para que el producto cumpla los requisitos a lo largo del ciclo de vida. | Plan de pruebas en `docs/pruebas.md`, definición de niveles, revisión del sílabo, criterios de salida y CI en `.github/workflows/syllabus-tests.yml`. |
| **QC (Control de la calidad)** | Actividades de verificación sobre el producto construido para detectar defectos. | Ejecución de la suite JUnit (56 pruebas), Newman (6 solicitudes), TestNG (7 pruebas) y Selenium IDE (1 escenario) con resultados verificados. |
| **Testing (Pruebas)** | Proceso operativo de ejecutar casos y comparar resultados esperados y obtenidos. | `AnimeWorldUiSeleniumTest`, `AnimeWorldApiIntegrationTest`, `BaseDatosIntegrationTest`, `SeleniumTecnicasAvanzadasTest` y las suites externas. |

También se distinguen los tipos de prueba presentes en el proyecto: unitarias (`JikanServiceTest`, `ListaServiceTest`), integración de API (`AnimeWorldApiIntegrationTest`), seguridad (`SeguridadIntegrationTest`), base de datos (`BaseDatosIntegrationTest`), interfaz/E2E con Selenium y aceptación manual documentada en el humo del JAR.

## Autoevaluación

- [x] Evidencia identificada y verificable en el repositorio.
- [x] Resultado de ejecución registrado con fecha (22/12/2026).
- [x] Instrumento de evaluación completo.
- [x] Documentación en español.
