# Semana 8 — Pruebas funcionales con Selenium WebDriver

| Elemento | Detalle |
|---|---|
| Tema | Instalación y configuración de Selenium WebDriver; cross browser con Selenium WebDriver; módulo Driver de Selenium |
| Indicador de logro | Instala Selenium WebDriver para elaborar scripts de pruebas funcionales |
| Instrumento | Lista de cotejo |

## Evidencias

1. **Dependencia Selenium WebDriver** en `pom.xml` (versión gestionada por Spring Boot 4.0.8: **4.37.0**), con scope `test`.
2. **`DriverFactory`** (`src/test/java/.../selenium/support/DriverFactory.java`): crea drivers de Chrome, Edge y Firefox en modo headless, configura tiempos y detecta navegadores instalados.
3. **`BaseSeleniumTest`**: levanta la aplicación en un puerto aleatorio (`@SpringBootTest(webEnvironment = RANDOM_PORT)`), abre el navegador antes de cada prueba y lo cierra al finalizar.
4. **`DriverSmokeTest`**: 3 pruebas de humo sobre la página principal, la tabla de libros y las capacidades del navegador.
5. **`CrossBrowserTest`**: ejecuta la misma prueba en **Chrome** y **Edge** mediante `@ParameterizedTest`; si un navegador no está instalado, la prueba se omite con `Assumptions`.
6. [Guía de Selenium WebDriver](selenium-webdriver.md) y [lista de cotejo](lista-cotejo.md).
7. [Matriz de pruebas con Selenium WebDriver](matriz-webdriver.md): configuración, casos CP-S08-01 a CP-S08-04, resultados y hallazgos.
8. Capa de interfaz 08 registrada en [evolución de capas](../interfaz/capas.md): acento dorado, elevación y jerarquía de tarjetas.

## Resultados verificados

```text
Tests run: 37, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

| Grupo | Pruebas | Resultado |
|---|---|---|
| Pruebas unitarias (semanas 3–4) | 32 | Correctas |
| Selenium WebDriver — humo | 3 | Correctas (Chrome headless) |
| Selenium WebDriver — cross browser | 2 | Correctas (Chrome y Edge headless) |
| **Total** | **37** | **0 fallos** |

## Cómo ejecutar

```bash
./mvnw test                                  # toda la suite (unitarias + Selenium)
./mvnw test -Dtest=DriverSmokeTest           # solo prueba de humo
./mvnw test -Dtest=CrossBrowserTest          # solo cross browser
./mvnw spring-boot:run                       # abrir la interfaz en http://localhost:8080
```

Requisitos: Java 21+, Chrome y/o Edge instalados. Selenium Manager descarga automáticamente el driver compatible la primera vez.
