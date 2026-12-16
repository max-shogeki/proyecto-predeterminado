# Interacciones con el DOM en Selenium WebDriver

## 1. Interacción versus localización

Localizar un elemento responde a **dónde está**. Interactuar responde a **qué hacer con él**: hacer clic, escribir, arrastrar, pasar el mouse, abrir su menú contextual o ejecutar código en la página. Selenium 4 ofrece tres vías principales:

| Vía | Uso |
|---|---|
| `WebElement` | Acciones simples: `click()`, `sendKeys()`, `clear()`, `submit()` |
| `Actions` | Secuencias de bajo nivel: hover, doble clic, clic derecho, arrastrar, teclas modificadoras |
| `JavascriptExecutor` | Operaciones que la API estándar no cubre: scroll, lectura directa del DOM, eventos sintéticos |

## 2. La API `Actions`

`Actions` construye una secuencia de acciones y la ejecuta con `perform()`:

```java
new Actions(driver)
        .moveToElement(zona)
        .click()
        .perform();
```

Las acciones se encadenan y se ejecutan en orden. Las más usadas:

| Método | Efecto |
|---|---|
| `moveToElement(elemento)` | Mueve el puntero al centro del elemento (activa `:hover`) |
| `click(elemento)` | Clic simple |
| `doubleClick(elemento)` | Dos clics y evento `dblclick` |
| `contextClick(elemento)` | Clic derecho y evento `contextmenu` |
| `dragAndDrop(origen, destino)` | Arrastra y suelta |
| `clickAndHold(elemento)` | Mantiene presionado |
| `release()` | Suelta el botón |
| `keyDown(Keys.CONTROL)` / `keyUp(...)` | Mantiene y libera una tecla modificadora |
| `sendKeys(...)` | Escribe en el elemento activo |

### Hover

```java
WebElement zona = driver.findElement(By.id("zona-hover"));
WebElement texto = driver.findElement(By.id("texto-hover"));
assertFalse(texto.isDisplayed());

new Actions(driver).moveToElement(zona).perform();
assertTrue(texto.isDisplayed());
```

El CSS `#zona-hover:hover + #texto-hover { display: block; }` hace que el texto aparezca solo cuando el puntero está encima. Selenium reproduce el movimiento real del puntero, por lo que el estado `:hover` se activa.

### Arrastrar y soltar

```java
new Actions(driver).dragAndDrop(caja, zona).perform();
```

En el laboratorio el arrastre se implementa con eventos de mouse (`mousedown`, `mouseup`) y no con la API HTML5 de *drag and drop*, porque esta última no siempre responde a los eventos sintéticos de WebDriver. Esta decisión hace la prueba estable en Chrome headless.

## 3. Teclado

### Teclas especiales

```java
campo.sendKeys("Biblioteca");
campo.sendKeys(Keys.ENTER);
```

`Keys` incluye `ENTER`, `TAB`, `ESCAPE`, `BACK_SPACE`, `ARROW_DOWN`, `F1`… y modificadores como `CONTROL`, `SHIFT`, `ALT`.

### Combinaciones

```java
new Actions(driver)
        .click(campo)
        .keyDown(Keys.CONTROL)
        .sendKeys("a")
        .keyUp(Keys.CONTROL)
        .sendKeys("reemplazo")
        .perform();
```

La secuencia selecciona todo el contenido y lo reemplaza. Es equivalente a la interacción manual del usuario.

## 4. Alertas nativas

Una alerta del navegador **no es un elemento del DOM**: se maneja con `switchTo().alert()`.

```java
driver.findElement(By.id("btn-alerta")).click();
Alert alerta = new WebDriverWait(driver, Duration.ofSeconds(10))
        .until(ExpectedConditions.alertIsPresent());

assertEquals("Bienvenido al laboratorio Biblio", alerta.getText());
alerta.accept();
```

| Método | Efecto |
|---|---|
| `getText()` | Texto del cuadro |
| `accept()` | Aceptar (OK) |
| `dismiss()` | Cancelar |
| `sendKeys(...)` | Escribir en un `prompt` |

Mientras hay una alerta abierta, el resto de comandos de WebDriver quedan bloqueados; siempre debe aceptarse o descartarse antes de continuar.

## 5. Ventanas y pestañas

