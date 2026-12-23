# Guía de ejecución de AnimeWorld

## 1. Requisitos

| Herramienta | Versión / nota |
|---|---|
| JDK | 21 (probado con `jdk-21.0.12.1`). Debe existir `JAVA_HOME` y el `java` del PATH o el de `JAVA_HOME` |
| Maven | No se instala: se usa el Maven Wrapper incluido (`mvnw`, `mvnw.cmd`) |
| Navegador | Google Chrome para las pruebas Selenium (probado con Chrome 159) |
| Red | Solo necesaria para construir por primera vez si las dependencias no están en `~/.m2`. La aplicación funciona sin Internet gracias al respaldo local de Jikan |

En Windows (PowerShell), configurar la sesión:

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-21.0.12.1'
```

## 2. Ejecutar la aplicación

Desde la raíz del proyecto:

```powershell
.\mvnw.cmd spring-boot:run
```

En Linux/macOS:

```bash
./mvnw spring-boot:run
```

- URL: <http://localhost:8080>
- La primera vez se crea `data/animeworld.mv.db` y se siembra el catálogo. Los arranques siguientes conservan los datos y, si el catálogo creció, `DataInitializer` inserta solo los títulos, géneros e imágenes que falten sin duplicar los existentes.
- Para detener: `Ctrl + C` en la consola.

### Desde IntelliJ IDEA

1. Abrir la carpeta raíz del proyecto (o el archivo `pom.xml`) con **File → Open**.
2. Esperar a que IntelliJ importe el proyecto Maven y descargue las dependencias. El módulo debe llamarse `animeworld`.
3. En la configuración de ejecución elegir **AnimeWorldApplication** (clase principal `pe.edu.iesptecnojuliaca.animeworld.AnimeWorldApplication`) y pulsar **Run**.
4. Si el proyecto ya estaba abierto con una configuración antigua y muestra un error de clase principal no encontrada, cerrar IntelliJ, eliminar la carpeta local `.idea` (no se versiona) y volver a abrir la carpeta raíz para que Maven se reimporte desde cero.

### Cambiar el puerto

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=8090"
```

o al ejecutar el JAR:

```powershell
java -jar target\animeworld-1.0.0.jar --server.port=8090
```

## 3. Cuentas de demostración

| Rol | Usuario | Correo | Contraseña |
|---|---|---|---|
| Administrador | `admin` | `admin@animeworld.pe` | `Admin123!` |
| Usuario | `demo` | `demo@animeworld.pe` | `Demo123!` |

El formulario de login tiene botones para rellenar automáticamente las credenciales de `demo` o de `admin`. Se puede iniciar sesión con el username o con el correo.

## 4. Empaquetar y ejecutar el JAR

```powershell
.\mvnw.cmd -DskipTests package
java -jar target\animeworld-1.0.0.jar
```

El JAR ejecutable queda en `target/animeworld-1.0.0.jar`. El directorio de trabajo desde el que se lanza determina dónde se crea `data/` (la ruta `./data/animeworld` es relativa al directorio de ejecución). Para usar la base del proyecto, lanzarlo desde la raíz del repositorio.

## 5. Ejecutar las pruebas

```powershell
# Suite completa (55 pruebas)
.\mvnw.cmd test

# Limpieza y suite completa
.\mvnw.cmd clean test

# Solo una clase
.\mvnw.cmd test "-Dtest=AnimeWorldApiIntegrationTest"

# Solo un método
.\mvnw.cmd test "-Dtest=AnimeWorldUiSeleniumTest#demoIniciaSesionConsultaSuListaResenaYEditaSuPerfil"
```

