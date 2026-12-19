# Lista de cotejo — Semana 8

| N.º | Criterio | ¿Cumple? | Evidencia |
|---|---|---|---|
| 1 | Se agregó la dependencia de Selenium WebDriver al proyecto | Sí | `pom.xml` |
| 2 | Se configuró el driver del navegador | Sí | `DriverFactory` con Chrome, Edge y Firefox |
| 3 | Se ejecutan pruebas en modo headless | Sí | Opciones `--headless=new` |
| 4 | Se levantó la aplicación en un puerto de prueba | Sí | `@SpringBootTest(RANDOM_PORT)` + `@LocalServerPort` |
| 5 | Se implementó una prueba de humo funcional | Sí | `DriverSmokeTest` (3 casos) |
| 6 | Se ejecutó la misma prueba en dos navegadores | Sí | `CrossBrowserTest` (Chrome y Edge) |
| 7 | Se garantiza el cierre del navegador tras cada prueba | Sí | `@AfterEach` con `driver.quit()` |
| 8 | Las pruebas se omiten si el navegador no está instalado | Sí | `Assumptions.assumeTrue` + `estaDisponible` |
| 9 | Toda la suite del proyecto pasa | Sí | 37 pruebas, 0 fallos |
| 10 | La evidencia está documentada y versionada | Sí | `docs/semana-08/`, `docs/interfaz/capas.md` y rama `semana-08` |
| 11 | La capa visual 08 no rompe selectores ni textos | Sí | `matriz-webdriver.md` §5 y `styles.css` |
