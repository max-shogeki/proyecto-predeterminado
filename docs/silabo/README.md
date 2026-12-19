# Sílabo 2026-II — mapa de las 16 semanas

**Unidad didáctica:** Testing y Automatización de Pruebas Funcionales  
**Módulo formativo N.º 2:** Producción de Sistemas de Información y Desarrollo de Pruebas Integrales de Software  
**Unidad de competencia:** UC3.C5. Programar scripts automatizados de pruebas de software en función de la evaluación en la calidad de software  
**Programa de estudios:** Desarrollo de Sistemas de Información — IESTP. “Manuel Núñez Butrón” – Juliaca  
**Periodo:** 2026-II (24/08/2026 – 31/12/2026) · 80 horas (5 h semanales)  
**Proyecto integrador:** aplicación **Biblio** (Spring Boot 4 / Java 21) evolucionada durante 16 ramas semanales.

## 1. Indicadores de logro

| Indicador | Descripción | Semanas |
|---|---|---|
| **C5.IL1** | Describe técnicas de desarrollo de scripts en función del proceso formal de pruebas | 1–6 |
| **C5.IL2** | Utiliza herramientas de automatización de acuerdo con el desarrollo dirigido por test | 7–13 |
| **C5.IL3** | Implementa estrategias de pruebas automatizadas en software con base en patrones de diseño | 14–17 |

## 2. División del trabajo en cuatro partes

El sílabo se desarrolla en cuatro partes de cuatro semanas cada una. Al cerrar cada parte se ejecuta la suite completa, se documenta el avance y se integra a `main`.

| Parte | Semanas | Enfoque | Evidencias principales |
|---|---|---|---|
| **1. Fundamentos y pruebas unitarias** | 1–4 | Socialización, diseño de casos, caja blanca con cobertura y pruebas unitarias con JUnit | Acta, sílabo, mapa de casos, JaCoCo y 32 pruebas unitarias |
| **2. Integración de API y automatización funcional** | 5–8 | Pruebas de integración con Postman, automatización con Newman y primer recorrido funcional con Selenium IDE y WebDriver | Colección Postman, ejecuciones Newman con CSV, suite `.side`, `DriverFactory` y cross browser |
| **3. Localizadores, interacciones y robustez** | 9–13 | Localizadores tradicionales y relativos, `Select`, interacciones del DOM, esperas y excepciones | Laboratorio web, `LocalizadoresTest`, `InteraccionesTest`, `EsperasTest`, `ExcepcionesTest` |
| **4. Patrones, TestNG, base de datos y cierre** | 14–16 (y 17–18) | Page Object Model, TestNG con `DataProvider`, H2/JDBC, informe y sustentación | `pages/`, `testng.xml`, `BaseDatosTest`, informe final y documento de entrega |

## 3. Mapa semana a semana

