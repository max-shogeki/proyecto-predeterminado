# Rúbrica — Semana 7: automatización de pruebas funcionales con Selenium IDE

Niveles: **Logrado (3)**, **En proceso (2)**, **Inicio (1)**.

| N.º | Criterio | Logrado (3) | En proceso (2) | Inicio (1) | Evidencia | Autoevaluación |
|---|---|---|---|---|---|---|
| 1 | Identifica las pruebas funcionales | Diferencia pruebas funcionales de unitarias y las ubica en la interfaz real | Define sin ejemplo | No distingue | `selenium-ide.md` §1 | Logrado |
| 2 | Explica Selenium IDE y el formato `.side` | Describe grabación, edición, reproducción y ejecución en consola | Solo la extensión | No explica | §2 | Logrado |
| 3 | Construye la suite funcional | 6 pruebas y 1 suite en `selenium/biblio.side` con URL base | Menos de 4 pruebas | No hay `.side` | `selenium/biblio.side` | Logrado |
| 4 | Diseña casos con datos y resultados esperados | CP-UI-01 a CP-UI-06 con entradas, pasos, selector y salida | Faltan resultados esperados | Casos incompletos | `matriz-pruebas-funcionales.md` | Logrado |
| 5 | Usa comandos y localizadores adecuados | `open`, `click`, `type`, `select`, esperas y aserciones con `id`/clases estables | Localizadores frágiles | Comandos incorrectos | `selenium-ide.md` §3–§4 | Logrado |
| 6 | Ejecuta y obtiene resultados | 6 pruebas aprobadas con `selenium-side-runner` | Ejecución parcial | No ejecuta | `README.md` §Resultados | Logrado |
| 7 | Documenta evidencia visual | `evidencia-ui.png` y metadatos SEO/accesibilidad de la capa 07 | Evidencia parcial | Sin evidencia | `accesibilidad-seo.md` | Logrado |
| 8 | Proyecta el siguiente paso | Justifica migrar a WebDriver con Java (semana 8) | Menciona WebDriver | No proyecta | `selenium-ide.md` §6 | Logrado |

## Sustento

- **Criterios 1 y 2:** la guía presenta pruebas funcionales y Selenium IDE con formato `.side` y ejecución por `selenium-side-runner`.
- **Criterios 3 a 5:** el proyecto contiene 6 pruebas (48 comandos) y una suite; la matriz detalla comandos, selectores y resultados.
- **Criterio 6:** la ejecución registrada muestra `Tests: 6 passed, 6 total` en aproximadamente 20,9 s.
- **Criterio 7:** `evidencia-ui.png` respalda la interfaz; la capa 07 agrega metadatos, JSON-LD, enlace de salto, foco visible y estilos de impresión sin cambiar selectores.
- **Criterio 8:** la guía §6 plantea las limitaciones de Selenium IDE y la migración a Selenium WebDriver.
