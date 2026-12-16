# Rúbrica — Semana 9: localizadores y manejo de elementos

Instrumento de evaluación: **rúbrica**. Niveles: **Logrado (3)**, **En proceso (2)**, **Inicio (1)**.

| N.º | Criterio | Logrado (3) | En proceso (2) | Inicio (1) | Evidencia | Autoevaluación |
|---|---|---|---|---|---|---|
| 1 | Identifica elementos del DOM | Usa `id`, `name`, clase, etiqueta, texto de enlace, CSS y XPath de forma pertinente | Usa solo dos o tres estrategias | No distingue estrategias de localización | `LocalizadoresTest` CP-S09-01 a CP-S09-10 | Logrado |
| 2 | Selecciona la estrategia adecuada | Justifica la elección y evita XPath absolutos | Usa estrategias válidas pero poco mantenibles | Depende de posiciones frágiles | `matriz-localizadores.md` | Logrado |
| 3 | Recorre colecciones de elementos | Itera filas y celdas, extrae datos y los valida con listas o streams | Itera sin validar todos los datos | No recorre listas | `ManejoElementosTest` CP-S09-11, CP-S09-18 | Logrado |
| 4 | Busca dentro de un elemento | Acota la búsqueda a filas o contenedores | Busca desde el documento completo | No comprende el ámbito de búsqueda | CP-S09-12 | Logrado |
| 5 | Lee atributos, propiedades y estados | Distingue `getDomAttribute`, `getDomProperty`, `getText`, `isDisplayed`, `isEnabled` | Confunde atributo con propiedad | No valida estados | CP-S09-13, CP-S09-16 | Logrado |
| 6 | Opera controles de formulario | Escribe, limpia, selecciona con `Select` y verifica valores | Opera controles sin verificar el resultado | No logra interactuar | CP-S09-14, CP-S09-15 | Logrado |
| 7 | Comprende la estructura DOM | Verifica `thead`, `tbody`, filas y celdas; usa ejes XPath | Verifica solo el texto visible | No relaciona nodos | CP-S09-09, CP-S09-17 | Logrado |
| 8 | Ejecuta y documenta | Suite completa en verde y documentación con evidencias | Ejecuta con fallos aislados | No ejecuta ni documenta | 56 pruebas, `docs/semana-09/` | Logrado |

## Sustento de la autoevaluación

- **Criterio 1 y 2:** las 10 pruebas de `LocalizadoresTest` cubren las ocho estrategias y una prueba demuestra equivalencia entre cuatro de ellas; la matriz documenta la elección.
- **Criterio 3 y 4:** se recorren las 3 filas y sus 5 celdas, se extraen listas completas y se filtran con streams; la prueba 12 busca dentro de una fila.
- **Criterio 5:** se comprobó la diferencia entre `getText()` (`TÍTULO`) y `textContent` (`Título`) por el CSS de mayúsculas.
- **Criterio 6:** se usó `Select` por texto y por valor, y se verificó el estado deshabilitado del código de préstamo.
- **Criterio 7:** se usaron los ejes `following-sibling`, `parent` y `ancestor`, y se validó la estructura de la tabla.
- **Criterio 8:** `mvnw test` reporta **56 pruebas, 0 fallos**.
