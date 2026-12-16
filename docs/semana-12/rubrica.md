# Rúbrica — Semana 12: sincronización y esperas

Niveles: **Logrado (3)**, **En proceso (2)**, **Inicio (1)**.

| N.º | Criterio | Logrado (3) | En proceso (2) | Inicio (1) | Evidencia | Autoevaluación |
|---|---|---|---|---|---|---|
| 1 | Comprende el problema de sincronización | Explica por qué fallan las pruebas sin esperas y lo demuestra | Menciona el problema sin demostrarlo | No lo identifica | Documento y CP-S12-01 | Logrado |
| 2 | Usa espera implícita | Configura, mide y explica su alcance y limitaciones | La configura sin analizar su efecto | No la usa | CP-S12-01 | Logrado |
| 3 | Usa espera explícita | Aplica condiciones de visibilidad, texto, clicabilidad e invisibilidad | Usa solo visibilidad | No distingue condiciones | CP-S12-02 a CP-S12-05, CP-S12-07 | Logrado |
| 4 | Usa espera fluida | Configura sondeo e ignora excepciones con `FluentWait` | La usa con valores por defecto | No la conoce | CP-S12-06 | Logrado |
| 5 | Maneja el timeout | Comprueba `TimeoutException` y ajusta timeouts con criterio | Aumenta el timeout sin analizar | No maneja el agotamiento | CP-S12-08, CP-S12-09 | Logrado |
| 6 | Evita antipatrones | No usa `Thread.sleep` y evita mezclar esperas | Usa `Thread.sleep` ocasionalmente | Depende de pausas fijas | Revisión de `EsperasTest` | Logrado |
| 7 | Documenta y ejecuta | Suite en verde y matriz de esperas completa | Ejecuta con fallos aislados | No documenta | 87 pruebas, `docs/semana-12/` | Logrado |

## Sustento

- **Criterio 1:** el panel diferido se crea a los 2 s; buscarlo sin espera fallaría y las pruebas demuestran la espera efectiva.
- **Criterio 2:** CP-S12-01 mide al menos 1.5 s de espera implícita real.
- **Criterio 3:** se usan cinco condiciones explícitas distintas, incluida una combinación con `and`.
- **Criterio 4:** `FluentWait` sondea cada 200 ms hasta que el contador vale `3`.
- **Criterio 5:** la prueba negativa captura `TimeoutException` en 1 s; la configuración lee y cambia timeouts.
- **Criterio 6:** no se usa `Thread.sleep` en ninguna prueba; las duraciones provienen de la interfaz.
- **Criterio 7:** `mvnw test` reporta **87 pruebas, 0 fallos**.
