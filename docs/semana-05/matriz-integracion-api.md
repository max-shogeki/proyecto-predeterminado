# Matriz de pruebas de integración — Semana 5

Trazabilidad de las 16 peticiones de `postman/Biblio-TAPF.postman_collection.json` hacia el contrato HTTP de Biblio y la API pública de práctica.

## 1. API Biblio — Libros

| Caso | Petición | Entrada | Esperado | Aserciones del script | Requisito |
|---|---|---|---|---|---|
| API-01 | `GET /libros` | — | `200 OK`, arreglo de 3 libros | Estado, tipo arreglo, tamaño, campos y primer título | RF-01 |
| API-02 | `GET /libros/2` | `id=2` | `200 OK`, `"Spring Boot básico"` | Estado, título, autor, categoría y año | RF-02 |
| API-03 | `GET /libros/99` | `id=99` | `200 OK`, cuerpo vacío (línea base) | Estado y cuerpo | RF-02 / hallazgo |
| API-04 | `GET /libros/abc` | `id=abc` | `400 Bad Request` | Estado | RF-02 / entrada inválida |

## 2. API Biblio — Préstamos

| Caso | Parámetros (`idEstudiante, stock, prestamosActivos`) | Esperado | Regla verificada |
|---|---|---|---|
| API-05 | `1, 2, 1` | `200`, `AUTORIZADO` | R4 — todas las condiciones se cumplen |
| API-06 | `1, 0, 0` | `400`, `DENEGADO` | R1 — sin stock |
| API-07 | `2, 1, 0` | `400`, `DENEGADO` | R2 — estudiante inactivo |
| API-08 | `99, 1, 0` | `400`, `DENEGADO` | R2 — estudiante inexistente |
| API-09 | `1, 1, 3` | `400`, `DENEGADO` | R3 — límite de préstamos |
| API-10 | sin `stock` | `400` | Parámetro obligatorio faltante |
| API-11 | `1, 1, 2` | `200`, `AUTORIZADO` | R4 — valor límite permitido |

## 3. API pública de práctica (JSONPlaceholder)

| Caso | Método y ruta | Cuerpo | Esperado | Propósito |
|---|---|---|---|---|
| Pública-01 | `GET /posts/1` | — | `200`, publicación 1 | Verificar lectura y estructura JSON |
| Pública-02 | `POST /posts` | JSON de prueba | `201`, eco de datos | Verificar creación y código `201` |
| Pública-03 | `PUT /posts/1` | JSON completo | `200`, título nuevo | Reemplazo total |
| Pública-04 | `PATCH /posts/1` | `{"title": ...}` | `200`, título parcial | Modificación parcial |
| Pública-05 | `DELETE /posts/1` | — | `200` | Eliminación |

## 4. Agrupación por carpeta

| Carpeta | Peticiones | Scripts | Aserciones |
|---|---|---|---|
| `01 — Libros (Biblio)` | 4 | 4 | 9 |
| `02 — Préstamos (Biblio)` | 7 | 7 | 13 |
| `03 — API pública (JSONPlaceholder)` | 5 | 5 | 9 |
| **Total** | **16** | **16** | **31** |

## 5. Variables y entornos

| Variable | Valor por defecto | Uso |
|---|---|---|
| `baseUrl` | `http://localhost:8080` | Endpoints locales de Biblio |
| `publicApiUrl` | `https://jsonplaceholder.typicode.com` | API pública de práctica |

## 6. Criterio de aceptación

- Cada petición tiene al menos una aserción sobre el código de estado.
- Las respuestas exitosas verifican además el cuerpo, la estructura o la regla de negocio.
- Las peticiones de escritura usan los verbos `POST`, `PUT`, `PATCH` y `DELETE` con su código esperado.
- El hallazgo de `GET /libros/99` queda documentado y la prueba fija el comportamiento actual.