- Las pruebas usan `src/test/resources/application.properties` (H2 en memoria, Jikan contra `http://localhost:9`); no modifican `data/animeworld.mv.db`.
- Si se redirige la salida a un archivo, hacerlo fuera de `target\` (por ejemplo `$env:TEMP\pruebas.log`) porque `clean` intenta borrar `target`.
- Reportes: `target/surefire-reports/` y cobertura `target/site/jacoco/index.html`.
- Resultado esperado de la suite completa: **55 pruebas, 0 fallos, 0 errores**. Ver [pruebas.md](pruebas.md).

### Suites externas del sílabo

Estas suites necesitan la aplicación empaquetada y levantada en `http://localhost:8080`. Los detalles de cada herramienta están en `testing/postman/README.md`, `testing/testng/README.md` y `testing/selenium-ide/AnimeWorld.side`.

```powershell
# Postman y Newman (requiere Node.js; instala newman la primera vez)
cd testing\postman
npm install
npm run test:api

# TestNG independiente con DataProvider
cd ..\..
.\mvnw.cmd -f testing\testng\pom.xml test

# Selenium IDE con selenium-side-runner (Chrome headless)
cd testing\selenium-ide
npm install
npm run test:ide

# También se puede importar testing\selenium-ide\AnimeWorld.side en Selenium IDE
# y ejecutar la suite «Flujos básicos de autenticación» contra http://localhost:8080
```

- Newman genera `testing/postman/reports/newman-report.json`.
- TestNG deja sus reportes en `testing/testng/target/surefire-reports/`.
- `selenium-side-runner` escribe el resultado en `testing/selenium-ide/reports/`; la evidencia real ya ejecutada está en `testing/selenium-ide/evidencias/`.
- El flujo de integración continua equivalente está en `.github/workflows/syllabus-tests.yml` y se ejecutó con éxito en GitHub Actions (run `51240106209`).

## 6. Consola H2

Con la aplicación en marcha: <http://localhost:8080/h2-console>

| Campo | Valor |
|---|---|
| Driver Class | `org.h2.Driver` |
| JDBC URL | `jdbc:h2:file:./data/animeworld` |
| User Name | `sa` |
| Password | (vacío) |

La consola está habilitada en `application.properties` (`spring.h2.console.enabled=true`) con `X-Frame-Options: SAMEORIGIN` para que funcione embebida. Es una herramienta de revisión académica: en producción debe deshabilitarse y retirarse de las reglas públicas de `SecurityConfig`.

## 7. Reiniciar la base de datos

Para volver al estado inicial de la semilla:

1. Detener la aplicación (que no quede ningún proceso Java usando la base).
2. Eliminar `data/animeworld.mv.db` (y `data/animeworld.trace.db` o `data/animeworld.lock.db` si existieran).
3. Arrancar de nuevo. `DataInitializer` recrea géneros, catálogo, usuarios y actividad demo.

## 8. Configuración y valores sobrescribibles

Cualquier propiedad de `src/main/resources/application.properties` puede sobrescribirse al arrancar:

```powershell
java -jar target\animeworld-1.0.0.jar `
  --server.port=8090 `
  --app.jikan.base-url=https://api.jikan.moe/v4 `
  --app.jikan.timeout-seconds=8 `
  --app.jikan.cache-minutes=30 `
  --spring.datasource.url="jdbc:h2:file:./data/animeworld"
```

Propiedades relevantes:

| Propiedad | Valor por defecto |
|---|---|
| `server.port` | `8080` |
| `spring.datasource.url` | `jdbc:h2:file:./data/animeworld;DB_CLOSE_DELAY=-1;AUTO_SERVER=TRUE` |
| `spring.jpa.hibernate.ddl-auto` | `update` |
| `spring.h2.console.enabled` | `true` |
| `app.jikan.base-url` | `https://api.jikan.moe/v4` |
| `app.jikan.timeout-seconds` | `5` |
| `app.jikan.cache-minutes` | `15` |

## 9. Probar la API manualmente

Con la aplicación arrancada, el flujo mínimo con `curl` (bash) o `curl.exe` (PowerShell) es:

