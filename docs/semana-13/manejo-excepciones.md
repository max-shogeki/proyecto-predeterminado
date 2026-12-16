# Manejo de excepciones en Selenium WebDriver

## 1. Por qué fallan los scripts

Una prueba funcional puede fallar por tres razones principales:

1. **El elemento no está**: el localizador es incorrecto o el contenido aún no se cargó.
2. **El elemento no es interactuable**: está oculto, deshabilitado o cubierto por otro elemento.
3. **El estado no es el esperado**: el texto, el valor o la cantidad de elementos todavía no cambiaron.

Selenium traduce cada situación en una excepción distinta. Conocerlas permite diagnosticar rápido y escribir recuperaciones correctas, en lugar de agregar pausas o capturar `Exception` a ciegas.

## 2. Jerarquía de excepciones

Todas heredan de `WebDriverException`:

```text
WebDriverException
├── NoSuchElementException
├── NoSuchFrameException
├── NoSuchWindowException
├── NoAlertPresentException
├── ElementNotInteractableException
├── ElementClickInterceptedException
├── StaleElementReferenceException
├── InvalidSelectorException
├── InvalidElementStateException
├── TimeoutException
├── SessionNotCreatedException
└── WebDriverTimeoutException
```

`TimeoutException` proviene de `org.openqa.selenium` y es la que lanza `WebDriverWait` al agotarse.

## 3. Excepciones frecuentes

| Excepción | Cuándo ocurre | Cómo manejarla |
|---|---|---|
| `NoSuchElementException` | `findElement` no encuentra el elemento | Revisar el localizador; esperar su aparición; usar `findElements` si la ausencia es válida |
| `TimeoutException` | La espera explícita agota el tiempo | Verificar la condición, el localizador y el rendimiento; capturar para adjuntar evidencia |
| `ElementNotInteractableException` | El elemento existe pero no es visible, está deshabilitado o no recibe eventos | Esperar visibilidad/clicabilidad; verificar `isDisplayed()` e `isEnabled()` |
| `ElementClickInterceptedException` | Otro elemento (modal, overlay, banner) cubre el objetivo | Cerrar el overlay o esperar a que desaparezca; no forzar el clic con JavaScript sin analizar |
| `StaleElementReferenceException` | El DOM se volvió a renderizar y la referencia anterior ya no es válida | Volver a localizar el elemento y reintentar la acción |
| `InvalidSelectorException` | CSS o XPath mal formado | Validar la expresión en DevTools antes de usarla |
| `NoAlertPresentException` | Se intenta acceder a una alerta que no existe | Esperar `alertIsPresent()` antes de `switchTo().alert()` |
| `NoSuchFrameException` | El iframe no existe o cambió de nombre | Esperar `frameToBeAvailableAndSwitchToIt` |
| `NoSuchWindowException` | El handle de ventana ya no es válido | Volver a leer `getWindowHandles()` |
| `InvalidElementStateException` | Se intenta escribir en un campo no editable | Verificar `readonly`/`disabled` antes de `sendKeys` |
| `SessionNotCreatedException` | Navegador y driver incompatibles | Actualizar el navegador o dejar que Selenium Manager resuelva |

### Sobre `ElementNotVisibleException`

En Selenium 1 y 2 existía `ElementNotVisibleException`. En Selenium 3 se volvió obsoleta y en Selenium 4 **ya no está disponible**: los casos de elementos no visibles se reportan como `ElementNotInteractableException` (o `ElementClickInterceptedException` cuando otro elemento cubre el objetivo). El sílabo la menciona por su valor histórico; en el código actual se maneja su equivalente.

## 4. Patrones de manejo

### 4.1 Verificar antes de interactuar

```java
WebElement oculto = driver.findElement(By.id("btn-oculto"));
assertFalse(oculto.isDisplayed());
assertThrows(ElementNotInteractableException.class, oculto::click);
```

### 4.2 Esperar la condición en lugar de capturar y dormir

```java
driver.findElement(By.id("btn-mostrar-oculto")).click();
new WebDriverWait(driver, Duration.ofSeconds(10))
        .until(ExpectedConditions.visibilityOf(oculto));
oculto.click();
```

### 4.3 Recuperarse de un elemento obsoleto