Cada ventana tiene un **handle** (identificador). `getWindowHandle()` devuelve el actual y `getWindowHandles()` el conjunto de todas.

```java
String original = driver.getWindowHandle();
driver.findElement(By.id("btn-ventana")).click();
espera.until(ExpectedConditions.numberOfWindowsToBe(2));

for (String handle : driver.getWindowHandles()) {
    if (!handle.equals(original)) {
        driver.switchTo().window(handle);
        break;
    }
}
// ... validar la ventana secundaria
driver.close();
driver.switchTo().window(original);
```

`driver.close()` cierra la ventana activa; `driver.quit()` cierra el navegador completo y finaliza la sesión.

## 6. Iframes

Un iframe es un documento HTML dentro de otro. Antes de localizar elementos internos hay que cambiar el contexto:

```java
espera.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt("marco-demo"));
driver.findElement(By.id("campo-iframe")).sendKeys("Ana");
driver.findElement(By.id("btn-iframe")).click();
assertEquals("Hola, Ana", driver.findElement(By.id("resultado-iframe")).getText());
driver.switchTo().defaultContent();
```

| Método | Efecto |
|---|---|
| `switchTo().frame(indice)` | Entra al iframe por posición |
| `switchTo().frame(nombreOId)` | Entra por `name` o `id` |
| `switchTo().frame(WebElement)` | Entra con el elemento `iframe` |
| `switchTo().parentFrame()` | Sube un nivel |
| `switchTo().defaultContent()` | Vuelve al documento principal |

## 7. JavascriptExecutor

Permite ejecutar JavaScript en el contexto de la página:

```java
JavascriptExecutor js = (JavascriptExecutor) driver;

String titulo = (String) js.executeScript("return document.title;");
js.executeScript("arguments[0].scrollIntoView({block: 'center'});", elemento);
js.executeScript("document.getElementById('campo-enter').value = 'valor js';");
```

Usos habituales: hacer scroll hasta un elemento fuera de la vista, leer propiedades que la API no expone, esperar condiciones personalizadas o preparar datos de prueba. **No conviene abusar**: si una interacción puede hacerse con `Actions` o `WebElement`, esa es la opción preferida porque reproduce mejor al usuario real.

## 8. Buenas prácticas

- Esperar a que el elemento sea visible o interactuable antes de actuar.
- Cerrar alertas y volver al contexto correcto (`defaultContent`) después de un iframe.
- Guardar el handle original antes de abrir ventanas nuevas.
- Cerrar ventanas secundarias en `finally` o al final de la prueba para no dejar procesos abiertos.
- Preferir interacciones reales (`Actions`, `sendKeys`) sobre JavaScript, salvo que este sea necesario.
- No encadenar acciones sobre elementos que pueden quedar obsoletos: volver a localizar si el DOM cambia.
- Evitar `Thread.sleep`; usar esperas explícitas (semana 12).

## 9. Resultados y aprendizajes

- 10 pruebas nuevas, todas correctas en Chrome headless.
- El hover por CSS se activa con `moveToElement`, sin necesidad de JavaScript.
- El arrastre con eventos de mouse es más estable en headless que HTML5 *drag and drop*.
- `Ctrl+A` + escritura funciona con `keyDown`/`keyUp` de `Actions`.
- Las alertas, ventanas e iframes requieren cambiar de contexto y restaurarlo al finalizar.

## 10. Solución de problemas

| Síntoma | Causa probable | Solución |
|---|---|---|
| `NoAlertPresentException` | La alerta no se abrió o ya se cerró | Esperar `alertIsPresent()` antes de acceder |
| `NoSuchWindowException` | El handle usado ya no existe | Volver a leer `getWindowHandles()` y cambiar |
| `NoSuchFrameException` | El iframe no cargó o el nombre cambió | Esperar `frameToBeAvailableAndSwitchToIt` |
| La prueba de hover no ve el texto | El puntero se movió antes de la aserción | Ejecutar `moveToElement` y verificar inmediatamente |
| El arrastre no mueve la caja | Se usó HTML5 drag con eventos sintéticos | Implementar el arrastre con eventos de mouse |
| `ElementNotInteractableException` | El elemento está fuera de la vista u oculto | Hacer scroll, esperar visibilidad |
