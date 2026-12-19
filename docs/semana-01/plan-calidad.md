# Plan de calidad y estrategia de pruebas — Biblio

## 1. Propósito y alcance

Este plan define cómo se asegura la calidad de **Biblio**, aplicación de biblioteca desarrollada con Spring Boot 4 / Java 21, a lo largo de las 16 semanas del curso. Aplica a:

- Código de producción (`src/main`): servicios de libros y préstamos, controladores REST, interfaz web estática y capa JDBC/H2.
- Pruebas automatizadas (`src/test`): unitarias, de integración, funcionales E2E y de base de datos.
- Artefactos de evidencia (`docs/`, `postman/`, `selenium/`, `newman/`).

## 2. Enfoque de calidad

| Concepto | Definición | Aplicación en el proyecto |
|---|---|---|
| **QA (Aseguramiento de la calidad)** | Proceso orientado a **prevenir** defectos: planificación, estándares, revisión y mejora continua | Plan de calidad, diseño previo de casos, ramas y revisiones, documentación por semana |
| **QC (Control de la calidad)** | Actividades orientadas a **detectar** defectos en el producto: ejecución de pruebas y verificación | Suite JUnit, JaCoCo, Newman, Selenium, TestNG y pruebas SQL |
| **Testing** | Proceso de ejecutar el software para comparar lo obtenido con lo esperado | Cada caso tiene entrada, resultado esperado y aserción verificable |

Principio rector: **calidad desde el diseño**. Primero se identifican requisitos y criterios de aceptación (semana 2) y después se escriben las pruebas; una prueba sin criterio de aceptación no es evidencia válida.

## 3. Niveles de prueba y pirámide

```text
                 ┌──────────────────────────────┐
                 │  E2E funcional (Selenium)    │  semana 7–15 · interfaz web
               ┌─┴──────────────────────────────┴─┐
               │  Integración API (Postman/Newman) │  semana 5–6 · HTTP
             ┌─┴──────────────────────────────────┴─┐
             │  Integración de datos (H2/JDBC)       │  semana 16 · SQL
           ┌─┴──────────────────────────────────────┴─┐
           │  Unitarias (JUnit + JaCoCo)               │  semana 3–4 · servicios
           └──────────────────────────────────────────┘
```

| Nivel | Objetivo | Herramienta | Semana en que se incorpora | Evidencia |
|---|---|---|---|---|
| Unitarias | Reglas de negocio de servicios y repositorios en memoria | JUnit 6 + JaCoCo 0.8.16 | 3–4 | `PrestamoServiceTest`, `LibroServiceTest`, `BiblioApplicationTests` |
| Carga de contexto | Arranque correcto de Spring Boot | `@SpringBootTest` | 4 | `BiblioApplicationTests` |
| Integración API | Contrato HTTP, códigos de estado y cuerpo JSON | Postman + Newman | 5–6 | `postman/Biblio-TAPF.postman_collection.json`, reportes en `newman/` |
| Funcional E2E | Flujos de usuario en navegador real | Selenium IDE y Selenium WebDriver 4 | 7–15 | `selenium/biblio.side`, `LocalizadoresTest`, `InteraccionesTest`, `EsperasTest`, `ExcepcionesTest`, `PageObjectModelTest` |
| Base de datos | Esquema, consultas, integridad y transacciones | H2 + `JdbcTemplate` | 16 | `BaseDatosTest` |

## 4. Herramientas y versiones

| Herramienta | Uso | Versión / configuración |
|---|---|---|
| Spring Boot | Aplicación base y soporte de pruebas | 4.0.8, Java 21 |
| JUnit | Pruebas unitarias, integración y puente TestNG | Jupiter 6.0.3 (gestionada por Boot) |
| JaCoCo | Cobertura de líneas y ramas | 0.8.16 (`prepare-agent` + `report`) |
| Postman | Diseño y ejecución manual de la colección | Colección versionada en `postman/` |
| Newman | Ejecución automatizada en consola y reportes | `newman`, datos en CSV |
| Selenium IDE | Grabación del recorrido funcional | Suite `.side` |
| Selenium WebDriver | Automatización programada y cross browser | 4.37.0, Chrome/Edge en modo headless |
| TestNG | Ciclo de vida, grupos, `DataProvider` | 7.10.2 + `testng.xml` |
| H2 + JDBC | Pruebas de base de datos en memoria | H2 embebido y `JdbcTemplate` |

## 5. Organización en cuatro partes

