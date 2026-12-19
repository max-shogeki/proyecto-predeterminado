# Semana 5 — Diseño de pruebas de integración con Postman

| Elemento | Detalle |
|---|---|
| Tema | Introducción a las pruebas de integración; pruebas de API y tipos de peticiones (Postman); diseño de pruebas sobre una API pública; scripts y colecciones en Postman |
| Indicador de logro | Implementa el diseño de pruebas de integración con la herramienta Postman |
| Instrumento | Rúbrica |

## Evidencias

1. **Colección Postman** [`postman/Biblio-TAPF.postman_collection.json`](../../postman/Biblio-TAPF.postman_collection.json) con 3 carpetas y 16 peticiones:
   - `01 — Libros (Biblio)`: 4 pruebas de `GET /libros` y `GET /libros/{id}`.
   - `02 — Préstamos (Biblio)`: 7 pruebas de `GET /api/prestamos/evaluar`.
   - `03 — API pública (JSONPlaceholder)`: 5 peticiones con métodos GET, POST, PUT, PATCH y DELETE.
2. **Scripts de prueba** en cada petición: validación de códigos de estado, estructura JSON, tipos de datos, valores esperados y cuerpo de texto.
3. **Variables de colección** `baseUrl` y `publicApiUrl` para no repetir URLs.
4. [Documento de pruebas de integración con Postman](pruebas-integracion-postman.md): conceptos, tipos de peticiones, tabla de casos, scripts y ejecución.
5. [Matriz de pruebas de integración](matriz-integracion-api.md): trazabilidad petición → entrada → aserciones → requisito.
6. [Rúbrica de la semana](rubrica.md).

## Verificación realizada

La colección se importó en Postman y, además, se ejecutó con **Newman** (avance de la semana 6) contra la aplicación local:

```text
requests       16       0 failed
test-scripts   16       0 failed
assertions     31       0 failed
total run duration: 3.8 s
```

| Recurso | Cantidad |
|---|---|
| Peticiones | 16 |
| Scripts de prueba | 16 |
| Aserciones | 31 |
| Fallos | 0 |

## Cómo ejecutar

1. Levantar la aplicación:

   ```bash
   ./mvnw spring-boot:run
   ```

2. Abrir Postman → **Import** → seleccionar `postman/Biblio-TAPF.postman_collection.json`.
3. Verificar la variable `baseUrl = http://localhost:8080` en la colección.
4. Ejecutar la colección completa con **Run collection** o petición por petición.
5. Revisar la pestaña **Test Results** de cada petición.
