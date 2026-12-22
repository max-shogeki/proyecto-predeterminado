# Postman y Newman — AnimeWorld

## Qué valida la colección

La colección `AnimeWorld.postman_collection.json` contiene seis solicitudes ejecutables en orden:

1. Obtención del token CSRF.
2. Inicio de sesión con el usuario de demostración.
3. Consulta de la sesión autenticada.
4. Consulta paginada del catálogo.
5. Rechazo de un criterio de orden inválido (HTTP 409).
6. Restricción del panel administrativo para el usuario normal (HTTP 403).

Postman conserva las cookies de sesión en su cookie jar. La colección guarda el token CSRF como variable y lo envía en la cabecera `X-XSRF-TOKEN`.

## Ejecución desde Postman

1. Inicia AnimeWorld en `http://localhost:8080`.
2. Abre Postman e importa el archivo `AnimeWorld.postman_collection.json`.
3. Ejecuta la colección completa en el orden indicado.
4. Revisa el resultado de cada prueba en la pestaña **Test Results**.

## Ejecución con Newman (Windows / PowerShell)

Requisitos: Node.js y AnimeWorld en ejecución.

Desde la carpeta raíz del repositorio:

```powershell
cd testing/postman
npm install
npm run test:api
```

También puedes ejecutar `./run-newman.ps1` desde PowerShell. El informe JSON se genera en `testing/postman/reports/newman-report.json`.

Para cambiar la dirección de la aplicación, edita el argumento `baseUrl` del script de `package.json` o ejecuta Newman con `--env-var baseUrl=http://localhost:PUERTO`.

> La colección usa las credenciales académicas de demostración documentadas en el README del proyecto. No uses estas credenciales en una instalación pública.
