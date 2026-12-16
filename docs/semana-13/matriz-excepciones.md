# Matriz de excepciones — Semana 13

| Excepción | Acción que la provoca | Elemento / contexto | Manejo en la prueba | Resultado esperado | Caso |
|---|---|---|---|---|---|
| `NoSuchElementException` | `findElement(By.id("elemento-inexistente"))` | Documento del laboratorio | `assertThrows` + mensaje con el localizador | Excepción con `elemento-inexistente` | CP-S13-01 |
| `TimeoutException` | Espera de 1 s por `#panel-que-nunca-aparece` | `WebDriverWait` | `assertThrows` | Excepción al agotarse el tiempo | CP-S13-02 |
| `ElementNotInteractableException` | `click()` sobre `#mensaje-temporal` | Párrafo con `hidden` | `isDisplayed()` + `assertThrows` | El clic no se ejecuta | CP-S13-03 |
| `ElementNotInteractableException` | `click()` sobre `#btn-oculto` | Botón con `hidden` | `isDisplayed()` + `assertThrows` | El clic no se ejecuta | CP-S13-04 |
| `StaleElementReferenceException` | `getText()` tras `remove()` del panel | `#panel-diferido` | `assertThrows` + `findElements` vacío | La referencia queda obsoleta | CP-S13-05 |
| `InvalidSelectorException` | `findElement(By.xpath("//*["))` | Selector mal formado | `assertThrows` | Falla inmediata de sintaxis | CP-S13-06 |
| `NoAlertPresentException` | `switchTo().alert()` sin alerta | Contexto de alerta | `assertThrows` | No hay alerta que manejar | CP-S13-07 |
| `NoSuchFrameException` | `switchTo().frame("marco-que-no-existe")` | Contexto de iframe | `assertThrows` | El marco no existe | CP-S13-08 |
| `NoSuchElementException` | Primera búsqueda de `#panel-diferido` | Carga diferida | Captura y recuperación con espera | El panel aparece a los 2 s | CP-S13-09 |
| `ElementNotInteractableException` | Primer clic en `#btn-oculto` | Botón oculto | Captura, se muestra el botón y se reintenta | El clic se ejecuta tras mostrarlo | CP-S13-10 |

## Estrategias de recuperación

| Situación | Recuperación aplicada |
|---|---|
| Elemento aún no creado | Clic en el disparador + `WebDriverWait` por visibilidad |
| Elemento oculto | Mostrar el elemento y esperar `visibilityOf` |
| Referencia obsoleta | Volver a localizar el elemento |
| Contexto incorrecto | Restaurar con `defaultContent()` / `switchTo().window()` |
| Selector inválido | Corregir la expresión (no se reintenta) |
| Alerta ausente | No invocarla sin `alertIsPresent()` |

## Mensajes y evidencia

| Elemento | Qué debe incluir el mensaje |
|---|---|
| Localizador | `id`, `name`, CSS o XPath usado |
| Contexto | URL actual y título de la página |
| Momento | Tiempo de espera configurado |
| Estado | Visibilidad, habilitación y texto del elemento |
| Evidencia | Captura de pantalla y HTML en caso de fallo real |

## Nota sobre `ElementNotVisibleException`

| Versión | Estado |
|---|---|
| Selenium 1–2 | Disponible |
| Selenium 3 | Obsoleta |
| Selenium 4 | Reemplazada por `ElementNotInteractableException` |

La prueba CP-S13-03 y CP-S13-04 cubren el comportamiento actual equivalente.
