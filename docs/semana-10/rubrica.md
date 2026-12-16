# Rúbrica — Semana 10: interacciones con el DOM

Niveles: **Logrado (3)**, **En proceso (2)**, **Inicio (1)**.

| N.º | Criterio | Logrado (3) | En proceso (2) | Inicio (1) | Evidencia | Autoevaluación |
|---|---|---|---|---|---|---|
| 1 | Interactúa con el mouse | Usa hover, clic simple, doble clic y clic derecho con `Actions` y verifica cada efecto | Usa solo clic simple | No logra simular eventos de mouse | CP-S10-01 a CP-S10-03 | Logrado |
| 2 | Arrastra y suelta elementos | Completa el arrastre, valida el nuevo contenedor y el mensaje | Arrastra sin validar el destino | No completa la acción | CP-S10-04 | Logrado |
| 3 | Usa el teclado | Envía teclas especiales y combinaciones con modificadores | Envía solo texto | No usa `Keys` | CP-S10-05, CP-S10-10 | Logrado |
| 4 | Maneja alertas nativas | Espera, lee, acepta y verifica el cierre | Acepta sin validar el texto | No cambia al contexto de alerta | CP-S10-06 | Logrado |
| 5 | Cambia de contexto | Opera ventanas e iframes y regresa al contexto original | Cambia de contexto sin volver | No logra operar fuera del documento principal | CP-S10-07, CP-S10-08 | Logrado |
| 6 | Usa JavaScript con criterio | Ejecuta scroll, lectura y escritura, justificando su uso | Usa JavaScript para todo, incluso lo que permite la API | No comprende `JavascriptExecutor` | CP-S10-09 | Logrado |
| 7 | Documenta y ejecuta | Suite en verde y matriz de interacciones completa | Ejecuta con fallos aislados | No documenta | 66 pruebas, `docs/semana-10/` | Logrado |

## Sustento

- **Criterio 1:** las pruebas 01–03 validan hover, doble clic y menú contextual con cambios observables en el DOM.
- **Criterio 2:** la caja se mueve realmente al contenedor destino (`findElements` dentro de `#zona-soltar`).
- **Criterio 3:** se usan `Keys.ENTER`, `Keys.CONTROL` y `keyDown`/`keyUp`.
- **Criterio 4:** se espera `alertIsPresent()`, se compara el texto y se confirma que la alerta desaparece.
- **Criterio 5:** se guarda el handle original, se valida el título de la ventana secundaria y se vuelve; el iframe se abandona con `defaultContent()`.
- **Criterio 6:** JavaScript se usa solo para scroll, lectura de título y escritura directa, casos donde aporta valor.
- **Criterio 7:** `mvnw test` reporta **66 pruebas, 0 fallos**.
