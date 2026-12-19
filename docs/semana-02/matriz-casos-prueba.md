# Matriz de casos de prueba — Semana 2

Trazabilidad entre los requisitos de Biblio, las técnicas de diseño de caja negra aplicadas y los casos definidos en [Fundamentos y diseño de pruebas](fundamentos-diseno-pruebas.md).

## 1. Requisitos → casos de prueba

| Requisito | Regla de negocio | Casos que lo verifican | Técnica de diseño |
|---|---|---|---|
| RF-01 | Listar los libros disponibles | API-01, API-03 | Partición válida / observación de línea base |
| RF-02 | Consultar un libro por identificador | API-02, API-03, API-04 | Particiones válidas e inválidas |
| RF-03 | Autorizar préstamo solo si `stock > 0` | CP01, CP06, CP07, CP08, CP11, API-06 | Valores límite y tabla de decisión (R1) |
| RF-04 | Autorizar solo si el estudiante existe y está activo | CP02, CP08, CP10, CP13, API-07, API-08 | Tabla de decisión (R2) y partición inválida |
| RF-05 | Autorizar solo si tiene menos de 3 préstamos activos | CP03, CP04, CP05, CP08, CP12, API-09 | Valores límite y tabla de decisión (R3–R4) |

## 2. Cobertura de la tabla de decisión

| Regla | Condiciones | Caso representante | Caso frontera |
|---|---|---|---|
| R1 | `stock <= 0` | CP01 `(0, true, 0)` | CP07 `(-1, true, 0)` |
| R2 | `stock > 0` y lector inactivo | CP02 `(1, false, 0)` | CP08 (combinaciones) |
| R3 | stock y lector OK, `prestamosActivos >= 3` | CP03 `(1, true, 3)` | CP07 `(1, true, 4)` |
| R4 | todas las condiciones se cumplen | CP04 `(1, true, 0)` | CP05 `(1, true, 2)` · CP06 `(5, true, 1)` |

## 3. Cobertura de la API REST

| Método y ruta | Casos | Resultado esperado |
|---|---|---|
| `GET /libros` | API-01 | `200 OK` con los 3 libros semilla |
| `GET /libros/{id}` | API-02, API-03, API-04 | `200` con libro, `200` vacío para id inexistente, `400` para id no numérico |
| `GET /api/prestamos/evaluar` | API-05 … API-10 | `200` si se autoriza; `400` si se deniega o falta un parámetro |

## 4. Trazabilidad hacia la implementación

| Semana | Evidencia | Casos que implementa |
|---|---|---|
| 3 | `PrestamoServiceTest` + JaCoCo | CP01–CP05 (caja blanca) |
| 4 | `PrestamoServiceTest`, `LibroServiceTest`, `BiblioApplicationTests` | CP06–CP13 y RF-01/RF-02 |
| 5 | Colección Postman | API-01–API-10 |
| 6 | Newman con CSV | Repetición automatizada de API-05 y API-06 con datos externos |

## 5. Criterios de aceptación verificados en el diseño

- Cada requisito tiene al menos un caso de prueba asociado.
- Cada regla de la tabla de decisión tiene un caso representante y al menos un valor límite.
- Los casos inválidos (`stock` negativo, id inexistente, id no numérico) están cubiertos.
- El hallazgo de `GET /libros/99` se documenta como línea base y no se oculta.
