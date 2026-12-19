# Semana 6 — Automatización de pruebas de integración con Newman

| Elemento | Detalle |
|---|---|
| Tema | Scripts y colecciones en Postman; automatizar un flujo API con Newman |
| Indicador de logro | Implementa pruebas de integración automatizadas utilizando Postman y Newman |
| Instrumento | Rúbrica |

## Evidencias

1. [`package.json`](../../package.json): scripts de Newman y dependencias (`newman`, `newman-reporter-htmlextra`).
2. [`postman/Biblio-TAPF.postman_environment.json`](../../postman/Biblio-TAPF.postman_environment.json): entorno local con `baseUrl` y `publicApiUrl`.
3. [`postman/datos-prestamos.csv`](../../postman/datos-prestamos.csv): datos de prueba para 6 escenarios de préstamo.
4. Colección ampliada con la carpeta **04 — Préstamos parametrizados (CSV)** y la petición `API-12`, que toma sus parámetros del CSV mediante `pm.iterationData`.
5. [`newman/run-newman.ps1`](../../newman/run-newman.ps1): script que ejecuta Newman y genera reportes JSON, JUnit y, opcionalmente, HTML.
6. [Documento de automatización con Newman](newman-automatizacion.md).
7. [Matriz de automatización con Newman](matriz-newman.md): insumos, escenarios CSV, cálculo de iteraciones, peticiones y aserciones.
8. [Rúbrica de la semana](rubrica.md).

## Resultados verificados

Ejecución de `npm run test:api:data` contra la aplicación local:

```text
iterations       6       0 failed
requests       102       0 failed
test-scripts   102       0 failed
assertions     198       0 failed
total run duration: 16.6 s
```

- **6 iteraciones** (una por fila del CSV).
- **102 peticiones** = 17 peticiones de la colección × 6 iteraciones.
- **198 aserciones**, ninguna fallida.
- Reportes generados en `newman/reportes/` (`newman-report.json`, `newman-junit.xml`, `newman-report.html`).

## Cómo ejecutar

Requisitos: Node.js LTS, aplicación Biblio en ejecución.

```bash
# 1. Instalar dependencias de automatización
npm install

# 2. Levantar la aplicación (en otra terminal)
./mvnw spring-boot:run

# 3. Ejecutar la colección con datos CSV
npm run test:api:data

# 4. Generar también reporte JUnit/JSON
npm run test:api:report

# 5. Generar reporte HTML
npm run test:api:html

# Alternativa con el script de PowerShell
powershell -ExecutionPolicy Bypass -File newman/run-newman.ps1 -Html
```