```java
WebElement panel = driver.findElement(By.id("panel-diferido"));
((JavascriptExecutor) driver).executeScript("arguments[0].remove();", panel);

assertThrows(StaleElementReferenceException.class, panel::getText);

// La referencia ya no sirve: se vuelve a localizar
WebElement nuevoPanel = driver.findElement(By.id("panel-diferido"));
```

Regla: **nunca reutilizar** un `WebElement` después de que el DOM cambió. Volver a localizarlo es más barato que depurar un fallo intermitente.

### 4.4 Capturar para enriquecer el diagnóstico

```java
try {
    espera.until(ExpectedConditions.visibilityOfElementLocated(By.id("panel-diferido")));
} catch (TimeoutException e) {
    // Adjuntar captura, URL y HTML para el reporte
    throw new AssertionError("El panel no apareció en 10 s", e);
}
```

Capturar no debe **silenciar** el fallo: se registra evidencia y se relanza o se convierte en un fallo de aserción claro.

### 4.5 Reintento controlado

Un reintento solo es válido si la causa es transitoria y la acción es idempotente:

```java
for (int intento = 1; intento <= 3; intento++) {
    try {
        elemento.click();
        break;
    } catch (StaleElementReferenceException e) {
        elemento = driver.findElement(localizador);
    }
}
```

Los reintentos indiscriminados ocultan defectos reales y alargan las suites.

## 5. Antipatrones

| Antipatrón | Consecuencia | Alternativa |
|---|---|---|
| `catch (Exception e) {}` | El fallo desaparece y la prueba “pasa” sin validar nada | Capturar la excepción específica y fallar con contexto |
| `Thread.sleep` tras cada acción | Suites lentas y aún frágiles | Esperas explícitas |
| Usar `try/catch` para todo | Se enmascaran defectos de la aplicación | Manejar solo lo esperado |
| Reintentar sin límite | Un bug real se convierte en un bucle | Máximo de intentos y registro |
| Clic forzado con JavaScript | Oculta un problema de usabilidad real | Resolver el overlay o la condición |
| Ignorar el mensaje de la excepción | Se pierde la causa raíz | Leer y registrar el mensaje y el localizador |

## 6. Estrategia recomendada

1. **Prevenir** con localizadores estables y esperas explícitas.
2. **Detectar** con condiciones específicas y timeouts razonables.
3. **Diagnosticar** con capturas, URL, HTML y mensajes claros.
4. **Recuperar** solo cuando la causa sea transitoria y la acción segura.
5. **Fallar rápido** cuando el defecto es real.

## 7. Resultados y aprendizajes

- Se reprodujeron diez situaciones de error y todas se manejaron con la excepción específica.
- `findElement` lanza `NoSuchElementException`; `findElements` devuelve una lista vacía.
- `WebDriverWait` lanza `TimeoutException`, no `NoSuchElementException`.
- Eliminar un nodo invalida la referencia: `StaleElementReferenceException`.
- **Hallazgo:** en Chrome 159, `click()` sobre un botón `disabled` no lanza excepción; el driver ignora la acción. Para controles deshabilitados, verificar `isEnabled()` es más confiable que esperar una excepción.
- Un XPath mal formado produce `InvalidSelectorException` de inmediato, sin esperar el timeout.
- `switchTo().alert()` y `switchTo().frame()` fallan con excepciones propias cuando el contexto no existe.

## 8. Solución de problemas

| Síntoma | Causa probable | Solución |
|---|---|---|
| `NoSuchElementException` intermitente | Contenido dinámico | Espera explícita por visibilidad o presencia |
| `TimeoutException` con el elemento visible | La condición evalúa otra cosa (texto, atributo) | Revisar la condición y el localizador |
| `ElementNotInteractableException` | Elemento oculto, cubierto o deshabilitado | `isDisplayed()`, `isEnabled()`, esperar clicabilidad |
| `StaleElementReferenceException` | Renderizado posterior | Volver a localizar antes de cada acción |
| `InvalidSelectorException` | Expresión inválida | Probar el selector en DevTools |
| `NoAlertPresentException` | La alerta no se abrió o ya se aceptó | Esperar `alertIsPresent()` y manejar una sola vez |
| La prueba “pasa” aunque la app falla | `catch` vacío o aserción ausente | Fallar con contexto y validar el efecto |
