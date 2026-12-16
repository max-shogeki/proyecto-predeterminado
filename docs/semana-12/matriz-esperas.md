# Matriz de esperas — Semana 12

| Componente | Acción | Duración / condición | Tipo de espera | Condición usada | Prueba |
|---|---|---|---|---|---|
| `#btn-diferido` → `#panel-diferido` | Clic en «Cargar panel» | Panel creado a los 2 s | Implícita (5 s) | `findElement(By.id("panel-diferido"))` | CP-S12-01 |
| `#btn-diferido` → `#panel-diferido` | Clic en «Cargar panel» | Visible a los 2 s | Explícita (10 s) | `visibilityOfElementLocated` | CP-S12-02 |
| `#btn-progreso` → `#estado-progreso` | Clic en «Iniciar proceso» | «Procesando…» → «Completado» a los 2.5 s | Explícita (10 s) | `textToBe` | CP-S12-03 |
| `#btn-habilitar` → `#btn-tardio` | Clic en «Habilitar acción» | Se habilita a los 1.5 s | Explícita (10 s) | `elementToBeClickable` | CP-S12-04 |
| `#btn-temporal` → `#mensaje-temporal` | Clic en «Mostrar mensaje» | Visible y luego oculto a los 1.5 s | Explícita (10 s) | `visibilityOf`, `invisibilityOf` | CP-S12-05 |
| `#btn-contador` → `#contador-espera` | Clic en «Iniciar contador» | 0 → 3 en pasos de 600 ms | Fluida (10 s, sondeo 200 ms) | Función personalizada | CP-S12-06 |
| `#btn-diferido` → `#panel-diferido` | Clic en «Cargar panel» | Visible y con texto a los 2 s | Explícita (10 s) | `and(visibility, textToBe)` | CP-S12-07 |
| `#elemento-que-no-existe` | Búsqueda directa | Nunca aparece | Explícita (1 s) | `visibilityOfElementLocated` → `TimeoutException` | CP-S12-08 |
| Driver | Lectura y cambio de timeouts | 30 s / 20 s / 0 s → 3 s | Configuración | `getPageLoadTimeout`, `getScriptTimeout`, `getImplicitWaitTimeout` | CP-S12-09 |

## Valores de referencia

| Parámetro | Valor |
|---|---|
| Carga del panel diferido | 2000 ms |
| Cambio de estado del proceso | 2500 ms |
| Habilitación del botón tardío | 1500 ms |
| Desaparición del mensaje temporal | 1500 ms |
| Intervalo del contador | 600 ms |
| Sondeo de `FluentWait` | 200 ms |
| Timeout de las esperas explícitas | 10 s |
| Timeout de la prueba negativa | 1 s |
| `pageLoadTimeout` del driver | 30 s |
| `scriptTimeout` del driver | 20 s |

## Criterios de elección

| Situación | Espera recomendada |
|---|---|
| El elemento se crea dinámicamente y solo interesa su existencia | Explícita con `presenceOfElementLocated` |
| El elemento debe ser visible antes de leer su texto | Explícita con `visibilityOfElementLocated` |
| Se va a hacer clic en un control que se habilita después | Explícita con `elementToBeClickable` |
| Se espera un valor de negocio (texto, atributo, fila) | Explícita con `textToBe`, `textContains` o `numberOfElementsToBe` |
| Se espera la desaparición de un mensaje | Explícita con `invisibilityOf` |
| Se requiere un sondeo distinto de 500 ms o ignorar excepciones | `FluentWait` |
| Nunca se debe usar | `Thread.sleep` |
