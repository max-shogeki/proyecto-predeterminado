# Semana 10 — Interacciones con elementos del DOM

| Elemento | Detalle |
|---|---|
| Tema | Interacción con elementos del DOM; iteraciones con elementos web mediante Selenium WebDriver |
| Indicador de logro | Implementa iteraciones e interacciones con elementos web |
| Instrumento | Rúbrica |

## Evidencias

1. **Laboratorio de interacciones** [`src/main/resources/static/laboratorio.html`](../../src/main/resources/static/laboratorio.html): página de apoyo con ocho bloques interactivos (hover, doble clic, clic derecho, teclado, arrastrar y soltar, alerta, ventana e iframe).
2. **Lógica del laboratorio** [`js/laboratorio.js`](../../src/main/resources/static/js/laboratorio.js) y estilos en `css/styles.css`.
3. **Página interna del iframe** [`iframe-demo.html`](../../src/main/resources/static/iframe-demo.html) y **ventana secundaria** [`ayuda-ventana.html`](../../src/main/resources/static/ayuda-ventana.html).
4. **`InteraccionesTest`** (`src/test/java/.../selenium/InteraccionesTest.java`): 10 pruebas con `Actions`, `Keys`, `Alert`, ventanas, iframes y `JavascriptExecutor`.
5. [Guía de interacciones con el DOM](interacciones-dom.md).
6. [Matriz de interacciones](matriz-interacciones.md) y [rúbrica](rubrica.md).
7. Capa de interfaz 10 registrada en [evolución de capas](../interfaz/capas.md): botones y campos de formulario con radios, bordes y espaciado consistentes.

## Interacciones implementadas

| Interacción | API de Selenium | Elemento | Prueba |
|---|---|---|---|
| Hover | `Actions.moveToElement` | `#zona-hover` | CP-S10-01 |
| Doble clic | `Actions.doubleClick` | `#btn-doble-clic` | CP-S10-02 |
| Clic derecho | `Actions.contextClick` | `#area-contexto` | CP-S10-03 |
| Arrastrar y soltar | `Actions.dragAndDrop` | `#caja-arrastrable` → `#zona-soltar` | CP-S10-04 |
| Teclado | `sendKeys(Keys.ENTER)` | `#campo-enter` | CP-S10-05 |
| Alerta nativa | `switchTo().alert()` | `#btn-alerta` | CP-S10-06 |
| Ventana nueva | `getWindowHandles` / `switchTo().window` | `#btn-ventana` | CP-S10-07 |
| Iframe | `frameToBeAvailableAndSwitchToIt` | `#marco-demo` | CP-S10-08 |
| JavaScript | `JavascriptExecutor` | título, scroll y campos | CP-S10-09 |
| Teclas modificadoras | `keyDown(Keys.CONTROL)` | `#campo-enter` | CP-S10-10 |

## Casos de prueba

| Caso | Escenario | Verificación |
|---|---|---|
| CP-S10-01 | Pasar el mouse sobre una caja | El texto oculto se hace visible y muestra el mensaje esperado |
| CP-S10-02 | Clic simple y doble clic | El clic simple no altera el contador; dos dobles clics lo llevan a 2 |
| CP-S10-03 | Clic derecho | El mensaje cambia y acumula el número de eventos |
| CP-S10-04 | Arrastrar la caja a la zona | La caja queda dentro de la zona y se muestra el mensaje de éxito |
| CP-S10-05 | Escribir y pulsar Enter | El resultado muestra `Enviado: Biblioteca` |
| CP-S10-06 | Abrir una alerta | Se lee el texto, se acepta y se vuelve a la página |
| CP-S10-07 | Abrir una ventana secundaria | Se cambia de ventana, se valida el título y se regresa a la original |
| CP-S10-08 | Interactuar dentro de un iframe | Se saluda al lector y se vuelve al documento principal |
| CP-S10-09 | Ejecutar JavaScript | Se lee el título, se hace scroll y se escribe un valor en el DOM |
| CP-S10-10 | Ctrl+A y reemplazo | El texto anterior se selecciona y se reemplaza por `reemplazo` |

## Resultados verificados

```text
Tests run: 66, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

| Grupo | Pruebas | Resultado |
|---|---|---|
| Semanas 3–4 (unitarias) | 32 | Correctas |
| Semana 8 (WebDriver) | 5 | Correctas |
| Semana 9 (localizadores y elementos) | 19 | Correctas |
| Semana 10 (interacciones DOM) | 10 | Correctas |
| **Total** | **66** | **0 fallos** |

## Cómo ejecutar

```bash
./mvnw test -Dtest=InteraccionesTest     # solo interacciones
./mvnw test                              # suite completa
```

Para probar manualmente: `./mvnw spring-boot:run` y abrir `http://localhost:8080/laboratorio.html`.
