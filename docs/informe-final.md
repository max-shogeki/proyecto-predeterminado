# Informe final — Biblio TAPF

**Proyecto:** Testing y Automatización de Pruebas Funcionales  
**Aplicación:** Biblio — sistema de biblioteca con API REST (Spring Boot 4.0.8 / Java 21)  
**Programa:** Desarrollo de Sistemas de Información — IESTP. “Manuel Núñez Butrón”, Juliaca  
**Periodo:** 2026-II  
**Entrega final:** rama `main` (= `semana-16`)

## 1. Resumen del proyecto

Biblio parte de una aplicación base de biblioteca y se amplía durante 16 semanas con capas acumulativas de aseguramiento de calidad: diseño de casos, pruebas unitarias con cobertura, integración de API, automatización con Newman, pruebas funcionales con Selenium IDE y WebDriver, patrones de diseño, TestNG y verificación con base de datos. Cada semana conserva su evidencia en `docs/semana-NN/` y su rama publicada.

La entrega se organizó en **cuatro partes de cuatro semanas**:

| Parte | Semanas | Enfoque | Cierre verificado |
|---|---|---|---|
| 1 | 1–4 | Fundamentos, diseño de casos, caja blanca y JUnit | 32 pruebas unitarias |
| 2 | 5–8 | Postman, Newman, Selenium IDE y WebDriver | 16 y 17 solicitudes de API; 6 pruebas IDE; 5 WebDriver |
| 3 | 9–13 | Localizadores, interacciones, esperas y excepciones | 60 pruebas Selenium WebDriver |
| 4 | 14–16 | Page Object Model, TestNG y base de datos H2/JDBC | 15 POM + 1 puente + 19 BD; 11 invocaciones TestNG |

## 2. Mapa de ramas semanales

| Semana | Rama | Tema | Evidencia documental principal | Instrumento |
|---|---|---|---|---|
| 1 | `semana-01` | Socialización e introducción a QA, QC y Testing | `docs/semana-01/` (acta, plan de calidad, rúbrica) | Acta + rúbrica |
| 2 | `semana-02` | Fundamentos, diseño de casos y camino básico | `docs/semana-02/` (matriz de casos, camino básico, diseño) | Lista de cotejo |
| 3 | `semana-03` | Caja blanca y cobertura | `docs/semana-03/` (caja blanca, matriz, rúbrica) | Rúbrica |
| 4 | `semana-04` | JUnit: anotaciones y aserciones | `docs/semana-04/` (guía, matriz de 32 pruebas, rúbrica) | Rúbrica |
| 5 | `semana-05` | Integración de API con Postman | `docs/semana-05/` (guía, matriz de 16 solicitudes, rúbrica) | Rúbrica |
| 6 | `semana-06` | Automatización con Newman y CSV | `docs/semana-06/` (guía, matriz de 17 solicitudes, rúbrica) | Rúbrica |
| 7 | `semana-07` | Selenium IDE y capa HTML/SEO | `docs/semana-07/` (guía, matriz funcional, accesibilidad, rúbrica) | Rúbrica |
| 8 | `semana-08` | Selenium WebDriver y cross browser | `docs/semana-08/` (guía, matriz WebDriver, lista de cotejo) | Lista de cotejo |
| 9 | `semana-09` | Localizadores tradicionales y DOM | `docs/semana-09/` (guía, matriz, rúbrica) | Rúbrica |
| 10 | `semana-10` | Interacciones con elementos web | `docs/semana-10/` (guía, matriz, rúbrica) | Rúbrica |
| 11 | `semana-11` | Localizadores relativos y `Select` | `docs/semana-11/` (guía, matriz, rúbrica) | Rúbrica |
| 12 | `semana-12` | Sincronización y esperas | `docs/semana-12/` (guía, matriz, rúbrica) | Rúbrica |
| 13 | `semana-13` | Manejo de excepciones | `docs/semana-13/` (guía, matriz, rúbrica) | Rúbrica |
| 14 | `semana-14` | Page Object Model | `docs/semana-14/` (guía, matriz, rúbrica) | Rúbrica |
| 15 | `semana-15` | Ciclo de vida con TestNG y `DataProvider` | `docs/semana-15/` (guía, matriz, rúbrica) | Rúbrica |
| 16 | `semana-16` | Base de datos H2/JDBC e integridad | `docs/semana-16/` (guía, matriz, rúbrica) | Rúbrica |

El detalle del sílabo y los indicadores está en [el mapa del sílabo](silabo/README.md). La capa visual y de accesibilidad se documenta en [evolución de capas](interfaz/capas.md) y en [accesibilidad y SEO de la semana 7](semana-07/accesibilidad-seo.md).

## 3. Capas de interfaz y accesibilidad

La interfaz web se incorpora en la semana 7 y evoluciona con una capa visible por semana sin renombrar `id`, clases ni textos usados por Selenium. La capa 17 amplía la portada con indicadores reales, filtros avanzados, favoritos, tema claro/oscuro, ficha enriquecida, desglose de reglas de préstamo y atajos de teclado; su detalle está en [`docs/interfaz/capa-17.md`](docs/interfaz/capa-17.md).