| Sem. | Parte | Tema del sílabo | Indicador de logro | Instrumento | Rama | Evidencia |
|---|---|---|---|---|---|---|
| 1 | 1 | Socialización del sílabo; introducción a QA, QC y Testing | Identifica los aspectos básicos de la unidad didáctica considerando los lineamientos del sílabo | Acta de socialización | `semana-01` | [Acta](../semana-01/acta-socializacion.md), [QA/QC/Testing](../semana-01/introduccion-qa-qc-testing.md), [Plan de calidad](../semana-01/plan-calidad.md) |
| 2 | 1 | Fundamentos y diseño de pruebas automatizadas; tipos de pruebas; diseño de casos; camino básico | Identifica las pruebas automatizadas a partir de requerimientos y criterios de aceptación | Lista de cotejo | `semana-02` | [Proyecto base](../semana-02/README.md), [Diseño de casos](../semana-02/fundamentos-diseno-pruebas.md), [Matriz de casos](../semana-02/matriz-casos-prueba.md) |
| 3 | 1 | Diseño de pruebas unitarias; caja blanca; cobertura de código | Aplica las pruebas de caja blanca para el diseño de pruebas unitarias | Rúbrica | `semana-03` | [Caja blanca y cobertura](../semana-03/caja-blanca-cobertura.md), [Matriz de caja blanca](../semana-03/matriz-caja-blanca.md) |
| 4 | 1 | Desarrollo de pruebas unitarias; JUnit, anotaciones y aserciones | Implementa pruebas unitarias usando el framework JUnit | Rúbrica | `semana-04` | [Guía de JUnit](../semana-04/junit-anotaciones-aserciones.md), [Matriz de pruebas unitarias](../semana-04/matriz-pruebas-unitarias.md) |
| 5 | 2 | Diseño de pruebas de integración con Postman; API y tipos de peticiones | Implementa el diseño de pruebas de integración con Postman | Rúbrica | `semana-05` | [Colección Postman ejecutable](../semana-05/README.md) |
| 6 | 2 | Automatización de pruebas de integración con Newman | Implementa pruebas de integración automatizadas utilizando Postman y Newman | Rúbrica | `semana-06` | [Newman y datos CSV](../semana-06/README.md) |
| 7 | 2 | Pruebas funcionales; automatización con Selenium IDE | Identifica la automatización de pruebas funcionales utilizando Selenium IDE | Rúbrica | `semana-07` | [Interfaz y suite `.side`](../semana-07/README.md) |
| 8 | 2 | Selenium WebDriver; configuración y cross browser | Instala Selenium WebDriver para elaborar scripts de pruebas funcionales | Lista de cotejo | `semana-08` | [DriverFactory y cross browser](../semana-08/README.md) |
| 9 | 3 | Localizadores tradicionales; selectores básicos; manejo de elementos | Identifica elementos DOM de una página e implementa iteraciones con elementos web | Rúbrica | `semana-09` | [Localizadores y elementos](../semana-09/README.md) |
| 10 | 3 | Interacción con elementos del DOM | Implementa iteraciones e interacciones con elementos web | Rúbrica | `semana-10` | [Interacciones DOM](../semana-10/README.md) |
| 11 | 3 | Localizadores relativos y selección con `Select` | Implementa estrategias avanzadas de localización de elementos HTML usando Selenium WebDriver | Rúbrica | `semana-11` | [Relativos y Select](../semana-11/README.md) |
| 12 | 3 | Esperas implícitas, explícitas y fluidas | Implementa el manejo de esperas en Selenium WebDriver para asegurar el correcto funcionamiento de los scripts | Rúbrica | `semana-12` | [Sincronización y esperas](../semana-12/README.md) |
| 13 | 3 | Manejo de excepciones en Selenium WebDriver | Implementa el manejo de excepciones en Selenium WebDriver para asegurar el correcto funcionamiento de los scripts | Rúbrica | `semana-13` | [Excepciones](../semana-13/README.md) |
| 14 | 4 | Patrones de diseño en pruebas automatizadas; Page Object Model | Aplica patrones de diseño en la automatización de pruebas funcionales | Rúbrica | `semana-14` | [Page Object Model](../semana-14/README.md) |
| 15 | 4 | Ciclo de vida de pruebas con TestNG; `DataProvider`; aislamiento | Aplica el ciclo de vida de pruebas automatizadas basado en TestNG | Rúbrica | `semana-15` | [TestNG](../semana-15/README.md) |
| 16 | 4 | Estrategias de aislamiento de datos; pruebas basadas en datos; conectividad y consultas a base de datos | Implementa estrategias de validación de datos para asegurar la integridad de las pruebas funcionales | Rúbrica | `semana-16` | [Base de datos H2/JDBC](../semana-16/README.md) |
| 17 | 4 | Proyecto final: sustentación | Sustenta la automatización de una aplicación web | Rúbrica | `main` | Informe final y guía de presentación |
| 18 | 4 | Ingreso de notas al sistema | — | Registro | — | — |

## 4. Instrumentos de evaluación

| Instrumento | Semanas | Cantidad |
|---|---|---|
| Acta de socialización | 1 | 1 |
| Lista de cotejo | 2, 8 | 2 |
| Rúbrica | 3–7, 9–17 | 13 |

Cada evidencia semanal se guarda en `docs/semana-NN/` junto con su guía, matriz y rúbrica de autoevaluación, de modo que el portafolio sea verificable de forma independiente. El cierre integrado se resume en el [informe final](../informe-final.md).

## 5. Organización de ramas

- `main` conserva siempre la última versión integrada.
- Cada semana se desarrolla en una rama `semana-NN` creada desde `main`; al terminar se integra con `git merge --ff-only` y se publica junto con `main`.
- Las ramas son acumulativas: el contenido de la semana N incluye todo lo de las semanas anteriores.
- Los commits usan el formato `semana-NN: resumen de la evidencia`.

## 6. Estrategia de calidad

El detalle de niveles de prueba, herramientas, criterios de salida y gestión de defectos está en el [Plan de calidad de la semana 1](../semana-01/plan-calidad.md). En resumen:

| Nivel | Herramienta | Evidencia |
|---|---|---|
| Unitarias | JUnit 6 + JaCoCo | `*ServiceTest`, `BiblioApplicationTests` |
| Integración API | Postman + Newman | `postman/`, `newman/` |
| Funcionales E2E | Selenium IDE y Selenium WebDriver 4 | `selenium/biblio.side`, clases `*Test` de Selenium |
| Datos | TestNG + H2/JdbcTemplate | `testng.xml`, `BaseDatosTest` |

## 7. Comandos de verificación

```bash
git branch -a                 # ramas semana-01 … semana-16
git log --oneline --graph --all
./mvnw test                   # suite completa JUnit + TestNG
npm run test:api:report       # Newman con reportes
```
