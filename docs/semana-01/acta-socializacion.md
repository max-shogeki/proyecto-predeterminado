# Acta de socialización del sílabo

**Unidad didáctica:** Testing y Automatización de Pruebas Funcionales  
**Programa de estudios:** Desarrollo de Sistemas de Información  
**Institución:** IESTP. “Manuel Núñez Butrón” — Juliaca  
**Periodo lectivo:** 2026-II (24/08/2026 – 31/12/2026)  
**Horas:** 80 (5 horas semanales)  
**Proyecto vigente:** AnimeWorld — Spring Boot 4 / Java 21

## 1. Datos del sílabo socializado

| Elemento | Acuerdo |
|---|---|
| Capacidad | Programa scripts automatizados de pruebas de software en función de la evaluación en la calidad del software. |
| Indicadores de logro | **C5.IL1** (semanas 1–6): describe técnicas de desarrollo de scripts según el proceso formal de pruebas. **C5.IL2** (semanas 7–13): utiliza herramientas de automatización según el desarrollo dirigido por test. **C5.IL3** (semanas 14–17): implementa estrategias de pruebas automatizadas con base en patrones de diseño. |
| Organización | 18 sesiones: 16 semanas de contenidos y práctica, sesión 17 de sustentación del proyecto final y sesión 18 de ingreso de notas. |
| Evaluación | Sistema vigesimal. Instrumentos: acta de socialización (semana 1), listas de cotejo (semanas 2 y 8) y rúbricas (semanas 3–7 y 9–17). |
| Metodología | Aprendizaje basado en proyectos y desarrollo dirigido por pruebas, con evidencia semanal en el repositorio. |
| Herramientas | JUnit 5, JaCoCo, Postman/Newman, Selenium IDE, Selenium WebDriver, TestNG, H2/JPA, Git y GitHub Actions. |

## 2. Acuerdos y evidencias

- Cada semana se documenta en `docs/semana-NN/` con su guía, matriz e instrumento de evaluación.
- Las ramas históricas `semana-01` a `semana-16` conservan la evidencia del proyecto Biblio; la versión vigente de AnimeWorld se documenta en `main`.
- La matriz de cumplimiento del sílabo se mantiene en `docs/cumplimiento-silabo.md`.
- Las pruebas se ejecutan con `./mvnw.cmd clean test`; las suites externas se documentan en `docs/pruebas.md`.
- La integración continua está definida en `.github/workflows/syllabus-tests.yml`.

## 3. Constancia

Se deja constancia de la socialización del sílabo y de los criterios de evaluación descritos. Completar con los datos del estudiante y la firma del docente en la entrega impresa o digital.

| Rol | Nombre | Firma |
|---|---|---|
| Estudiante |  |  |
| Docente |  |  |

**Fecha de socialización:** 22/12/2026 (registro documental en el repositorio).
