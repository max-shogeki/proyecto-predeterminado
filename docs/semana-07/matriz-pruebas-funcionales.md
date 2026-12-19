# Matriz de pruebas funcionales — Semana 7

Trazabilidad entre las pruebas grabadas en `selenium/biblio.side`, los comandos de Selenium IDE, los localizadores y el resultado esperado en la interfaz.

## 1. Suite funcional Biblio TAPF

| Caso | Flujo | Comandos principales | Localizadores | Resultado esperado | Comandos en `.side` |
|---|---|---|---|---|---|
| CP-UI-01 | Ver catálogo de libros | `open`, `waitForElementVisible`, `click`, `assertText`, `assertElementPresent` | `#titulo-principal`, `#nav-catalogo`, `#tabla-libros`, `tbody tr:nth-child(1) td.titulo-libro` | Título de la página, 3 libros, primer título y autor del segundo | 8 |
| CP-UI-02 | Buscar libro por título | `type`, `click`, `assertText`, `assertElementPresent` | `#buscar-libro`, `#btn-buscar`, `td.titulo-libro`, `#sin-resultados` | `Spring` muestra `Spring Boot básico`; `ZZZ` muestra el mensaje sin resultados | 10 |
| CP-UI-03 | Evaluar préstamo autorizado | `click`, `select`, `type`, `assertText` | `#nav-prestamo`, `#estudiante`, `#stock`, `#prestamos-activos`, `#btn-evaluar`, `#resultado-prestamo` | `✅ Préstamo AUTORIZADO` | 8 |
| CP-UI-04 | Denegar préstamo a estudiante inactivo | `select`, `type`, `click`, `assertText` | `#estudiante`, `#stock`, `#prestamos-activos`, `#btn-evaluar`, `#resultado-prestamo` | `❌ Préstamo DENEGADO` | 8 |
| CP-UI-05 | Abrir y cerrar detalles | `click`, `waitForElementVisible`, `assertText`, `waitForElementNotVisible` | `.boton-detalles`, `#modal-libro`, `#detalle-titulo`, `#cerrar-modal` | Modal con `Java desde cero`; deja de ser visible al cerrar | 7 |
| CP-UI-06 | Filtrar por categoría | `select`, `click`, `assertElementPresent`, `assertElementNotPresent` | `#filtro-categoria`, `#btn-buscar`, `td.titulo-libro` | Solo `Spring Boot básico`; no existe segunda fila | 7 |

Total: **6 pruebas**, **48 comandos**, **1 suite** (`Suite funcional Biblio TAPF`).

## 2. Cobertura funcional

| Flujo de usuario | Caso | Elemento de la interfaz | Regla o requisito |
|---|---|---|---|
| Carga inicial del catálogo | CP-UI-01 | Tabla `#tabla-libros` | RF-01 |
| Búsqueda por texto y estado vacío | CP-UI-02 | Buscador y `#sin-resultados` | RF-01 |
| Evaluación autorizada | CP-UI-03 | Formulario de préstamo | R4 |
| Evaluación denegada por inactividad | CP-UI-04 | Formulario de préstamo | R2 |
| Detalle del libro | CP-UI-05 | Modal `#modal-libro` | RF-02 |
| Filtro por categoría | CP-UI-06 | Selector `#filtro-categoria` | RF-01 |

## 3. Verificación de ejecución

| Ejecutor | Comando | Resultado |
|---|---|---|
| Selenium IDE (extensión) | Abrir `selenium/biblio.side` y ejecutar la suite | 6/6 pruebas correctas |
| `selenium-side-runner` | `selenium-side-runner --base-url http://localhost:8080 selenium/biblio.side` | 6 passed, 6 total (≈20,9 s) |

## 4. Criterios de aceptación

- Cada caso tiene un flujo de usuario observable y un resultado esperado con texto verificable.
- Los localizadores usan `id` o clases estables; no dependen de la posición del ratón.
- La suite se conserva como especificación funcional para migrarla a WebDriver en la semana 8.
- La interfaz mantiene un único `h1`, regiones semánticas y metadatos descritos en [accesibilidad y SEO](accesibilidad-seo.md).
