# Matriz de interacciones — Laboratorio Biblio

| Bloque | Elemento | Evento / API | Resultado observable | Prueba |
|---|---|---|---|---|
| Hover | `#zona-hover` | `mouseover` / `Actions.moveToElement` | `#texto-hover` pasa de oculto a visible | CP-S10-01 |
| Doble clic | `#btn-doble-clic` | `dblclick` / `Actions.doubleClick` | `#contador-doble-clic` incrementa | CP-S10-02 |
| Clic derecho | `#area-contexto` | `contextmenu` / `Actions.contextClick` | `#mensaje-contexto` muestra el conteo | CP-S10-03 |
| Arrastrar y soltar | `#caja-arrastrable` → `#zona-soltar` | `mousedown` + `mouseup` / `Actions.dragAndDrop` | La caja se mueve y aparece el mensaje de éxito | CP-S10-04 |
| Teclado | `#campo-enter` | `keydown` Enter / `sendKeys(Keys.ENTER)` | `#resultado-enter` muestra el texto enviado | CP-S10-05 |
| Alerta | `#btn-alerta` | `window.alert` / `switchTo().alert()` | Alerta con el texto y cierre con `accept()` | CP-S10-06 |
| Ventana nueva | `#btn-ventana` | `window.open` / `switchTo().window` | Segunda ventana con título `Ayuda — Biblio` | CP-S10-07 |
| Iframe | `#marco-demo` | `iframe` / `switchTo().frame` | Saludo dentro del marco y retorno al documento | CP-S10-08 |
| JavaScript | título, `#marco-demo`, `#campo-enter` | `JavascriptExecutor` | Título, scroll y valor escritos desde JS | CP-S10-09 |
| Teclas modificadoras | `#campo-enter` | `keyDown/keyUp` + Ctrl+A | Texto reemplazado y enviado con Enter | CP-S10-10 |

## Estados esperados

| Elemento | Estado inicial | Estado final |
|---|---|---|
| `#texto-hover` | Oculto (`display: none`) | Visible al hacer hover |
| `#contador-doble-clic` | `0` | `2` tras dos dobles clics |
| `#mensaje-contexto` | `Sin interacción` | `Clic derecho detectado (2)` |
| `#caja-arrastrable` | Dentro de `.lab-arrastre` | Dentro de `#zona-soltar` |
| `#resultado-enter` | `Sin enviar` | `Enviado: reemplazo` |
| `#resultado-iframe` | Oculto | `Hola, Ana` |
| Alerta | Ausente | Presente y luego aceptada |
| Ventanas | 1 | 2 y luego 1 |

## Datos y contexto

| Dato | Valor |
|---|---|
| URL del laboratorio | `http://localhost:{puerto}/laboratorio.html` |
| URL del iframe | `http://localhost:{puerto}/iframe-demo.html` |
| URL de la ventana | `http://localhost:{puerto}/ayuda-ventana.html` |
| Texto de la alerta | `Bienvenido al laboratorio Biblio` |
| Texto enviado por teclado | `Biblioteca` y `reemplazo` |
| Nombre del lector en el iframe | `Ana` |
