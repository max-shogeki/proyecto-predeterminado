# Biblio TAPF — Testing y Automatización de Pruebas Funcionales

Proyecto académico de la unidad didáctica **Testing y Automatización de Pruebas Funcionales** del programa de estudios **Desarrollo de Sistemas de Información** del **IESTP. “Manuel Núñez Butrón” – Juliaca** (periodo lectivo 2026-II).

La aplicación base es **Biblio**, un sistema de biblioteca desarrollado con **Spring Boot 4 / Java 21** que expone una API REST para consultar libros y evaluar préstamos. Sobre esta aplicación se aplican, semana a semana, las técnicas, herramientas y patrones de prueba indicados en el sílabo: JUnit 5, Postman, Newman, Selenium IDE, Selenium WebDriver, Page Object Model, TestNG y pruebas con base de datos.

## Datos del curso

| Campo | Detalle |
|---|---|
| Institución | IESTP. “Manuel Núñez Butrón” – Juliaca |
| Programa de estudios | Desarrollo de Sistemas de Información |
| Unidad didáctica | Testing y Automatización de Pruebas Funcionales |
| Módulo formativo | N° 2 – Producción de Sistemas de Información y Desarrollo de Pruebas Integrales de Software |
| Unidad de competencia | UC3.C5. Programar scripts automatizados de pruebas de software en función de la evaluación en la calidad de software |
| Créditos / horas | 3 créditos (2TP – 1P) / 80 horas |
| Periodo lectivo | 2026-II (24/08/2026 – 31/12/2026) |
| Docente | M.C. Ing. Dayvis Víctor Farfán Gavancho |

## Organización por semanas (16 ramas)

El avance es **secuencial y acumulativo**: cada rama `semana-NN` parte de la rama anterior e incorpora las evidencias de la semana correspondiente. `main` contiene siempre la versión más reciente.

| Semana | Rama | Tema del sílabo | Evidencia principal | Estado |
|---|---|---|---|---|
| 1 | `semana-01` | Socialización del sílabo e introducción a QA, QC y Testing | [Acta de socialización](docs/semana-01/acta-socializacion.md) e [introducción a QA/QC/Testing](docs/semana-01/introduccion-qa-qc-testing.md) | Completada |
| 2 | `semana-02` | Fundamentos y diseño de pruebas automatizadas | [Proyecto base Spring Boot y diseño de casos de prueba](docs/semana-02/README.md) | Completada |
| 3 | `semana-03` | Diseño de pruebas unitarias (caja blanca y cobertura) | [Pruebas de camino básico y reporte de cobertura](docs/semana-03/README.md) | Completada |
| 4 | `semana-04` | Desarrollo de pruebas unitarias con JUnit | [Pruebas unitarias con anotaciones y aserciones JUnit](docs/semana-04/README.md) | Completada |
| 5 | `semana-05` | Diseño de pruebas de integración con Postman | [Colección Postman de la API](docs/semana-05/README.md) | Completada |
| 6 | `semana-06` | Automatización de pruebas de integración con Newman | [Ejecución automatizada con Newman y datos CSV](docs/semana-06/README.md) | Completada |
| 7 | `semana-07` | Automatización de pruebas funcionales con Selenium IDE | [Interfaz web y suite `.side`](docs/semana-07/README.md) | Completada |
| 8 | `semana-08` | Pruebas funcionales con Selenium WebDriver | [DriverFactory y pruebas cross-browser](docs/semana-08/README.md) | Completada |
| 9 | `semana-09` | Manejo de elementos y localizadores tradicionales | [Pruebas con localizadores básicos](docs/semana-09/README.md) | Completada |
| 10 | `semana-10` | Interacciones con elementos web | [Laboratorio y pruebas de interacciones](docs/semana-10/README.md) | Completada |
| 11 | `semana-11` | Localizadores avanzados en Selenium WebDriver | [Localizadores relativos y clase Select](docs/semana-11/README.md) | Completada |
| 12 | `semana-12` | Sincronización y esperas en Selenium WebDriver | [Esperas implícitas, explícitas y fluidas](docs/semana-12/README.md) | Completada |
| 13 | `semana-13` | Manejo de excepciones en Selenium WebDriver | [Pruebas de excepciones y su tratamiento](docs/semana-13/README.md) | Completada |
| 14 | `semana-14` | Patrones de diseño en pruebas automatizadas (POM) | [Page Object Model implementado](docs/semana-14/README.md) | Completada |
| 15 | `semana-15` | Ciclo de vida de pruebas automatizadas con TestNG | [Suite TestNG con DataProvider y aislamiento](docs/semana-15/README.md) | Completada |
| 16 | `semana-16` | Pruebas automatizadas con base de datos | [Repositorio JDBC/H2 y pruebas de integridad](docs/semana-16/README.md) | Completada |

