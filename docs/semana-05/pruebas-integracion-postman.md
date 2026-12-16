# Pruebas de integración de API con Postman

## 1. Pruebas de integración

Las pruebas de **integración** verifican que dos o más componentes funcionan correctamente juntos. En una aplicación web, las integraciones más importantes son:

- **API REST:** el controlador recibe la petición HTTP, invoca el servicio, aplica las reglas de negocio y devuelve una respuesta.
- **Servicio ↔ repositorio:** el servicio obtiene y valida datos.
- **Cliente ↔ API:** la interfaz o un consumidor externo interpreta correctamente la respuesta.

Estas pruebas complementan a las unitarias: detectan problemas de contrato, serialización, códigos HTTP, parámetros y reglas de negocio expuestas.

## 2. API REST de Biblio

| Método | Ruta | Parámetros | Respuesta |
|---|---|---|---|
| GET | `/libros` | — | Lista JSON de 3 libros |
| GET | `/libros/{id}` | `id` numérico | Libro JSON o cuerpo vacío |
| GET | `/api/prestamos/evaluar` | `idEstudiante`, `stock`, `prestamosActivos` | Texto con `AUTORIZADO` (200) o `DENEGADO` (400) |

## 3. Tipos de peticiones HTTP y códigos de estado

| Método | Propósito | Código esperado típico |
|---|---|---|
| `GET` | Obtener un recurso | 200 OK |
| `POST` | Crear un recurso | 201 Created |
| `PUT` | Reemplazar un recurso completo | 200 OK / 204 No Content |
| `PATCH` | Modificar parcialmente un recurso | 200 OK |
| `DELETE` | Eliminar un recurso | 200 OK / 204 No Content |

Códigos relevantes: `200` correcto, `201` creado, `400` petición incorrecta, `404` no encontrado, `500` error interno. La colección verifica explícitamente los códigos `200`, `201` y `400`.

## 4. Estructura de la colección

```text
Biblio TAPF — Pruebas de API
├── 01 — Libros (Biblio)
│   ├── API-01 Listar libros
│   ├── API-02 Obtener libro por ID
│   ├── API-03 Libro inexistente (comportamiento actual)
│   └── API-04 ID no numérico
├── 02 — Préstamos (Biblio)
│   ├── API-05 Evaluar préstamo — autorizado
│   ├── API-06 Denegado — sin stock
│   ├── API-07 Denegado — estudiante inactivo
│   ├── API-08 Denegado — estudiante inexistente
│   ├── API-09 Denegado — límite de préstamos
│   ├── API-10 Parámetro faltante
│   └── API-11 Límite permitido — dos préstamos activos
└── 03 — API pública (JSONPlaceholder)
    ├── Pública-01 GET publicación
    ├── Pública-02 POST crear publicación
    ├── Pública-03 PUT actualizar publicación
    ├── Pública-04 PATCH actualizar título
    └── Pública-05 DELETE publicación
```

### Variables de colección

| Variable | Valor | Uso |
|---|---|---|
| `baseUrl` | `http://localhost:8080` | API Biblio local |
| `publicApiUrl` | `https://jsonplaceholder.typicode.com` | API pública de práctica |

El uso de variables permite cambiar el entorno (local, pruebas, producción) sin modificar cada petición.

## 5. Scripts de prueba

Cada petición incluye un script en la pestaña **Tests**. Ejemplos:

**Validar estado y estructura JSON**

```javascript
pm.test('Estado 200 OK', function () {
    pm.response.to.have.status(200);
});

const libros = pm.response.json();

pm.test('Devuelve un arreglo con 3 libros', function () {
    pm.expect(libros).to.be.an('array');
    pm.expect(libros).to.have.lengthOf(3);
});
```

**Validar un valor de negocio**

```javascript
pm.test('El cuerpo indica préstamo AUTORIZADO', function () {
    pm.expect(pm.response.text()).to.include('AUTORIZADO');
});
```

**Validar tipos de petición POST/PUT/PATCH**

```javascript
pm.test('Estado 201 Created', function () {
    pm.response.to.have.status(201);
});
const creado = pm.response.json();
pm.test('La respuesta contiene los datos enviados', function () {
    pm.expect(creado.title).to.eql('Prueba Biblio TAPF');
});
```

## 6. Casos de prueba diseñados

| Caso | Petición | Entrada | Resultado esperado | Verificación |
|---|---|---|---|---|
| API-01 | `GET /libros` | — | 200, arreglo de 3 libros | Estado, tamaño, campos y primer título |
| API-02 | `GET /libros/2` | id = 2 | 200, libro "Spring Boot básico" | Título, autor, categoría y año |
| API-03 | `GET /libros/99` | id inexistente | 200, cuerpo vacío | Estado y cuerpo (comportamiento actual) |
| API-04 | `GET /libros/abc` | id no numérico | 400 | Estado |
| API-05 | `GET /api/prestamos/evaluar` | `1, 2, 1` | 200, `AUTORIZADO` | Estado y cuerpo |
| API-06 | `GET /api/prestamos/evaluar` | `1, 0, 0` | 400, `DENEGADO` | Estado y cuerpo |
| API-07 | `GET /api/prestamos/evaluar` | `2, 1, 0` | 400, `DENEGADO` | Estudiante inactivo |
| API-08 | `GET /api/prestamos/evaluar` | `99, 1, 0` | 400, `DENEGADO` | Estudiante inexistente |
| API-09 | `GET /api/prestamos/evaluar` | `1, 1, 3` | 400, `DENEGADO` | Límite de préstamos |
| API-10 | `GET /api/prestamos/evaluar` | sin `stock` | 400 | Parámetro obligatorio |
| API-11 | `GET /api/prestamos/evaluar` | `1, 1, 2` | 200, `AUTORIZADO` | Valor límite permitido |
| Pública-01 | `GET /posts/1` | — | 200, publicación 1 | id y campos |
| Pública-02 | `POST /posts` | JSON de prueba | 201, datos enviados | Estado y eco de datos |
| Pública-03 | `PUT /posts/1` | JSON completo | 200, título nuevo | Estado y título |
| Pública-04 | `PATCH /posts/1` | `{"title": ...}` | 200, título parcial | Estado y título |
| Pública-05 | `DELETE /posts/1` | — | 200 | Estado |

## 7. Ejecución y resultados

Ejecución manual en Postman y verificación automatizada con Newman:

```text
requests       16       0 failed
test-scripts   16       0 failed
assertions     31       0 failed
total run duration: 3.8 s
average response time: 152 ms
```

Todas las peticiones y aserciones finalizaron correctamente. La petición `API-03` deja registrada una **observación de mejora**: un libro inexistente debería responder `404 Not Found` en lugar de `200 OK` con cuerpo vacío; la prueba verifica el comportamiento actual para mantener la línea base y evitar falsos positivos.

## 8. Buenas prácticas aplicadas

- Una petición por caso de prueba, con nombre que incluye el código (`API-05`).
- Scripts de prueba dentro de la colección, versionados junto al código.
- Variables de colección en lugar de URLs codificadas.
- Validación de estado, cuerpo, estructura y reglas de negocio.
- Colección ejecutable tanto desde Postman como desde Newman (semana 6).
