# Lista de cotejo — Semana 08

**Tema:** Instalación y configuración de Selenium WebDriver; cross browser con Selenium WebDriver; módulo Driver de Selenium.  
**Indicador:** Instala Selenium WebDriver para elaborar scripts de pruebas funcionales.

| N.º | Criterio | Evidencia | Cumple |
|---:|---|---|---|
| 1 | Selenium WebDriver está configurado en el proyecto | `pom.xml` con `selenium-java` | Sí |
| 2 | Se configura un navegador en modo headless | `ChromeOptions` y `EdgeOptions` en `NavegadoresSeleniumTest` | Sí |
| 3 | Se ejecutan pruebas en más de un navegador | Chrome y Edge: 2 casos parametrizados | Sí |
| 4 | Las pruebas levantan la aplicación en un puerto aleatorio | `@SpringBootTest(webEnvironment = RANDOM_PORT)` | Sí |
| 5 | Se documenta la instalación y ejecución | `docs/pruebas.md`, `docs/guia-ejecucion.md` | Sí |

**Resultado:** los criterios fueron verificados el 22/12/2026 en el repositorio y en la ejecución real de las pruebas.  
**Observaciones:** sin observaciones pendientes en los criterios evaluados.
