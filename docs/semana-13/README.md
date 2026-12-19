# Semana 13 — Manejo de excepciones en Selenium WebDriver

| Elemento | Detalle |
|---|---|
| Tema | `ElementNotVisibleException`, `NoSuchElementException`, `TimeoutException` y otras excepciones de Selenium |
| Indicador de logro | Implementa el manejo de excepciones en Selenium WebDriver para asegurar el correcto funcionamiento de los scripts |
| Instrumento | Rúbrica |

## Evidencias

1. **Bloque «Excepciones»** en [`laboratorio.html`](../../src/main/resources/static/laboratorio.html) con un botón oculto que se muestra desde otro control.
2. **`ExcepcionesTest`** (`src/test/java/.../selenium/ExcepcionesTest.java`): 10 pruebas que reproducen y manejan las excepciones más frecuentes.
3. [Guía de manejo de excepciones](manejo-excepciones.md).
4. [Matriz de excepciones](matriz-excepciones.md) y [rúbrica](rubrica.md).
5. Capa de interfaz 13 registrada en [evolución de capas](../interfaz/capas.md): sistema de radios consistentes y acento en el bloque de excepciones.

## Excepciones cubiertas

| Excepción | Situación que la provoca | Manejo aplicado | Caso |
|---|---|---|---|
| `NoSuchElementException` | Se busca un `id` inexistente | Captura con `assertThrows` y recuperación posterior | CP-S13-01 |
| `TimeoutException` | La condición no se cumple en 1 s | Captura y verificación del mensaje | CP-S13-02 |
| `ElementNotInteractableException` | Clic en un párrafo oculto | Verificación de `isDisplayed()` y captura | CP-S13-03 |
| `ElementNotInteractableException` | Clic en un botón oculto | Verificación y captura | CP-S13-04 |
| `StaleElementReferenceException` | Se elimina el nodo del DOM y se reutiliza la referencia | Captura y nueva búsqueda | CP-S13-05 |
| `InvalidSelectorException` | XPath mal formado | Captura | CP-S13-06 |
| `NoAlertPresentException` | `switchTo().alert()` sin alerta | Captura | CP-S13-07 |
| `NoSuchFrameException` | `switchTo().frame()` con nombre inexistente | Captura | CP-S13-08 |
| `NoSuchElementException` | Se detecta la ausencia y se espera la creación | Recuperación con espera explícita | CP-S13-09 |
| `ElementNotInteractableException` | Se muestra el botón oculto y se reintenta el clic | Reintento tras esperar visibilidad | CP-S13-10 |

## Casos de prueba

| Caso | Escenario | Verificación |
|---|---|---|
| CP-S13-01 | Elemento inexistente | `NoSuchElementException` con el localizador en el mensaje |
| CP-S13-02 | Espera agotada | `TimeoutException` tras 1 segundo |
| CP-S13-03 | Clic en `#mensaje-temporal` oculto | `ElementNotInteractableException` |
| CP-S13-04 | Clic en `#btn-oculto` oculto | `ElementNotInteractableException` |
| CP-S13-05 | Panel eliminado del DOM | `StaleElementReferenceException` y ausencia del nodo |
| CP-S13-06 | XPath `//*[` | `InvalidSelectorException` |
| CP-S13-07 | Alerta inexistente | `NoAlertPresentException` |
| CP-S13-08 | Iframe inexistente | `NoSuchFrameException` |
| CP-S13-09 | Ausencia inicial del panel | Se hace clic, se espera y se valida el panel |
| CP-S13-10 | Botón oculto | Se muestra, se espera visibilidad y el clic funciona |

## Resultados verificados

```text
Tests run: 97, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

| Grupo | Pruebas | Resultado |
|---|---|---|
| Semanas 3–4 (unitarias) | 32 | Correctas |
| Semana 8 (WebDriver) | 5 | Correctas |
| Semana 9 (localizadores y elementos) | 19 | Correctas |
| Semana 10 (interacciones DOM) | 10 | Correctas |
| Semana 11 (relativos y Select) | 12 | Correctas |
| Semana 12 (esperas) | 9 | Correctas |
| Semana 13 (excepciones) | 10 | Correctas |
| **Total** | **97** | **0 fallos** |

## Observación técnica

En Chrome 159, `click()` sobre un `<button disabled>` **no lanza** `ElementNotInteractableException`: el driver ignora la acción. Por eso la prueba de elemento no interactuable usa elementos **ocultos** (`hidden`), cuyo comportamiento sí es consistente, y se documenta que para controles deshabilitados conviene verificar `isEnabled()` antes de interactuar.

## Cómo ejecutar

```bash
./mvnw test -Dtest=ExcepcionesTest   # solo excepciones
./mvnw test                          # suite completa
```
