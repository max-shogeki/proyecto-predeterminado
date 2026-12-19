# Fundamentos y diseño de pruebas automatizadas

## 1. Proceso de prueba

1. **Planificación:** identificar qué se va a probar y con qué criterios de aceptación.
2. **Análisis y diseño:** derivar casos de prueba a partir de los requisitos (particiones equivalentes, valores límite, tabla de decisión, camino básico).
3. **Implementación:** convertir los casos en scripts automatizados con la herramienta adecuada.
4. **Ejecución:** correr las pruebas y registrar resultados.
5. **Evaluación y reporte:** comparar resultados esperados y obtenidos, reportar defectos y medir cobertura.

## 2. Requisitos y reglas de negocio de Biblio

| Código | Requisito / regla |
|---|---|
| RF-01 | El sistema debe listar los libros disponibles en la biblioteca. |
| RF-02 | El sistema debe permitir consultar un libro por su identificador. |
| RF-03 | Un préstamo se autoriza solo si existe stock disponible (`stock > 0`). |
| RF-04 | Un préstamo se autoriza solo si el estudiante existe y está activo. |
| RF-05 | Un préstamo se autoriza solo si el estudiante tiene menos de 3 préstamos activos. |

## 3. Técnicas de diseño de caja negra

### 3.1 Particiones equivalentes

| Variable | Clase válida | Clases inválidas |
|---|---|---|
| `stock` | `stock >= 1` (hay ejemplares) | `stock <= 0` (sin stock) |
| `lectorActivo` | `true` (activo) | `false` (inactivo) |
| `prestamosActivos` | `0 <= prestamosActivos <= 2` | `prestamosActivos >= 3` (límite alcanzado) |
| `idEstudiante` | ID existente (1, 2, 3) | ID inexistente (p. ej. 99) |

### 3.2 Análisis de valores límite

| Condición | Valor límite inferior | Valor nominal | Valor límite superior |
|---|---|---|---|
| `stock <= 0` | 0, -1 | 1, 5 | — |
| `prestamosActivos >= 3` | — | 0, 1 | 2, 3, 4 |

### 3.3 Tabla de decisión de `puedePrestar(stock, lectorActivo, prestamosActivos)`

| Regla | stock > 0 | lectorActivo = true | prestamosActivos < 3 | Resultado |
|---|---|---|---|---|
| R1 | No | — | — | `false` |
| R2 | Sí | No | — | `false` |
| R3 | Sí | Sí | No | `false` |
| R4 | Sí | Sí | Sí | `true` |

## 4. Casos de prueba de `PrestamoService.puedePrestar`

| Caso | stock | lectorActivo | prestamosActivos | Resultado esperado | Regla y técnica |
|---|---|---|---|---|---|
| CP01 | 0 | true | 0 | `false` | R1 / valor límite (sin stock) |
| CP02 | 1 | false | 0 | `false` | R2 (lector inactivo) |
| CP03 | 1 | true | 3 | `false` | R3 / valor límite (tres préstamos) |
| CP04 | 1 | true | 0 | `true` | R4 (cumple todas las condiciones) |
| CP05 | 1 | true | 2 | `true` | R4 / valor límite superior permitido |
| CP06 | 5 | true | 1 | `true` | R4 / valor nominal |
| CP07 | -1 | true | 0 | `false` | R1 / valor inválido (junto con `1, true, 4` → R3) |
| CP08 | 0, -1, 1, 5 | true / false | 0, 1, 2, 3, 4 | según tabla de decisión | R1–R4 / tabla parametrizada (10 combinaciones) |

> Los casos CP01–CP05 coinciden con los `CP01` a `CP05` de la clase `PrestamoServiceTest` del archivo original y se implementan en la semana 3. En la semana 4 se completan con CP06–CP08 (caso nominal, condiciones inválidas con `assertAll` y la tabla de decisión parametrizada con `@CsvSource`).

## 5. Casos de prueba de `PrestamoService.evaluarPrestamoPorId`

| Caso | idEstudiante | stock | prestamosActivos | Resultado esperado | Regla |
|---|---|---|---|---|---|
| CP09 | 1 (Juan, activo) | 2 | 1 | `true` | RF-03, RF-04, RF-05 |
| CP10 | 2 (María, inactiva) | 1 | 0 | `false` | RF-04 |
| CP11 | 3 (Carlos, activo) | 0 | 0 | `false` | RF-03 |
| CP12 | 3 (Carlos, activo) | 1 | 3 | `false` | RF-05 |
| CP13 | 99 (no existe) | 1 | 0 | `false` | RF-04 |

## 6. Casos de prueba de la API REST

| Caso | Método y ruta | Entrada | Esperado |
|---|---|---|---|
| API-01 | `GET /libros` | — | `200 OK`, arreglo JSON con 3 libros |
| API-02 | `GET /libros/2` | id = 2 | `200 OK`, `titulo = "Spring Boot básico"` |
| API-03 | `GET /libros/99` | id inexistente | `200 OK`, cuerpo vacío (comportamiento actual) |
| API-04 | `GET /libros/abc` | id no numérico | `400 Bad Request` |
| API-05 | `GET /api/prestamos/evaluar` | `idEstudiante=1&stock=2&prestamosActivos=1` | `200 OK`, `"✅ Préstamo AUTORIZADO"` |
| API-06 | `GET /api/prestamos/evaluar` | `idEstudiante=1&stock=0&prestamosActivos=0` | `400 Bad Request`, `"❌ Préstamo DENEGADO"` |
| API-07 | `GET /api/prestamos/evaluar` | `idEstudiante=2&stock=1&prestamosActivos=0` | `400 Bad Request`, `"❌ Préstamo DENEGADO"` |
| API-08 | `GET /api/prestamos/evaluar` | `idEstudiante=99&stock=1&prestamosActivos=0` | `400 Bad Request`, `"❌ Préstamo DENEGADO"` |
| API-09 | `GET /api/prestamos/evaluar` | `idEstudiante=1&stock=1&prestamosActivos=3` | `400 Bad Request`, `"❌ Préstamo DENEGADO"` |
| API-10 | `GET /api/prestamos/evaluar` | sin parámetro `stock` | `400 Bad Request` |

> Observación registrada en el diseño: para `GET /libros/99` la aplicación devuelve `200 OK` con cuerpo vacío en lugar de `404 Not Found`. Se documenta como mejora futura; las pruebas automatizadas verifican el comportamiento actual para no romper la línea base.

## 7. Criterios de aceptación del diseño

- Todo requisito tiene al menos un caso de prueba asociado.
- Cada caso indica precondiciones, entrada, resultado esperado y técnica utilizada.
- Los casos son reproducibles e independientes del orden de ejecución.
