# Semana 12 — Sincronización y esperas en Selenium WebDriver

| Elemento | Detalle |
|---|---|
| Tema | Esperas implícitas, esperas explícitas y esperas fluidas |
| Indicador de logro | Implementa el manejo de esperas en Selenium WebDriver para asegurar el correcto funcionamiento de los scripts |
| Instrumento | Rúbrica |

## Evidencias

1. **Bloque «Sincronización y esperas»** en [`laboratorio.html`](../../src/main/resources/static/laboratorio.html) con cinco operaciones asíncronas de duración conocida: carga diferida (2 s), cambio de estado (2.5 s), habilitación de botón (1.5 s), mensaje temporal (1.5 s) y contador progresivo (3 pasos de 600 ms).
2. **Lógica asíncrona** en [`js/laboratorio.js`](../../src/main/resources/static/js/laboratorio.js).
3. **`EsperasTest`** (`src/test/java/.../selenium/EsperasTest.java`): 9 pruebas de espera implícita, explícita y fluida.
4. [Guía de sincronización y esperas](esperas-sincronizacion.md).
5. [Matriz de esperas](matriz-esperas.md) y [rúbrica](rubrica.md).
6. Capa de interfaz 12 registrada en [evolución de capas](../interfaz/capas.md): alertas semánticas, estado vacío y elevación de tarjetas de espera.

## Tipos de espera cubiertos

| Tipo | API | Configuración | Caso |
|---|---|---|---|
| Implícita | `driver.manage().timeouts().implicitlyWait` | 5 s para el `findElement` del panel | CP-S12-01 |
| Explícita | `WebDriverWait` + `visibilityOfElementLocated` | Hasta 10 s | CP-S12-02 |
| Explícita | `expectedConditions.textToBe` | Hasta 10 s | CP-S12-03 |
| Explícita | `elementToBeClickable` | Hasta 10 s | CP-S12-04 |
| Explícita | `invisibilityOf` | Hasta 10 s | CP-S12-05 |
| Fluida | `FluentWait` con sondeo de 200 ms | Hasta 10 s | CP-S12-06 |
| Combinada | `ExpectedConditions.and` | Hasta 10 s | CP-S12-07 |
| Negativa | `TimeoutException` | 1 s | CP-S12-08 |
| Configuración | `getPageLoadTimeout`, `getScriptTimeout`, `getImplicitWaitTimeout` | 30 s / 20 s / 0 s | CP-S12-09 |

## Casos de prueba

| Caso | Escenario | Verificación |
|---|---|---|
| CP-S12-01 | Elemento creado a los 2 s | La espera implícita aguarda al menos 1.5 s y el panel aparece |
| CP-S12-02 | Panel visible | `visibilityOfElementLocated` devuelve el panel con el texto esperado |
| CP-S12-03 | Estado «Procesando» → «Completado» | `textToBe` espera el cambio y la clase pasa a `disponible` |
| CP-S12-04 | Botón habilitado a los 1.5 s | `elementToBeClickable` permite el clic y se registra la acción |
| CP-S12-05 | Mensaje temporal | Se espera su aparición y luego su desaparición |
| CP-S12-06 | Contador hasta 3 | `FluentWait` sondea cada 200 ms y obtiene `3` |
| CP-S12-07 | Visibilidad + texto | `ExpectedConditions.and` exige ambas condiciones |
| CP-S12-08 | Elemento inexistente | `TimeoutException` después de 1 s |
| CP-S12-09 | Tiempos del driver | Se leen 30 s de carga, 20 s de script y 0 s implícitos; se configura 3 s |

## Resultados verificados

```text
Tests run: 87, Failures: 0, Errors: 0, Skipped: 0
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
| **Total** | **87** | **0 fallos** |

## Cómo ejecutar

```bash
./mvnw test -Dtest=EsperasTest     # solo esperas
./mvnw test                        # suite completa
```

La suite completa tarda alrededor de 2 minutos y medio porque las pruebas de esperas respetan las duraciones reales de la interfaz (no se reduce el tiempo con `Thread.sleep`).