## Cómo navegar el repositorio

```bash
git branch -a                 # ver las 16 ramas semanales
git switch semana-04          # ver el estado del proyecto al terminar la semana 4
git switch main               # ver la versión final (semana 16)
```

Cada semana tiene su bitácora en `docs/semana-NN/README.md` con el tema del sílabo, la evidencia desarrollada y los comandos para verificarla. El detalle integrado está en el [informe final](docs/informe-final.md), el [mapa del sílabo](docs/silabo/README.md) y la [evolución de capas de interfaz](docs/interfaz/capas.md).

## Elevación documental y de calidad

Cada rama semanal conserva su commit original y suma un commit de elevación con matriz de trazabilidad, guía y rúbrica o lista de cotejo, además de la capa visual acumulativa desde la semana 7. La rama `respaldo/pre-elevacion` y las etiquetas `old/w01`…`old/w16` preservan el historial anterior.

| Evidencia transversal | Ubicación |
|---|---|
| Sílabo, indicadores, partes e instrumentos | [`docs/silabo/README.md`](docs/silabo/README.md) |
| Informe final de entrega | [`docs/informe-final.md`](docs/informe-final.md) |
| Capas HTML, accesibilidad, SEO y estilos | [`docs/interfaz/capas.md`](docs/interfaz/capas.md), [`docs/interfaz/capa-17.md`](docs/interfaz/capa-17.md), [`docs/semana-07/accesibilidad-seo.md`](docs/semana-07/accesibilidad-seo.md) |
| Matrices semanales | `docs/semana-NN/matriz-*.md` |
| Rúbricas y listas de cotejo | `docs/semana-NN/rubrica.md`, `docs/semana-NN/lista-cotejo.md` |

## Resumen de la suite

| Herramienta | Evidencia | Resultado |
|---|---|---|
| JUnit 5 + JaCoCo | Pruebas unitarias y de integración | 153 pruebas, 0 fallos |
| Postman / Newman | Colección de API + datos CSV | 17 solicitudes, 198 aserciones por ejecución completa |
| Selenium IDE | `selenium/biblio.side` | 6 pruebas, 1 suite |
| Selenium WebDriver | Localizadores, interacciones, esperas, excepciones, POM y capa 17 | Incluidas en las 153 pruebas JUnit |
| TestNG | `src/test/resources/testng.xml` | 11 invocaciones, 0 fallos |
| JDBC + H2 | Esquema, integridad y transacciones | 19 pruebas en `BaseDatosTest` |

## Estructura del proyecto

```text
biblio/
├── docs/semana-01 … semana-16/       # bitácoras, guías, matrices y rúbricas
├── postman/                          # colección Postman y datos CSV
├── newman/                           # scripts de ejecución automatizada
├── selenium/                         # suite de Selenium IDE (.side)
├── src/main/java/…/biblio/           # aplicación Spring Boot
│   ├── controller/  model/  repository/  service/
│   └── repository/LibroJdbcRepository.java, PrestamoJdbcRepository.java
├── src/main/resources/
│   ├── static/                       # interfaz web y laboratorio de pruebas
│   └── schema.sql, data.sql          # esquema y datos semilla H2
└── src/test/
    ├── java/…/biblio/                # JUnit, Selenium, TestNG y base de datos
    └── resources/                    # testng.xml y scripts SQL de aislamiento
```

## Comandos principales

```bash
./mvnw test                                  # suite completa (JUnit + TestNG)
./mvnw test -Dtest=BaseDatosTest             # pruebas de base de datos
./mvnw test -Dtest=PageObjectModelTest       # pruebas con Page Object Model
java -jar target/biblio-0.0.1-SNAPSHOT.jar   # aplicación en http://localhost:8080
npm run test:api:report                      # Newman con reportes
```