1. `GET /api/auth/csrf` → guardar cookie `XSRF-TOKEN` y copiar `token`.
2. `POST /api/auth/login` con `Content-Type: application/json`, cabecera `X-XSRF-TOKEN: <token>` y cuerpo `{"usernameOrEmail":"demo","password":"Demo123!"}`.
3. Usar la cookie `JSESSIONID` en las consultas siguientes.

Endpoints públicos útiles para una prueba rápida sin sesión:

```powershell
curl.exe -s http://localhost:8080/api/animes/estadisticas
curl.exe -s "http://localhost:8080/api/animes?q=frieren&orden=puntuacion&tamano=5"
curl.exe -s http://localhost:8080/api/animes/filtros
curl.exe -s "http://localhost:8080/api/jikan/buscar?q=naruto&limite=3"
```

La referencia completa con cuerpos, reglas y códigos está en [api.md](api.md).

## 10. Solución de problemas

| Síntoma | Causa probable | Solución |
|---|---|---|
| `JAVA_HOME is not defined correctly` o Maven usa otra versión | `JAVA_HOME` no apunta al JDK 21 | Definir `$env:JAVA_HOME='C:\Program Files\Java\jdk-21.0.12.1'` en la misma terminal |
| `Unable to access jarfile ...\Proyecto` | La ruta del proyecto contiene espacios y el JAR se pasó sin comillas a `java` | Ejecutar desde la raíz con ruta relativa (`java -jar target\animeworld-1.0.0.jar`) o entrecomillar la ruta absoluta |
| `Web server failed to start. Port 8080 was already in use` | Otro proceso ocupa el puerto | Usar `--server.port=8090` o detener el proceso que usa el puerto |
| `Database may be already in use` / error al abrir `animeworld.mv.db` | Otra instancia de la aplicación sigue abierta o quedó un bloqueo | Cerrar la otra instancia; si persiste, detener procesos Java de la app y eliminar `data/animeworld.lock.db` |
| La página carga pero los datos no cambian | Se está usando otra base o `data/` se creó en otro directorio de trabajo | Ejecutar siempre desde la raíz del proyecto y revisar el directorio de trabajo del proceso |
| Error al ejecutar `clean test` con la salida redirigida | El log se escribió dentro de `target\` | Redirigir a `$env:TEMP\...` o a otra carpeta externa |
| Selenium falla al iniciar Chrome | Chrome no instalado o demasiado antiguo | Instalar/actualizar Google Chrome; Selenium Manager descarga el driver compatible (requiere red la primera vez si no está en caché) |
| `Jikan no disponible ... Se usará el catálogo local` en el log | Sin Internet, timeout o límite de Jikan | Es el comportamiento esperado; la API responde `fuente: "local"`. Ajustar `app.jikan.timeout-seconds` si la red es lenta |
| `403` en una operación de escritura | Falta la cabecera `X-XSRF-TOKEN` o la cookie `XSRF-TOKEN` | Obtener el token con `GET /api/auth/csrf` y enviarlo en la cabecera `X-XSRF-TOKEN` |
| `401` en `/api/lista` o `/api/favoritos` | No hay sesión iniciada | Hacer login con `POST /api/auth/login` manteniendo la cookie `JSESSIONID` |
| El enlace `Admin` no aparece en la cabecera | El usuario tiene rol `USER` o no hay sesión | Iniciar sesión con `admin` (el enlace solo se muestra a `ADMIN`) |
| IntelliJ muestra `Could not find or load main class` de una clase antigua | Configuración local de ejecución obsoleta | Cerrar IntelliJ, eliminar la carpeta local `.idea`, reabrir la raíz del proyecto y ejecutar `AnimeWorldApplication` |
| `mvnw` no se ejecuta en Linux/macOS | Falta permiso de ejecución | `chmod +x mvnw` |

## 11. Limpieza antes de entregar

- `data/` está en `.gitignore`: no se versiona la base local.
- `target/` está en `.gitignore`.
- Antes de empaquetar o commitear, ejecutar `.\mvnw.cmd clean test` y revisar `git status` para no incluir logs ni archivos temporales.