| Capa | Semana | Aporte |
|---|---|---|
| 07 | 7 | HTML semántico, metadatos, Open Graph, JSON-LD `WebSite`, enlace de salto, foco visible, movimiento reducido e impresión |
| 08 | 8 | Tarjetas con acento dorado, elevación y jerarquía de cifras |
| 09 | 9 | Encabezado de tabla, resaltado de filas y barra lateral en estados |
| 10 | 10 | Controles y formularios con radios y bordes consistentes |
| 11 | 11 | Transiciones suaves y acento en la navegación activa |
| 12 | 12 | Alertas semánticas de éxito/error, estado vacío y tarjetas de espera |
| 13 | 13 | Sistema de radios (`--radio-sm/md/lg`) y bloque de excepciones |
| 14 | 14 | Insignias tipo chip y espaciado tipográfico |
| 15 | 15 | Fondo con degradado, profundidad de cabecera y contraste de etiquetas |
| 16 | 16 | Pie diferenciado, versión destacada y ajuste responsive |
| 17 | 17 | Experiencia ampliada: indicadores reales, filtros avanzados, favoritos, tema, ficha enriquecida, desglose de préstamo y atajos |

El pie muestra la capa vigente en `#version-interfaz` (`Capa de interfaz 17 · Semana 17 · Experiencia ampliada`). El detalle de la capa 17 está en [`docs/interfaz/capa-17.md`](interfaz/capa-17.md).

## 4. Verificación final

Comando ejecutado en `semana-16` / `main`:

```bash
./mvnw clean test
```

Resultado registrado:

```text
BaseDatosTest : Tests run: 19, Failures: 0, Errors: 0, Skipped: 0
Suite JUnit   : Tests run: 153, Failures: 0, Errors: 0, Skipped: 0
Suite TestNG  : Total tests run: 11, Passes: 11, Failures: 0, Skips: 0
BUILD SUCCESS
```

| Grupo | Pruebas | Resultado |
|---|---|---|
| Semanas 3–4: unitarias | 32 | Correctas |
| Semana 8: WebDriver (humo y cross browser) | 5 | Correctas |
| Semana 9: localizadores y elementos | 19 | Correctas |
| Semana 10: interacciones DOM | 10 | Correctas |
| Semana 11: relativos y `Select` | 12 | Correctas |
| Semana 12: esperas | 9 | Correctas |
| Semana 13: excepciones | 10 | Correctas |
| Semana 14: Page Object Model | 15 | Correctas |
| Semana 15: puente TestNG | 1 | Correcta |
| Semana 16: base de datos | 19 | Correctas |
| Capa 17: catálogo, préstamo detallado y Selenium de la experiencia ampliada | 21 | Correctas |
| **Total JUnit** | **153** | **0 fallos** |
| **Suite TestNG (invocaciones)** | **11** | **0 fallos** |

Evidencia de API y Selenium IDE:

| Herramienta | Evidencia | Resultado |
|---|---|---|
| Postman / Newman | `postman/`, `newman/` | 16 solicitudes (semana 5) y 17 solicitudes con 33 `pm.test` y CSV (semana 6); 198 aserciones en la ejecución completa |
| Selenium IDE | `selenium/biblio.side` | 6 pruebas, 48 comandos, 1 suite |
| Selenium WebDriver | Clases `*Test` en `selenium/` y `selenium/pages/` | Incluidas en las 153 pruebas JUnit |
| JDBC/H2 | `BaseDatosTest`, `schema.sql`, scripts `@Sql` | 19 ejecuciones |
| Capa 17 | `MejoraInterfazTest`, `CatalogoServiceTest`, `PrestamoDetalleTest` | 21 ejecuciones nuevas (6 Selenium, 15 unitarias) |

## 5. Estructura de la entrega

```text
docs/
├── silabo/README.md          # mapa del sílabo y las 4 partes
├── interfaz/capas.md         # evolución de capas 07–16
├── semana-01 … semana-16/    # guía, matriz y rúbrica/lista de cotejo por semana
└── informe-final.md          # este informe
postman/                      # colección y datos CSV
newman/                       # ejecución automatizada
selenium/                     # suite .side
src/main/java/…/biblio/       # aplicación Spring Boot y repositorios JDBC
src/main/resources/static/    # interfaz web y laboratorio de interacciones
src/test/…/                   # JUnit, Selenium, TestNG, POM, base de datos y recursos SQL
```

## 6. Ramas auxiliares de trabajo

Se mantienen dos ramas de apoyo creadas desde `main` para la sustentación, cada una con su guía en `docs/ramas/`:

- `desarrollo`: guía de integración y flujo de trabajo semanal.
- `entrega`: guía de presentación y sustentación del proyecto.

Las 16 ramas `semana-NN` permanecen publicadas y alineadas con el historial elevado; `main` integra la entrega final. El respaldo del historial previo a la elevación se conserva en la rama `respaldo/pre-elevacion` y en las etiquetas `old/w01`…`old/w16`.

## 7. Conclusión

La aplicación Biblio cuenta con evidencia trazable para las 16 semanas del sílabo: casos, matrices, guías y rúbricas por semana, una suite automatizada de 153 pruebas JUnit más 11 invocaciones TestNG, 11 capas visuales acumulativas (07–17) sin ruptura de selectores y documentación final verificable. La capa 17 amplía la portada con indicadores reales, filtros avanzados, favoritos, tema oscuro, ficha enriquecida y desglose de reglas de préstamo. La entrega queda integrada en `main` y respaldada por las ramas semanales.
