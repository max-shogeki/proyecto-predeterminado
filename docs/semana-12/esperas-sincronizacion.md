# Sincronización y esperas en Selenium WebDriver

## 1. El problema de la sincronización

Una página web moderna no termina de cargar cuando el navegador dispara `load`: el JavaScript sigue ejecutándose, hace peticiones `fetch`, renderiza componentes y habilita controles después. Si una prueba busca un elemento antes de que exista, obtiene `NoSuchElementException`; si interactúa antes de que esté habilitado, obtiene `ElementNotInteractableException`. Los fallos intermitentes casi siempre son problemas de **sincronización**, no de localización.

Ejemplo real de Biblio: el panel del laboratorio se agrega al DOM **2 segundos después** del clic. Buscarlo inmediatamente falla.

## 2. Espera implícita

Se configura una vez por sesión y se aplica a **cada** `findElement`/`findElements`:

```java
driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
driver.findElement(By.id("btn-diferido")).click();
WebElement panel = driver.findElement(By.id("panel-diferido")); // espera hasta 5 s
```

Características:

- Es global para el driver.
- Solo espera a que el elemento **exista en el DOM**, no a que sea visible o interactuable.
- Si el elemento aparece antes, continúa de inmediato.
- No sirve para esperar condiciones como "texto igual a", "elemento clickeable" o "elemento invisible".

> **Advertencia:** mezclar esperas implícitas y explícitas puede producir tiempos difíciles de predecir. La recomendación actual de Selenium es usar **solo esperas explícitas** y dejar la implícita en 0.

## 3. Espera explícita

`WebDriverWait` + `ExpectedConditions` permite esperar una condición concreta:

```java
WebDriverWait espera = new WebDriverWait(driver, Duration.ofSeconds(10));

WebElement panel = espera.until(
        ExpectedConditions.visibilityOfElementLocated(By.id("panel-diferido")));
```

### Condiciones más usadas

| Condición | Espera a que… |
|---|---|
| `presenceOfElementLocated` | El elemento exista en el DOM |
| `visibilityOfElementLocated` | Exista y sea visible |
| `elementToBeClickable` | Sea visible y esté habilitado |
| `textToBe(locator, texto)` | El texto sea exactamente el indicado |
| `textContains` | El texto contenga una cadena |
| `attributeContains` | Un atributo contenga un valor |
| `invisibilityOf` / `invisibilityOfElementLocated` | El elemento deje de ser visible o desaparezca |
| `numberOfElementsToBe` | Haya exactamente N elementos |
| `numberOfWindowsToBe` | Haya N ventanas abiertas |
| `alertIsPresent` | Aparezca una alerta nativa |
| `frameToBeAvailableAndSwitchToIt` | Un iframe esté disponible |
| `urlContains` / `titleIs` | La URL o el título cambien |
| `and(...)` / `or(...)` | Se cumplan varias condiciones |

### Esperar texto

```java
espera.until(ExpectedConditions.textToBe(By.id("estado-progreso"), "Completado"));
```

### Esperar habilitación

```java
WebElement tardio = driver.findElement(By.id("btn-tardio"));
espera.until(ExpectedConditions.elementToBeClickable(tardio));
tardio.click();
```

### Esperar desaparición

```java
espera.until(ExpectedConditions.visibilityOf(mensaje));
espera.until(ExpectedConditions.invisibilityOf(mensaje));
```

### Condiciones combinadas

```java
espera.until(ExpectedConditions.and(
        ExpectedConditions.visibilityOfElementLocated(By.id("panel-diferido")),
        ExpectedConditions.textToBe(By.id("panel-diferido"), "Panel cargado a los 2 segundos")));
```

## 4. Espera fluida

`FluentWait` permite configurar el **intervalo de sondeo** y las **excepciones ignoradas**:

```java
FluentWait<WebDriver> fluida = new FluentWait<>(driver)
        .withTimeout(Duration.ofSeconds(10))
        .pollingEvery(Duration.ofMillis(200))
        .ignoring(NoSuchElementException.class);

String valor = fluida.until(d -> {
    String texto = d.findElement(By.id("contador-espera")).getText();
    return "3".equals(texto) ? texto : null;
});
```

Características:

