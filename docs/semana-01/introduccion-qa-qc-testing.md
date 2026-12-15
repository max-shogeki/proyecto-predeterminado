# Semana 1 — Introducción a QA, QC y Testing

## 1. Aseguramiento de la calidad (QA)

El **QA (Quality Assurance)** es el conjunto de procesos, normas y actividades **preventivas** orientadas a garantizar que el producto de software cumpla con los requisitos y estándares de calidad. Se centra en el **proceso** de desarrollo: planificación, revisión de requisitos, definición de estándares, auditorías y mejora continua.

## 2. Control de la calidad (QC)

El **QC (Quality Control)** es el conjunto de actividades **detectivas** orientadas a verificar que el producto cumple con los requisitos. Se centra en el **producto**: revisiones, inspecciones y, principalmente, la **ejecución de pruebas**. El testing forma parte del QC.

## 3. Testing de software

El **testing** es el proceso de planificar, diseñar, ejecutar y evaluar pruebas para proporcionar información sobre la calidad del software: si cumple los requisitos, si funciona como se espera y si está libre de defectos relevantes.

### 3.1 Relación entre QA, QC y Testing

| Aspecto | QA | QC | Testing |
|---|---|---|---|
| Enfoque | Proceso | Producto | Producto |
| Carácter | Preventivo | Detectivo | Detectivo |
| Pregunta guía | ¿Estamos trabajando bien? | ¿El producto cumple los requisitos? | ¿El software funciona correctamente? |
| Actividades típicas | Planes, estándares, revisiones, auditorías | Inspecciones, pruebas, listas de verificación | Diseño y ejecución de casos de prueba |
| Responsable | Todo el equipo | Equipo de calidad / desarrollo | Desarrolladores y testers |

## 4. Tipos de pruebas

| Criterio | Tipo | Descripción | Semana del curso |
|---|---|---|---|
| Nivel | Unitarias | Verifican una unidad de código (método/clase) de forma aislada | 3 – 4 |
| Nivel | Integración | Verifican la comunicación entre componentes o servicios (API) | 5 – 6 |
| Nivel | Funcionales | Verifican que la interfaz y los flujos satisfacen los requisitos | 7 – 15 |
| Nivel | Sistema / aceptación | Validan el sistema completo con el usuario | Proyecto final |
| Técnica | Caja blanca | Se diseña a partir de la estructura interna del código | 3 |
| Técnica | Caja negra | Se diseña a partir de entradas y salidas sin ver el código | 2 – 3 |
| Objetivo | Regresión | Comprueban que un cambio no rompió funcionalidades existentes | 4 – 16 |
| Objetivo | Humo | Verifican rápidamente que lo esencial funciona | 8, 15 |
| No funcional | Rendimiento, seguridad, usabilidad, compatibilidad | Evalúan atributos de calidad | Transversal (cross browser) |

## 5. Automatización de pruebas

La automatización consiste en usar herramientas para ejecutar pruebas, comparar resultados esperados con obtenidos e informar del resultado **sin intervención manual repetitiva**. Aporta velocidad, repetibilidad, cobertura y detección temprana de regresiones.

### 5.1 Pirámide de automatización

- **Base (muchas):** pruebas unitarias rápidas y aisladas → JUnit 5.
- **Centro (algunas):** pruebas de integración de API → Postman + Newman.
- **Cima (pocas):** pruebas funcionales de interfaz → Selenium IDE / WebDriver / TestNG.

### 5.2 Herramientas que se usarán

| Herramienta | Uso | Semana |
|---|---|---|
| JUnit 5 | Pruebas unitarias, anotaciones, aserciones, parametrización | 3 – 4 |
| JaCoCo | Medición de cobertura de código | 3 – 4 |
| Postman | Diseño y ejecución manual de pruebas de API | 5 |
| Newman | Ejecución automatizada de colecciones Postman en línea de comandos | 6 |
| Selenium IDE | Grabación y edición de scripts funcionales | 7 |
| Selenium WebDriver | Automatización programada de navegadores | 8 – 14 |
| TestNG | Ciclo de vida, DataProvider, suites y agrupación de pruebas | 15 |
| H2 + JDBC | Pruebas basadas en datos y verificación de integridad en base de datos | 16 |

## 6. Proyecto del curso: Biblio

**Biblio** es una aplicación REST desarrollada con Spring Boot que permite:

- Listar libros: `GET /libros`.
- Consultar un libro por ID: `GET /libros/{id}`.
- Evaluar si un préstamo se autoriza: `GET /api/prestamos/evaluar?idEstudiante={id}&stock={n}&prestamosActivos={n}`.

Reglas de negocio de un préstamo: debe existir stock, el estudiante debe existir y estar activo, y no puede tener 3 o más préstamos activos.

Sobre esta aplicación se construirá, semana a semana, una estrategia completa de pruebas automatizadas.

## 7. Conclusiones de la semana

- QA, QC y testing son conceptos complementarios: QA previene, QC detecta y el testing es una de las actividades centrales del QC.
- La automatización no reemplaza el diseño de las pruebas: primero se diseñan los casos y luego se implementan con la herramienta adecuada.
- El proyecto **Biblio** permite aplicar pruebas unitarias, de integración, funcionales y de base de datos de forma progresiva.
