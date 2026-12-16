# Rúbrica — Semana 13: manejo de excepciones

Niveles: **Logrado (3)**, **En proceso (2)**, **Inicio (1)**.

| N.º | Criterio | Logrado (3) | En proceso (2) | Inicio (1) | Evidencia | Autoevaluación |
|---|---|---|---|---|---|---|
| 1 | Identifica excepciones | Reconoce y reproduce las excepciones más frecuentes de Selenium | Reconoce solo dos o tres | No distingue tipos de excepción | CP-S13-01 a CP-S13-08 | Logrado |
| 2 | Maneja `NoSuchElementException` | Captura, explica y aplica una recuperación | Captura sin recuperar | Deja que la prueba falle sin diagnóstico | CP-S13-01, CP-S13-09 | Logrado |
| 3 | Maneja `TimeoutException` | Comprueba el agotamiento y revisa la condición | Aumenta el timeout sin analizar | No lo maneja | CP-S13-02 | Logrado |
| 4 | Maneja elementos no interactuables | Distingue oculto, deshabilitado y cubierto | Solo prueba un caso | No comprende la causa | CP-S13-03, CP-S13-04, CP-S13-10 | Logrado |
| 5 | Maneja referencias obsoletas | Detecta `StaleElementReferenceException` y vuelve a localizar | Detecta pero no recupera | Reutiliza referencias inválidas | CP-S13-05 | Logrado |
| 6 | Maneja contextos | Controla alertas, ventanas e iframes con sus excepciones | Maneja uno o dos contextos | No cambia de contexto | CP-S13-07, CP-S13-08 | Logrado |
| 7 | Evita antipatrones | No usa `catch` vacío ni `Thread.sleep`; falla con contexto | Captura genérica ocasional | Silencia todos los errores | Revisión de `ExcepcionesTest` | Logrado |
| 8 | Documenta y ejecuta | Suite en verde y matriz de excepciones completa | Ejecuta con fallos aislados | No documenta | 97 pruebas, `docs/semana-13/` | Logrado |

## Sustento

- **Criterio 1:** diez pruebas reproducen excepciones de localización, espera, interacción, DOM, selector y contexto.
- **Criterio 2:** CP-S13-01 verifica el mensaje; CP-S13-09 se recupera esperando el panel.
- **Criterio 3:** CP-S13-02 confirma `TimeoutException` con un timeout de 1 s.
- **Criterio 4:** se cubren dos elementos ocultos y se documenta el caso de botones deshabilitados.
- **Criterio 5:** el panel se elimina del DOM y la referencia anterior queda obsoleta.
- **Criterio 6:** se comprueban `NoAlertPresentException` y `NoSuchFrameException`.
- **Criterio 7:** las capturas son específicas; no hay `catch (Exception)` vacío ni pausas fijas.
- **Criterio 8:** `mvnw test` reporta **97 pruebas, 0 fallos**.