| Parte | Semanas | Objetivo de calidad | Criterio de salida |
|---|---|---|---|
| 1 | 1–4 | Fundamentos, diseño de casos y pruebas unitarias | Suite unitaria en verde y cobertura medida con JaCoCo |
| 2 | 5–8 | Integración de API y automatización funcional inicial | Newman sin fallos y suite Selenium IDE/WebDriver básica |
| 3 | 9–13 | Interacciones, localizadores avanzados, esperas y excepciones | Suite funcional estable sin pausas fijas |
| 4 | 14–16 | POM, TestNG, base de datos y cierre | Suite completa en verde, informe y sustentación |

Cada parte se cierra con ejecución completa, revisión de la documentación y publicación de las ramas.

## 6. Gestión de ramas y evidencia

- `main` es la línea integrada; cada semana se trabaja en `semana-NN` creada desde `main`.
- Integración con `git merge --ff-only` para mantener un historial lineal y auditable.
- Cada semana deja: código o pruebas, documentación en `docs/semana-NN/` y actualización del índice en `README.md`.
- Los mensajes de commit siguen el formato `semana-NN: resumen`.
- Una semana no se considera terminada si la suite de pruebas existente no pasa.

## 7. Datos de prueba y aislamiento

| Contexto | Estrategia |
|---|---|
| Servicios unitarios | Repositorios en memoria con datos semilla fijos (3 libros, 3 estudiantes) |
| API / Newman | Datos definidos en la colección y en `postman/datos-prestamos.csv` |
| Selenium | Página `laboratorio.html` con datos y duraciones deterministas |
| Base de datos | Base H2 dedicada `jdbc:h2:mem:biblio-test`, scripts `@Sql` de limpieza y semilla por método |
| Transacciones | Rollback verificado con `TransactionTemplate` |

Regla: las pruebas no dependen del orden de ejecución ni comparten estado mutable.

## 8. Criterios de aceptación (Definition of Done)

1. El caso diseñado tiene entrada, resultado esperado y aserción explícita.
2. La prueba pasa en local y puede repetirse sin cambios manuales.
3. Los localizadores usan `id`, `name`, CSS o XPath estables; no posiciones frágiles.
4. No se usan pausas fijas (`Thread.sleep`) cuando existe una condición esperable.
5. Los datos de prueba se restauran antes de cada prueba.
6. La documentación de la semana enlaza la evidencia y registra los resultados reales.
7. La suite acumulada termina en verde antes de integrar a `main`.

## 9. Gestión de defectos y hallazgos

Los defectos y comportamientos observados se registran en la documentación de la semana con evidencia reproducible. Ejemplos ya documentados:

| Hallazgo | Semana | Tratamiento |
|---|---|---|
| `GET /libros/99` devuelve `200 OK` con cuerpo vacío en lugar de `404` | 2 | Se documenta como oportunidad de mejora; la prueba verifica el comportamiento actual para no romper la línea base |
| `click()` sobre `<button disabled>` no lanza `ElementNotInteractableException` en Chrome 159 | 13 | Se documenta y se verifica `isEnabled()` antes de interactuar |
| `getText()` devuelve el texto transformado por CSS en encabezados | 9 | Se usa `getDomProperty("textContent")` cuando se requiere el texto original |

Cada hallazgo incluye: síntoma, pasos de reproducción, resultado esperado, resultado obtenido y decisión tomada.

## 10. Riesgos y mitigación

| Riesgo | Probabilidad | Impacto | Mitigación |
|---|---|---|---|
| Pruebas frágiles por localizadores acoplados | Media | Alto | Localizadores por `id`/`name` estable, Page Objects y esperas explícitas |
| Navegador ausente en la máquina de ejecución | Baja | Medio | `DriverFactory.estaDisponible` y `Assumptions` para omitir en lugar de fallar |
| Datos compartidos entre pruebas | Media | Alto | Semilla por método, base de datos dedicada y limpieza con `@Sql` |
| Cobertura alta con aserciones débiles | Media | Medio | Revisión de aserciones y valores límite; cobertura como métrica de apoyo, no como fin |
| Dependencia de versiones inconsistentes | Baja | Alto | Versiones gestionadas por Spring Boot; alineación explícita cuando se agrega una herramienta |

## 11. Revisión del plan

El plan se revisa al cierre de cada parte (semanas 4, 8, 13 y 16) para incorporar hallazgos, ajustar herramientas y actualizar el estado de la suite. Los cambios se registran en la documentación de la semana correspondiente.