- `pollingEvery`: cada cuánto se evalúa la condición (por defecto 500 ms).
- `ignoring`: excepciones que no deben abortar la espera (útil cuando el elemento aún no existe).
- Permite condiciones personalizadas con una función lambda.
- `WebDriverWait` es una especialización de `FluentWait` con sondeo de 500 ms.

## 5. Comparación

| Aspecto | Implícita | Explícita | Fluida |
|---|---|---|---|
| Alcance | Global al driver | Por espera | Por espera |
| Condición | Existencia en DOM | Cualquier `ExpectedCondition` | Función personalizada |
| Sondeo | Fijo (~500 ms) | 500 ms por defecto | Configurable |
| Ignorar excepciones | No | Parcial | Sí, configurable |
| Recomendación | Evitar en pruebas nuevas | **Preferida** | Casos especiales |

## 6. Timeouts de sesión

Además de las esperas de elementos, el driver tiene límites globales:

| Timeout | Método | Valor en Biblio |
|---|---|---|
| Carga de página | `pageLoadTimeout` / `getPageLoadTimeout` | 30 s |
| Ejecución de script | `scriptTimeout` / `getScriptTimeout` | 20 s |
| Espera implícita | `implicitlyWait` / `getImplicitWaitTimeout` | 0 s por defecto |

`DriverFactory` configura los dos primeros al crear el navegador. La prueba CP-S12-09 verifica los valores y modifica la espera implícita a 3 s.

## 7. Antipatrones

| Antipatrón | Problema | Alternativa |
|---|---|---|
| `Thread.sleep(3000)` | Espera fija: lenta si sobra, frágil si falta | `WebDriverWait` con la condición real |
| Mezclar implícita y explícita | Tiempos impredecibles y difíciles de depurar | Dejar implícita en 0 |
| Esperar `presenceOf` antes de hacer clic | El elemento puede existir pero estar oculto | `elementToBeClickable` |
| Esperar un tiempo mayor "por si acaso" | Enmascara problemas de rendimiento | Medir y ajustar la condición |
| Capturar `NoSuchElementException` en un bucle manual | Reinventa `FluentWait` con menos control | `FluentWait` con `ignoring` |
| Depender de `implicitlyWait` para visibilidad | La implícita no evalúa visibilidad | Condición explícita |

## 8. Buenas prácticas

1. Usar **esperas explícitas** con la condición más específica posible.
2. Esperar el **efecto observable** (texto, visibilidad, habilitación), no un tiempo arbitrario.
3. Encapsular las esperas en un método o en un Page Object (semana 14) para no repetirlas.
4. Mantener timeouts razonables (10 s suele ser suficiente en local; más en CI).
5. No ocultar fallos aumentando el timeout: investigar por qué el elemento tarda.
6. Verificar también las condiciones negativas (desaparición, ausencia) cuando el requisito lo exija.
7. Documentar las duraciones esperadas de los procesos asíncronos.

## 9. Resultados y aprendizajes

- La espera implícita de 5 s encontró un panel creado a los 2 s; la prueba midió más de 1.5 s de espera real.
- La espera explícita permite condiciones que la implícita no cubre: texto, clicabilidad, invisibilidad.
- `FluentWait` con sondeo de 200 ms detectó el contador en `3` sin `Thread.sleep`.
- Un timeout de 1 s sobre un elemento inexistente produce `TimeoutException`, no `NoSuchElementException`.
- Combinar `and(visibilidad, texto)` evita falsos positivos por elementos visibles pero aún sin contenido.

## 10. Solución de problemas

| Síntoma | Causa probable | Solución |
|---|---|---|
| `TimeoutException` | El elemento no apareció, cambió el localizador o la condición es incorrecta | Revisar el DOM y la condición; capturar pantalla |
| `NoSuchElementException` con `WebDriverWait` | Se usó `findElement` antes de la espera | Esperar con `visibilityOfElementLocated` |
| `ElementNotInteractableException` | El elemento está oculto o deshabilitado | Esperar `elementToBeClickable` |
| La prueba es rápida en local y falla en CI | CI más lento o red intermitente | Aumentar timeout con criterio y estabilizar datos |
| La espera implícita "contamina" otras pruebas | Es global y persiste en la sesión | Reiniciar el driver por prueba o dejarla en 0 |
| `Thread.sleep` "soluciona" el fallo | Se oculta la causa real | Reemplazar por condición explícita |
