# Automatización de pruebas de integración con Newman

## 1. ¿Por qué automatizar la colección?

Postman permite ejecutar una colección manualmente desde su interfaz. **Newman** es el ejecutor de línea de comandos de Postman: permite correr la misma colección sin interfaz gráfica, integrarla en scripts, en un pipeline de CI/CD o en una tarea programada, y generar reportes reproducibles.

Ventajas:

- Repetibilidad: la misma colección se ejecuta igual en cualquier equipo.
- Integración con CI/CD: un pipeline puede fallar si alguna aserción falla.
- Datos externos: se pueden ejecutar múltiples iteraciones desde un archivo CSV o JSON.
- Reportes: salida por consola, JSON, JUnit y HTML.

## 2. Instalación

Requisito: **Node.js LTS** (incluye npm).

```bash
npm install
```

El `package.json` del proyecto declara:

```json
"devDependencies": {
  "newman": "^6.2.1",
  "newman-reporter-htmlextra": "^1.23.1"
}
```

## 3. Estructura de automatización

| Archivo | Función |
|---|---|
| `postman/Biblio-TAPF.postman_collection.json` | Colección con 17 peticiones y sus scripts de prueba |
| `postman/Biblio-TAPF.postman_environment.json` | Entorno local (`baseUrl`, `publicApiUrl`) |
| `postman/datos-prestamos.csv` | Datos para las iteraciones de préstamos |
| `package.json` | Scripts `test:api`, `test:api:data`, `test:api:report`, `test:api:html` |
| `newman/run-newman.ps1` | Script auxiliar para Windows/PowerShell |
| `newman/reportes/` | Reportes generados (ignorados por Git, se conserva `.gitkeep`) |

## 4. Pruebas basadas en datos

La carpeta **04 — Préstamos parametrizados (CSV)** contiene una petición cuyos parámetros usan variables de iteración:

```text
{{baseUrl}}/api/prestamos/evaluar?idEstudiante={{idEstudiante}}&stock={{stock}}&prestamosActivos={{prestamosActivos}}
```

Al ejecutar Newman con `-d postman/datos-prestamos.csv`, cada fila del archivo se convierte en una **iteración** y sus columnas están disponibles en `pm.iterationData`:

```javascript
const datos = pm.iterationData;
pm.test('Caso ' + datos.get('caso') + ' → estado ' + datos.get('esperadoStatus'), function () {
    pm.response.to.have.status(Number(datos.get('esperadoStatus')));
});
pm.test('El cuerpo contiene ' + datos.get('esperadoTexto'), function () {
    pm.expect(pm.response.text()).to.include(datos.get('esperadoTexto'));
});
```

### Datos utilizados

| Caso | idEstudiante | stock | préstamos activos | Estado | Texto |
|---|---|---|---|---|---|
| Autorizado básico | 1 | 2 | 1 | 200 | AUTORIZADO |
| Sin stock | 1 | 0 | 0 | 400 | DENEGADO |
| Estudiante inactivo | 2 | 1 | 0 | 400 | DENEGADO |
| Estudiante inexistente | 99 | 1 | 0 | 400 | DENEGADO |
| Límite de préstamos | 1 | 1 | 3 | 400 | DENEGADO |
| Límite permitido (2 préstamos) | 1 | 1 | 2 | 200 | AUTORIZADO |

## 5. Comandos de ejecución

```bash
# Ejecutar una sola vez (sin CSV)
npm run test:api

# Ejecutar con datos: una iteración por fila del CSV
npm run test:api:data

# Generar reportes JSON y JUnit
npm run test:api:report

# Generar reporte HTML con htmlextra
npm run test:api:html
```

Comando base equivalente:

```bash
newman run postman/Biblio-TAPF.postman_collection.json \
  -e postman/Biblio-TAPF.postman_environment.json \
  -d postman/datos-prestamos.csv \
  --reporters cli,json,junit \
  --reporter-json-export newman/reportes/newman-report.json \
  --reporter-junit-export newman/reportes/newman-junit.xml
```

## 6. Reportes

| Formato | Archivo | Uso |
|---|---|---|
| Consola (`cli`) | salida estándar | Revisión inmediata |
| JSON | `newman/reportes/newman-report.json` | Procesamiento por otras herramientas |
| JUnit | `newman/reportes/newman-junit.xml` | Integración con CI (GitHub Actions, Jenkins, GitLab CI) |
| HTML | `newman/reportes/newman-report.html` | Evidencia visual para la sustentación |

El reporte JUnit puede publicarse como artefacto o como resultado de pruebas en un pipeline. Ejemplo de paso en GitHub Actions:

```yaml
- name: Ejecutar Newman
  run: npx newman run postman/Biblio-TAPF.postman_collection.json
       -e postman/Biblio-TAPF.postman_environment.json
       -d postman/datos-prestamos.csv
       --reporters cli,junit
       --reporter-junit-export newman/reportes/newman-junit.xml
```

## 7. Resultado obtenido

```text
iterations       6       0 failed
requests       102       0 failed
test-scripts   102       0 failed
assertions     198       0 failed
total run duration: 16.6 s
average response time: 79 ms
```

Interpretación:

- Cada una de las 17 peticiones se ejecutó en las 6 iteraciones: `17 × 6 = 102`.
- Cada iteración ejecuta las aserciones de todas las peticiones; se acumularon 198 aserciones correctas.
- Los seis escenarios de préstamo (autorizado, sin stock, inactivo, inexistente, límite alcanzado y límite permitido) fueron verificados automáticamente.

## 8. Solución de problemas

| Síntoma | Causa probable | Solución |
|---|---|---|
| `connect ECONNREFUSED 127.0.0.1:8080` | La aplicación no está levantada | Ejecutar `./mvnw spring-boot:run` |
| `newman: command not found` | Dependencias no instaladas o Node no está en el PATH | `npm install` y verificar `node -v` |
| Fallos intermitentes con JSONPlaceholder | API pública sin garantía de disponibilidad | Reintentar o usar un mock local |
| `Unexpected token` al leer el CSV | CSV mal codificado o con comas sin comillas | Guardar en UTF-8 y entrecomillar valores con comas |
