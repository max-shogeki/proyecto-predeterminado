# Pruebas funcionales con Selenium IDE

## 1. Pruebas funcionales

Las **pruebas funcionales** verifican que el sistema cumple los requisitos desde el punto de vista del usuario: navegación, formularios, mensajes, filtros y flujos completos. Se ejecutan sobre la interfaz real y comprueban el comportamiento observable, no la estructura interna del código.

En Biblio se prueban:

- Visualización del catálogo cargado desde la API.
- Búsqueda y filtro de libros.
- Evaluación de préstamos con estudiantes activos e inactivos.
- Apertura y cierre del modal de detalles.
- Consulta asíncrona de disponibilidad (base para las esperas de la semana 12).

## 2. ¿Qué es Selenium IDE?

Selenium IDE es una extensión de navegador para **grabar, editar y reproducir** interacciones del usuario. Genera scripts en formato `.side` (JSON), que pueden ejecutarse en el navegador o con `selenium-side-runner` en línea de comandos. Es ideal para prototipar pruebas funcionales y para que el equipo comprenda los flujos antes de programarlos con Selenium WebDriver.

## 3. Proyecto `biblio.side`

| Elemento | Descripción |
|---|---|
| `url` | `http://localhost:8080` |
| `tests` | 6 pruebas funcionales (`cp-ui-01` a `cp-ui-06`) |
| `suites` | `Suite funcional Biblio TAPF` con las 6 pruebas |
| Comandos usados | `open`, `click`, `type`, `select`, `waitForElementVisible`, `waitForElementNotVisible`, `assertText`, `assertElementNotPresent` |

### Localizadores utilizados

| Elemento | Localizador |
|---|---|
| Título principal | `css=#titulo-principal` |
| Enlace al catálogo | `css=#nav-catalogo` |
| Tabla de libros | `css=#tabla-libros` |
| Primera fila | `css=#tabla-libros tbody tr:nth-child(1)` |
| Título del primer libro | `css=#tabla-libros tbody tr:nth-child(1) td.titulo-libro` |
| Buscador | `css=#buscar-libro` |
| Botón buscar | `css=#btn-buscar` |
| Filtro de categoría | `css=#filtro-categoria` |
| Estudiante | `css=#estudiante` |
| Campo stock | `css=#stock` |
| Campo préstamos activos | `css=#prestamos-activos` |
| Botón evaluar | `css=#btn-evaluar` |
| Resultado | `css=#resultado-prestamo` |
| Botón detalles | `css=... .boton-detalles` |
| Modal | `css=#modal-libro` |
| Cerrar modal | `css=#cerrar-modal` |
| Sin resultados | `css=#sin-resultados` |

## 4. Casos de prueba

### CP-UI-01 — Ver catálogo

1. Abrir `/`.
2. Esperar y verificar el título `Biblioteca Virtual - IESTP Manuel Núñez Butrón`.
3. Hacer clic en **Catálogo**.
4. Esperar la tabla y verificar el total de libros (3), el primer título y el autor del segundo libro.

### CP-UI-02 — Buscar libro

1. Escribir `Spring` en el buscador y hacer clic en **Buscar**.
2. Verificar que el primer resultado sea `Spring Boot básico`.
3. Escribir `ZZZ` y buscar.
4. Verificar el mensaje `No se encontraron libros con ese criterio.`.

### CP-UI-03 — Préstamo autorizado

1. Ir a **Préstamo**.
2. Seleccionar `Juan Perez (activo)`, stock `2`, préstamos activos `0`.
3. Evaluar y verificar `✅ Préstamo AUTORIZADO`.

### CP-UI-04 — Préstamo denegado

1. Seleccionar `Maria Lopez (inactivo)`, stock `1`, préstamos activos `0`.
2. Evaluar y verificar `❌ Préstamo DENEGADO`.

### CP-UI-05 — Detalles del libro

1. Hacer clic en **Detalles** del primer libro.
2. Verificar que el modal muestra `Java desde cero`.
3. Cerrar y verificar que el modal deja de ser visible.

### CP-UI-06 — Filtro por categoría

1. Seleccionar la categoría `Desarrollo Web`.
2. Hacer clic en **Buscar**.
3. Verificar que solo se muestra `Spring Boot básico` y que no existe una segunda fila.

## 5. Ejecución

### Desde la extensión

1. Instalar Selenium IDE desde la tienda de extensiones del navegador.
2. Abrir el proyecto `selenium/biblio.side`.
3. Ejecutar la suite con el botón **Run all tests**.

### Desde la terminal

```bash
npm install -g selenium-side-runner
selenium-side-runner --base-url http://localhost:8080 selenium/biblio.side
```

Resultado obtenido: **6 pruebas ejecutadas, 6 correctas** (≈20,9 s).

## 6. Limitaciones y siguiente paso

- Selenium IDE es excelente para **prototipar** y documentar flujos, pero no para suites grandes: no ofrece una estructura de código mantenible, manejo avanzado de datos ni integración nativa con JUnit/TestNG.
- La semana 8 migra estos flujos a **Selenium WebDriver** con Java, lo que permite Page Object Model, esperas explícitas, pruebas parametrizadas y ejecución cross-browser.
- Las pruebas de Selenium IDE se conservan como evidencia y como especificación funcional de los flujos que luego se automatizan con WebDriver.
