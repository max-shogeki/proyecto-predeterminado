# Semana 7 — Automatización de pruebas funcionales con Selenium IDE

| Elemento | Detalle |
|---|---|
| Tema | Introducción a las pruebas funcionales; introducción a Selenium IDE; creación de scripts con Selenium IDE |
| Indicador de logro | Identifica la automatización de pruebas funcionales utilizando el framework Selenium IDE |
| Instrumento | Rúbrica |

## Evidencias

1. **Interfaz web funcional de Biblio** en `src/main/resources/static/`:
   - `index.html`: inicio, catálogo, evaluación de préstamos y ayuda.
   - `css/styles.css`: diseño responsivo.
   - `js/app.js`: consumo de `/libros` y `/api/prestamos/evaluar`, búsqueda, filtro, modal y consulta asíncrona de disponibilidad.
2. **Proyecto Selenium IDE** [`selenium/biblio.side`](../../selenium/biblio.side) con 6 pruebas funcionales y una suite.
3. **Evidencia visual** de la interfaz: [evidencia-ui.png](evidencia-ui.png).
4. [Guía de Selenium IDE](selenium-ide.md): pruebas funcionales, comandos, casos y ejecución.
5. [Matriz de pruebas funcionales](matriz-pruebas-funcionales.md): suite, comandos, selectores, cobertura y resultados.
6. [Capas HTML, accesibilidad y SEO — capa 07](accesibilidad-seo.md): metadatos, JSON-LD, enlace de salto, foco visible y estilos de impresión.
7. [Rúbrica de la semana](rubrica.md).

## Pruebas funcionales diseñadas

| Caso | Escenario | Resultado esperado |
|---|---|---|
| CP-UI-01 | Ver catálogo de libros | Se muestran 3 libros y el título de la página |
| CP-UI-02 | Buscar libro por título | "Spring" muestra "Spring Boot básico"; "ZZZ" muestra el mensaje sin resultados |
| CP-UI-03 | Evaluar préstamo autorizado | Estudiante activo, stock 2 y 0 préstamos → `✅ Préstamo AUTORIZADO` |
| CP-UI-04 | Denegar préstamo a estudiante inactivo | María López → `❌ Préstamo DENEGADO` |
| CP-UI-05 | Abrir y cerrar detalles | El modal muestra "Java desde cero" y se cierra correctamente |
| CP-UI-06 | Filtrar por categoría | "Desarrollo Web" muestra solo "Spring Boot básico" |

## Resultados verificados

La suite se ejecutó con `selenium-side-runner` (ejecutor oficial de Selenium IDE) contra la aplicación local:

```text
PASS  main.test.js
  Running suite Suite funcional Biblio TAPF
    √ CP-UI-01 Ver catálogo de libros (7499 ms)
    √ CP-UI-02 Buscar libro por título (2750 ms)
    √ CP-UI-03 Evaluar préstamo autorizado (2284 ms)
    √ CP-UI-04 Denegar préstamo a estudiante inactivo (2328 ms)
    √ CP-UI-05 Abrir y cerrar detalles de un libro (2089 ms)
    √ CP-UI-06 Filtrar libros por categoría (1960 ms)
Tests: 6 passed, 6 total
```

## Cómo ejecutar

### Opción A — Selenium IDE en el navegador

1. Instalar la extensión **Selenium IDE** en Chrome, Edge o Firefox.
2. Levantar la aplicación:

   ```bash
   ./mvnw spring-boot:run
   ```

3. Abrir Selenium IDE → **Open an existing project** → seleccionar `selenium/biblio.side`.
4. Verificar que la URL base sea `http://localhost:8080`.
5. Ejecutar la suite **Suite funcional Biblio TAPF**.

### Opción B — Línea de comandos

```bash
npm install -g selenium-side-runner
selenium-side-runner --base-url http://localhost:8080 selenium/biblio.side
```

La interfaz también se puede abrir directamente en `http://localhost:8080/` con la aplicación en ejecución.
