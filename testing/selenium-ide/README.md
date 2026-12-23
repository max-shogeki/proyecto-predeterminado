# Selenium IDE - AnimeWorld

## Escenario

`AnimeWorld.side` es un proyecto importable en Selenium IDE y ejecutable con `selenium-side-runner`. Contiene la suite **Flujos básicos de autenticación** con el caso **Inicio de sesión demo**:

1. Abre `/login.html`.
2. Espera visible `#login-usuario`.
3. Pulsa `#btn-demo` y comprueba que el campo contiene `demo`.
4. Pulsa `#btn-login`.
5. Espera visible el título del hero en la portada.
6. Comprueba el título de la página (`AnimeWorld — Descubre tu próximo anime favorito`).
7. Comprueba que `#zona-usuario` muestra `Demo Otaku`.

## Ejecución en Selenium IDE

1. Inicia AnimeWorld en `http://localhost:8080`.
2. Abre Selenium IDE en Chrome.
3. Importa `testing/selenium-ide/AnimeWorld.side`.
4. Ejecuta la suite **Flujos básicos de autenticación**.

## Ejecución por línea de comandos (recomendada)

Requiere Node.js, Chrome y la aplicación levantada en `http://localhost:8080`:

```powershell
cd testing\selenium-ide
npm install
npm run test:ide
```

La configuración `.side.yml` declara `goog:chromeOptions` con `--headless=new`, `--no-sandbox`, `--disable-gpu` y `--disable-dev-shm-usage`, de modo que el navegador funciona sin pantalla en Windows y en Linux/CI. El script `run-side.cjs` envuelve a `selenium-side-runner` para citar correctamente las rutas de Windows con espacios (el runner oficial las concatena sin comillas al invocar Jest). El comando escribe el resultado en `reports/` (carpeta ignorada por Git) y devuelve código 0 cuando el caso pasa. La versión fijada es `selenium-side-runner` 4.0.13.

El bloque `overrides` de `package.json` fija `glob` 15.0.10 en las dependencias transitivas del runner (`globSync` es compatible con el uso que hace `selenium-side-runner`), lo que elimina los avisos de `npm audit` sin cambiar la versión del runner. Se verificó con `npm ci`, `npm audit` (0 vulnerabilidades) y `npm run test:ide` (1 prueba aprobada).

## Evidencia de la ejecución del 22/12/2026

- `evidencias/ejecucion-2026-12-22.txt`: salida de `npm run test:ide` con Chrome headless.
- `evidencias/resultado-2026-12-22.json`: resultado JSON con `numPassedTests: 1`, `numFailedTests: 0`.

El archivo `.side` original usaba `assertLocation`, comando no soportado por `selenium-side-runner`; se reemplazó por `assertTitle` y el `assertText` se ajustó al elemento interno que muestra el nombre del usuario, de modo que el escenario sea compatible con Selenium IDE y con el runner.
