# Documentación de AnimeWorld

Esta carpeta concentra la documentación técnica y funcional de AnimeWorld. Toda la aplicación vive en el paquete `pe.edu.iesptecnojuliaca.animeworld` y se ejecuta con Spring Boot 4 / Java 21 sobre una base H2 persistente.

| Documento | Qué encontrarás |
|---|---|
| [arquitectura.md](arquitectura.md) | Organización de paquetes, capas, flujo de una petición, configuración y frontend modular |
| [api.md](api.md) | Referencia completa de la API REST: autenticación, catálogo, favoritos, lista, reseñas, administración y Jikan |
| [base-datos.md](base-datos.md) | Entidades, relaciones, restricciones de integridad, datos iniciales y persistencia en archivo |
| [seguridad.md](seguridad.md) | Spring Security, sesiones, BCrypt, roles, CSRF y reglas de autorización |
| [jikan.md](jikan.md) | Integración con Jikan: configuración, caché, timeout, respaldo local y pruebas |
| [interfaz.md](interfaz.md) | Sistema visual oscuro, páginas HTML, módulos JavaScript y accesibilidad |
| [pruebas.md](pruebas.md) | Estrategia de pruebas, matriz de escenarios, resultados reales y reportes |
| [cumplimiento-silabo.md](cumplimiento-silabo.md) | Matriz de cumplimiento del sílabo: 18 sesiones, indicadores de logro, instrumentos, evidencias en ramas y en `main`, pruebas reales y brechas |
| [sustentacion.md](sustentacion.md) | Guía de sustentación: guion, demostración en vivo, resultados reales y preguntas frecuentes |
| [guia-ejecucion.md](guia-ejecucion.md) | Cómo ejecutar, empaquetar, probar, abrir la consola H2 y resolver problemas comunes |
| [semana-01](semana-01/README.md) … [semana-17](semana-17/README.md) | Portafolio semanal adaptado a AnimeWorld: guía, matriz e instrumento de evaluación |

## Resumen en una página

- **Arranque**: `.\mvnw.cmd spring-boot:run` (Windows) o `./mvnw spring-boot:run`; por defecto en <http://localhost:8080>.
- **Base de datos**: H2 en archivo `./data/animeworld.mv.db`, esquema gestionado por Hibernate (`ddl-auto=update`) y datos iniciales cargados por `DataInitializer` (idempotente).
- **Usuarios semilla**: `admin` / `Admin123!` (rol `ADMIN`) y `demo` / `Demo123!` (rol `USER`).
- **API**: todas las rutas bajo `/api/**`; las operaciones de escritura requieren sesión iniciada y token CSRF (`X-XSRF-TOKEN`).
- **Interfaz**: archivos estáticos en `src/main/resources/static/` con CSS y JS propios, sin dependencias externas ni CDN.
- **Jikan**: `GET /api/jikan/buscar?q=...&limite=...`; si la API externa falla o tarda más que `app.jikan.timeout-seconds`, responde con `fuente: "local"` usando el catálogo H2.
- **Pruebas**: `.\mvnw.cmd test`; la última ejecución completa (22/12/2026) reportó **56 pruebas, 0 fallos, 0 errores**. Las suites externas Newman (6/6 solicitudes, 0 fallos) y TestNG (7/7 pruebas, 0 fallos) también se ejecutaron contra el JAR.
