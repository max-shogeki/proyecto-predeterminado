# Semana 14 — Patrones de diseño: Page Object Model

| Elemento | Detalle |
|---|---|
| Tema | Patrones de diseño en pruebas automatizadas; Page Object Model (POM) |
| Indicador de logro | Aplica patrones de diseño en la automatización de pruebas funcionales |
| Instrumento | Rúbrica |

## Evidencias

1. **`BasePage`** (`src/test/java/.../selenium/pages/BasePage.java`): WebDriver, espera explícita y operaciones comunes.
2. **`InicioPage`**: catálogo, búsqueda, filtro, modal de detalle y evaluación de préstamos.
3. **`LaboratorioPage`**: hover, doble clic, arrastre, teclado, alerta, `Select`, esperas y elementos ocultos.
4. **`PageObjectModelTest`** (`src/test/java/.../selenium/PageObjectModelTest.java`): 15 pruebas que solo usan métodos de los Page Objects.
5. [Guía de Page Object Model](page-object-model.md).
6. [Matriz de Page Objects](matriz-page-objects.md) y [rúbrica](rubrica.md).
7. Capa de interfaz 14 registrada en [evolución de capas](../interfaz/capas.md): insignias tipo chip en las tarjetas y espaciado del subtítulo.

## Estructura

```text
src/test/java/pe/edu/iesptecnojuliaca/biblio/selenium/
├── support/DriverFactory.java          # creación de drivers
├── BaseSeleniumTest.java               # ciclo de vida del navegador
├── pages/
│   ├── BasePage.java                   # espera y operaciones comunes
│   ├── InicioPage.java                 # catálogo y préstamos
│   └── LaboratorioPage.java            # interacciones y esperas
├── PageObjectModelTest.java            # pruebas con POM
└── ... (pruebas de semanas 8–13)       # evidencia de localizadores e interacciones
```

## Antes y después

**Antes** (prueba acoplada al DOM):

```java
driver.findElement(By.id("buscar-libro")).sendKeys("Spring");
driver.findElement(By.id("btn-buscar")).click();
assertEquals("Spring Boot básico",
        driver.findElement(By.cssSelector("#tabla-libros tbody tr td.titulo-libro")).getText());
```

**Después** (prueba expresada como intención):

```java
inicio.abrir().buscar("Spring");
assertEquals(List.of("Spring Boot básico"), inicio.titulos());
```

## Pruebas implementadas

| Caso | Escenario | Page Object utilizado |
|---|---|---|
| CP-S14-01 | Catálogo completo | `InicioPage` |
| CP-S14-02 | Buscar y limpiar | `InicioPage` |
| CP-S14-03 | Búsqueda sin resultados | `InicioPage` |
| CP-S14-04 | Filtro por categoría | `InicioPage` |
| CP-S14-05 | Detalle de un libro | `InicioPage` |
| CP-S14-06 | Préstamo autorizado | `InicioPage` |
| CP-S14-07 | Préstamo denegado | `InicioPage` |
| CP-S14-08 | Hover | `LaboratorioPage` |
| CP-S14-09 | Doble clic | `LaboratorioPage` |
| CP-S14-10 | Arrastrar y soltar | `LaboratorioPage` |
| CP-S14-11 | Tecla Enter | `LaboratorioPage` |
| CP-S14-12 | Alerta nativa | `LaboratorioPage` |
| CP-S14-13 | Selección múltiple | `LaboratorioPage` |
| CP-S14-14 | Contador con `FluentWait` | `LaboratorioPage` |
| CP-S14-15 | Botón oculto | `LaboratorioPage` |

## Resultados verificados

```text
Tests run: 112, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

| Grupo | Pruebas | Resultado |
|---|---|---|
| Semanas 3–4 (unitarias) | 32 | Correctas |
| Semana 8 (WebDriver) | 5 | Correctas |
| Semana 9 (localizadores y elementos) | 19 | Correctas |
| Semana 10 (interacciones DOM) | 10 | Correctas |
| Semana 11 (relativos y Select) | 12 | Correctas |
| Semana 12 (esperas) | 9 | Correctas |
| Semana 13 (excepciones) | 10 | Correctas |
| Semana 14 (POM) | 15 | Correctas |
| **Total** | **112** | **0 fallos** |

## Cómo ejecutar

```bash
./mvnw test -Dtest=PageObjectModelTest   # solo pruebas con POM
./mvnw test                              # suite completa
```
